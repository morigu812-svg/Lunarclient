package org.lwjgl.vulkan;
import java.nio.*;
import java.util.*;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.*;
import static org.lwjgl.vulkan.WebGPUDriver.*;

// Vulkan subset for a single WebGPU graphics queue. Unavailable extensions fail closed.
public final class VK12 {
    public static long vkGetInstanceProcAddr(VkInstance i,CharSequence key){
        if(current==null||key==null||i!=null&&i.id!=instance)return 0;
        if(i==null&&!Set.of("vkGetInstanceProcAddr","vkCreateInstance").contains(key.toString()))return 0;
        return current.lib.getFunctionAddress(key);
    }
    static boolean extensions(PointerBuffer names,String supported){
        if(names!=null)for(int n=names.position();n<names.limit();n++)
            if(!supported.equals(MemoryUtil.memUTF8(names.get(n))))return false;
        return true;
    }
    static void write(PointerBuffer out,long id){
        if(!out.hasRemaining())throw new BufferOverflowException();
        out.put(id);out.position(out.position()-1);
    }
    public static int vkCreateInstance(VkInstanceCreateInfo info,VkAllocationCallbacks a,PointerBuffer out){
        if(current==null||instance!=0||a!=null||!info.initialized||info.flags!=0||info.pNext!=null||!out.hasRemaining())return -3;
        if(info.ppEnabledLayerNames!=null&&info.ppEnabledLayerNames.hasRemaining())return -6;
        if(!extensions(info.ppEnabledExtensionNames,"VK_KHR_surface"))return -7;
        if(info.pApplicationInfo!=null&&(!info.pApplicationInfo.initialized||Integer.compareUnsigned(info.pApplicationInfo.apiVersion,0x402fff)>0))return -9;
        instance=add("VkInstance",0,info.pApplicationInfo);
        physical=add("VkPhysicalDevice",instance,null);write(out,instance);return 0;
    }
    public static void vkDestroyInstance(VkInstance i,VkAllocationCallbacks a){
        validate(i.id,"VkInstance",0);
        if(a!=null||device!=0||surface!=0)throw new IllegalStateException("instance in use");
        remove(instance);instance=physical=0;
    }
    public static int vkEnumeratePhysicalDevices(VkInstance i,IntBuffer count,PointerBuffer out){
        validate(i.id,"VkInstance",0);
        if(out!=null){
            if(!out.hasRemaining()||count.get(count.position())<1){count.put(count.position(),0);return 5;}
            write(out,physical);
        }
        count.put(count.position(),1);return 0;
    }
    public static int vkCreateDevice(VkPhysicalDevice p,VkDeviceCreateInfo info,VkAllocationCallbacks a,PointerBuffer out){
        validate(p.id,"VkPhysicalDevice",instance);
        if(device!=0||a!=null||!info.initialized||!out.hasRemaining())return -3;
        if(!extensions(info.ppEnabledExtensionNames,"VK_KHR_swapchain"))return -7;
        if(info.pNext!=0||info.pEnabledFeatures!=null)return -8;
        var q=info.pQueueCreateInfos;
        if(q==null||!q.initialized||q.family!=0||q.priorities==null||q.priorities.remaining()!=1)return -3;
        float priority=q.priorities.get(q.priorities.position());
        if(!(priority>=0&&priority<=1)||send("ready")!=1)return -3;
        device=add("VkDevice",physical,null);queue=add("VkQueue",device,priority);write(out,device);return 0;
    }
    public static void vkDestroyDevice(VkDevice d,VkAllocationCallbacks a){
        checkDevice(d);if(a!=null)throw new UnsupportedOperationException("allocator");
        org.lwjgl.util.vma.Vma.releaseDevice(device);remove(device);device=queue=0;
    }
    public static void vkGetDeviceQueue(VkDevice d,int family,int index,PointerBuffer out){
        checkDevice(d);if(family!=0||index!=0)throw new IllegalArgumentException("queue");write(out,queue);
    }
    public static int vkDeviceWaitIdle(VkDevice d){checkDevice(d);return send("idle")==1?0:-4;}
    public static int vkQueueWaitIdle(VkQueue q){validate(q.id,"VkQueue",device);return vkDeviceWaitIdle(q.owner);}
    public static int vkCreateShaderModule(VkDevice d,VkShaderModuleCreateInfo info,VkAllocationCallbacks a,LongBuffer out){
        checkDevice(d);
        if(!info.initialized||a!=null||info.pCode==null||!out.hasRemaining()||out.isReadOnly())return -3;
        ByteBuffer b=info.pCode.duplicate().order(ByteOrder.LITTLE_ENDIAN);
        if(b.remaining()<20||b.remaining()>4194304||b.remaining()%4!=0||b.getInt(b.position())!=0x07230203)return -1000012000;
        long id=add("shader",d.id,null);
        if(upload("shader",id,b)!=1){remove(id);return -1000012000;}
        out.put(out.position(),id);return 0;
    }
    private static void destroy(VkDevice d,long id,String kind,VkAllocationCallbacks a){
        checkDevice(d);if(id==0)return;
        if(a!=null)throw new UnsupportedOperationException("allocator");
        validate(id,kind,d.id);remove(id);
    }
    public static void vkDestroyShaderModule(VkDevice d,long id,VkAllocationCallbacks a){destroy(d,id,"shader",a);}
    public static void vkDestroyPipeline(VkDevice d,long id,VkAllocationCallbacks a){destroy(d,id,"pipeline",a);}
    public static void vkDestroyBuffer(VkDevice d,long id,VkAllocationCallbacks a){destroy(d,id,"buffer",a);}
    static final class Commands {
        final long pool;
        long image;
        boolean started,ended,once;
        int[] words=new int[64];
        int used;
        Commands(long pool){this.pool=pool;}
        void clear(){image=0;started=ended=once=false;used=0;}
        void append(int... data){
            if(used+data.length>1048576)throw new IllegalStateException("command limit");
            if(used+data.length>words.length)words=Arrays.copyOf(words,words.length*2);
            System.arraycopy(data,0,words,used,data.length);used+=data.length;
        }
    }
    public static int vkCreateCommandPool(VkDevice d,VkCommandPoolCreateInfo info,VkAllocationCallbacks a,LongBuffer out){
        checkDevice(d);
        if(!info.initialized||a!=null||info.queueFamilyIndex!=0||(info.flags&~3)!=0||out.isReadOnly()||!out.hasRemaining())return -3;
        out.put(out.position(),add("pool",device,info.flags));return 0;
    }
    private static List<Long> members(VkDevice d,long pool){
        validate(pool,"pool",d.id);
        List<Long> ids=new ArrayList<>();
        resources.forEach((id,r)->{if(r.data instanceof Commands c&&c.pool==pool)ids.add(id);});
        return ids;
    }
    public static void vkDestroyCommandPool(VkDevice d,long pool,VkAllocationCallbacks a){
        if(pool==0)return;
        if(a!=null)throw new UnsupportedOperationException("allocator");
        for(long id:members(d,pool))remove(id);
        remove(pool);
    }
    public static int vkResetCommandPool(VkDevice d,long pool,int flags){
        if((flags&~1)!=0)return -8;
        for(long id:members(d,pool)){
            Commands c=(Commands)resources.get(id).data;c.clear();if(flags==1)c.words=new int[64];
        }
        return 0;
    }
    public static int vkAllocateCommandBuffers(VkDevice d,VkCommandBufferAllocateInfo info,PointerBuffer out){
        validate(info.commandPool,"pool",d.id);
        if(!info.initialized||info.level!=0||info.commandBufferCount!=out.remaining()||!out.hasRemaining())return -3;
        int start=out.position();
        while(out.hasRemaining())out.put(add("VkCommandBuffer",device,new Commands(info.commandPool)));
        out.position(start);return 0;
    }
    public static void vkFreeCommandBuffers(VkDevice d,long pool,PointerBuffer list){
        validate(pool,"pool",d.id);
        for(int i=list.position();i<list.limit();i++){
            long id=list.get(i);if(id==0)continue;
            if(((Commands)validate(id,"VkCommandBuffer",device).data).pool!=pool)throw new IllegalArgumentException("pool");
            remove(id);
        }
    }
    static Commands commands(VkCommandBuffer c){return (Commands)validate(c.id,"VkCommandBuffer",device).data;}
    static Commands recording(VkCommandBuffer c){
        Commands v=commands(c);if(!v.started||v.ended)throw new IllegalStateException("not recording");return v;
    }
    public static int vkBeginCommandBuffer(VkCommandBuffer c,VkCommandBufferBeginInfo info){
        Commands v=commands(c);
        if(!info.initialized||v.started||(info.flags&~1)!=0||v.ended&&((int)resources.get(v.pool).data&2)==0)return -3;
        v.clear();v.started=true;v.once=info.flags==1;return 0;
    }
    public static int vkEndCommandBuffer(VkCommandBuffer c){
        Commands v=recording(c);v.started=false;v.ended=true;return 0;
    }
    public static void vkCmdBindPipeline(VkCommandBuffer c,int point,long pipeline){
        if(point!=0)throw new UnsupportedOperationException("graphics only");
        recording(c).append(1,ref(pipeline,"pipeline",device));
    }
    static int offset(long b,long at,int align,long n){
        int length=(int)validate(b,"buffer",device).data;
        if(at<0||at%align!=0||at>length-n)throw new IllegalArgumentException("buffer range");return (int)at;
    }
    public static void vkCmdBindVertexBuffers(VkCommandBuffer c,int first,LongBuffer buffers,LongBuffer offsets){
        if(first!=0||buffers.remaining()!=1||offsets.remaining()!=1)throw new UnsupportedOperationException("one vertex binding");
        long b=buffers.get(buffers.position());
        recording(c).append(2,(int)b,offset(b,offsets.get(offsets.position()),4,1));
    }
    public static void vkCmdBindIndexBuffer(VkCommandBuffer c,long b,long start,int type){
        if(type!=0&&type!=1)throw new UnsupportedOperationException("16/32-bit indices");
        recording(c).append(3,(int)b,offset(b,start,type==0?2:4,1),type);
    }
    public static void vkCmdDraw(VkCommandBuffer c,int n,int instances,int start,int first){
        recording(c).append(4,n,instances,start,first);
    }
    public static void vkCmdDrawIndexed(VkCommandBuffer c,int n,int instances,int start,int base,int first){
        recording(c).append(5,n,instances,start,base,first);
    }
    private static void indirect(VkCommandBuffer c,long b,long start,int n,int stride,int size){
        if(n<0||n>65536||n>1&&(stride<size||stride%4!=0))throw new IllegalArgumentException("indirect range");
        if(n!=0)recording(c).append(size==16?6:7,(int)b,offset(b,start,4,(n-1L)*stride+size),n,stride);
    }
    public static void vkCmdDrawIndirect(VkCommandBuffer c,long b,long start,int n,int stride){indirect(c,b,start,n,stride,16);}
    public static void vkCmdDrawIndexedIndirect(VkCommandBuffer c,long b,long start,int n,int stride){indirect(c,b,start,n,stride,20);}
    public static void vkCmdSetScissor(VkCommandBuffer c,int first,VkRect2D.Buffer s){
        if(first!=0)throw new UnsupportedOperationException("one scissor");
        recording(c).append(8,s.offset().a,s.offset().b,s.extent().a,s.extent().b);
    }
    private static int bits(float x){if(!Float.isFinite(x))throw new IllegalArgumentException("viewport");return Float.floatToIntBits(x);}
    public static void vkCmdSetViewport(VkCommandBuffer c,int first,VkViewport.Buffer v){
        if(first!=0||v.height<=0)throw new UnsupportedOperationException("one upright viewport");
        recording(c).append(9,bits(v.x),bits(v.y),bits(v.width),bits(v.height),bits(v.minDepth),bits(v.maxDepth));
    }
    static final class Semaphore {boolean timeline;long value;}
    static Semaphore sem(long id){return (Semaphore)validate(id,"semaphore",device).data;}
    public static int vkCreateSemaphore(VkDevice d,VkSemaphoreCreateInfo info,VkAllocationCallbacks a,LongBuffer out){
        checkDevice(d);if(!info.initialized||a!=null||!out.hasRemaining()||out.isReadOnly())return -3;
        Semaphore s=new Semaphore();
        if(info.pNext!=null){
            var p=info.pNext;
            if(!p.initialized||p.semaphoreType<0||p.semaphoreType>1||p.semaphoreType==0&&p.initialValue!=0)return -8;
            s.timeline=p.semaphoreType==1;s.value=p.initialValue;
        }
        out.put(out.position(),add("semaphore",device,s));return 0;
    }
    public static void vkDestroySemaphore(VkDevice d,long id,VkAllocationCallbacks a){destroy(d,id,"semaphore",a);}
    public static int vkWaitSemaphores(VkDevice d,VkSemaphoreWaitInfo info,long timeout){
        checkDevice(d);
        if(!info.initialized||info.semaphoreCount<1||info.semaphoreCount>info.pSemaphores.remaining()||info.semaphoreCount>info.pValues.remaining())return -3;
        for(int i=0;i<info.semaphoreCount;i++){
            Semaphore s=sem(info.pSemaphores.get(info.pSemaphores.position()+i));
            if(!s.timeline)return -8;
            if(Long.compareUnsigned(s.value,info.pValues.get(info.pValues.position()+i))<0)return timeout==0?2:-8;
        }
        return 0;
    }
}
