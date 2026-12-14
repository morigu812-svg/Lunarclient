package org.lwjgl.vulkan;
import java.nio.*;
import java.util.*;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.*;
import static org.lwjgl.vulkan.WebGPUDriver.*;

// Vulkan subset for a single WebGPU graphics queue. Unavailable extensions fail closed.
public final class VK12 {
    public static final int VK_API_VERSION_1_1=0x401000,VK_API_VERSION_1_2=0x402000;
    public static long vkGetInstanceProcAddr(VkInstance i,CharSequence key){
        if(current==null||key==null||i!=null&&i.id!=instance)return 0;
        if(i==null&&!Set.of("vkGetInstanceProcAddr","vkCreateInstance").contains(key.toString()))return 0;
        return current.lib.getFunctionAddress(key);
    }
    static boolean extensions(PointerBuffer names,String... supported){
        if(names!=null)for(int n=names.position();n<names.limit();n++)
            if(!Arrays.asList(supported).contains(MemoryUtil.memUTF8(names.get(n))))return false;
        return true;
    }
    static void write(PointerBuffer out,long id){
        if(!out.hasRemaining())throw new BufferOverflowException();
        out.put(out.position(),id); // absolute output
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
        if(!extensions(info.ppEnabledExtensionNames,"VK_KHR_swapchain","VK_KHR_synchronization2","VK_EXT_vertex_attribute_divisor"))return -7;
        if(info.pEnabledFeatures!=null){
            long base=info.pEnabledFeatures.address();
            for(int i=0;i<55;i++){
                if(MemoryUtil.memGetInt(base+4L*i)==0)continue;
                if(i!=9&&i!=19&&!(i==10&&indirectFirst))return -8;
            }
        }
        Set<Long> seen=new HashSet<>();
        for(long ptr=info.pNext;ptr!=0;ptr=VkPhysicalDeviceProperties2.npNext(ptr)){
            if(!seen.add(ptr)||seen.size()>64)return -3;
            int type=VkPhysicalDeviceProperties2.nsType(ptr);
            if(type==49){if(!drawParameters&&MemoryUtil.memGetInt(ptr+16)!=0)return -8;}
            else if(type!=51&&type!=1000314007&&type!=1000190002)return -8;
        }
        var q=info.pQueueCreateInfos;
        if(q==null||!q.initialized||q.family!=0||q.priorities==null||q.priorities.remaining()!=1)return -3;
        float priority=q.priorities.get(q.priorities.position());
        if(!(priority>=0&&priority<=1)||send("ready")!=1)return -3;
        device=add("VkDevice",physical,null);queue=add("VkQueue",device,new NVDeviceDiagnosticCheckpoints.State());write(out,device);return 0;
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
        final ArrayDeque<String> labels=new ArrayDeque<>();
        final long pool;
        RenderPass pass;
        int subpass;
        final List<int[]> timestamps=new ArrayList<>();
        long marker;
        long image;
        boolean started,ended,once;
        int[] words=new int[64];
        int used;
        Commands(long pool){this.pool=pool;}
        void clear(){labels.clear();pass=null;timestamps.clear();marker=0;image=0;started=ended=once=false;used=0;}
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
        Commands v=recording(c);if(v.pass!=null)return -3;v.started=false;v.ended=true;return 0;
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
        if(first<0||buffers.remaining()>8-first||buffers.remaining()!=offsets.remaining())throw new IllegalArgumentException("vertex slots");
        for(int i=0;i<buffers.remaining();i++){
            long b=buffers.get(buffers.position()+i);
            recording(c).append(25,first+i,(int)b,offset(b,offsets.get(offsets.position()+i),4,1));
        }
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
    static final class Semaphore {
        boolean timeline;
        volatile long value;
        synchronized void complete(long update){
            value=update;
            notifyAll();
        }
        synchronized int await(long target,long start,long timeout){
            while(Long.compareUnsigned(value,target)<0){
                long elapsed=System.nanoTime()-start;
                if(timeout>=0&&elapsed>=timeout)return 2;
                long ns=timeout<0?1000000000L:Math.min(1000000000L,timeout-elapsed);
                try{wait(ns/1000000,(int)(ns%1000000));}
                catch(InterruptedException e){Thread.currentThread().interrupt();return -4;}
            }
            return 0;
        }
    }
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
        long start=System.nanoTime();
        for(int i=0;i<info.semaphoreCount;i++){
            Semaphore s=sem(info.pSemaphores.get(info.pSemaphores.position()+i));
            if(!s.timeline)return -8;
            int status=s.await(info.pValues.get(info.pValues.position()+i),start,timeout);
            if(status!=0)return status;
        }
        return 0;
    }
    // Extra commands
    private static int enumerate(CharSequence layer,IntBuffer count,VkExtensionProperties.Buffer list,String... names){
        if(layer!=null)return -6;
        int pos=count.position(),n=names.length;
        if(list!=null){
            n=Math.min(Math.min(count.get(pos),list.remaining()),n);
            if(n<0)return -3;
            for(int i=0;i<n;i++)list.get(list.position()+i).extensionNameString=names[i];
        }
        count.put(pos,n);return n==names.length?0:5;
    }
    public static int vkEnumerateDeviceExtensionProperties(VkPhysicalDevice p,CharSequence layer,IntBuffer count,VkExtensionProperties.Buffer out){
        validate(p.id,"VkPhysicalDevice",instance);
        return enumerate(layer,count,out,"VK_KHR_swapchain","VK_KHR_synchronization2","VK_EXT_vertex_attribute_divisor");
    }
    public static int vkEnumerateInstanceExtensionProperties(CharSequence layer,IntBuffer count,VkExtensionProperties.Buffer out){
        return enumerate(layer,count,out,"VK_KHR_surface");
    }
    public static int vkEnumerateInstanceLayerProperties(IntBuffer count,VkLayerProperties.Buffer out){
        count.put(count.position(),0);return 0;
    }
    public static void vkGetPhysicalDeviceQueueFamilyProperties(VkPhysicalDevice p,IntBuffer count,VkQueueFamilyProperties.Buffer out){
        validate(p.id,"VkPhysicalDevice",instance);
        int pos=count.position();
        if(out!=null){
            if(!out.hasRemaining()||count.get(pos)<1){count.put(pos,0);return;}
            var q=out.get(out.position());q.queueFlags=compute?7:5;q.queueCount=1;
        }
        count.put(pos,1);
    }
    public static void vkGetPhysicalDeviceProperties(VkPhysicalDevice p,VkPhysicalDeviceProperties out){
        validate(p.id,"VkPhysicalDevice",instance);
        out.deviceNameString="Kazu WebGPU";out.apiVersion=VK_API_VERSION_1_2;
        var l=out.limits;l.maxDrawIndirectCount=65536;l.maxImageDimension2D=8192;
        l.maxSamplerAnisotropy=16;l.minUniformBufferOffsetAlignment=256;l.timestampPeriod=1;
    }
    public static void vkGetPhysicalDeviceProperties2(VkPhysicalDevice p,VkPhysicalDeviceProperties2 out){
        vkGetPhysicalDeviceProperties(p,out.properties);
        for(ManagedVk node=out.next;node!=null;node=node.next){
            if(node instanceof VkPhysicalDeviceDriverProperties dr){
                dr.driverNameString="WebGPU";dr.driverInfoString="Kazu managed graphics subset";
            }else if(node instanceof VkPhysicalDeviceMultiDrawPropertiesEXT md)md.maxMultiDrawCount=65536;
            else if(node instanceof VkPhysicalDeviceVulkan11Properties m)m.maxMemoryAllocationSize=67108864;
            else if(node instanceof VkPhysicalDeviceIDProperties ip)ip.deviceLUIDValid=false;
        }
    }
    public static void vkGetPhysicalDeviceFeatures2(VkPhysicalDevice p,VkPhysicalDeviceFeatures2 out){
        validate(p.id,"VkPhysicalDevice",instance);
        long address=out.address()+VkPhysicalDeviceFeatures2.FEATURES;
        MemoryUtil.memSet(address,0,55*4);
        MemoryUtil.memPutInt(address+VkPhysicalDeviceFeatures.MULTIDRAWINDIRECT,1);
        MemoryUtil.memPutInt(address+VkPhysicalDeviceFeatures.SAMPLERANISOTROPY,1);
        MemoryUtil.memPutInt(address+VkPhysicalDeviceFeatures.DRAWINDIRECTFIRSTINSTANCE,indirectFirst?1:0);
        long ptr=out.pNext();
        Set<Long> seen=new HashSet<>();
        while(ptr!=0){
            if(!seen.add(ptr)||seen.size()>64)throw new IllegalArgumentException("feature chain");
            int type=VkPhysicalDeviceProperties2.nsType(ptr);
            if(type==51){
                MemoryUtil.memPutInt(ptr+VkPhysicalDeviceVulkan12Features.HOSTQUERYRESET,1);
                MemoryUtil.memPutInt(ptr+VkPhysicalDeviceVulkan12Features.TIMELINESEMAPHORE,1);
            }
            if(type==49&&drawParameters)MemoryUtil.memPutInt(ptr+VkPhysicalDeviceVulkan11Features.SHADERDRAWPARAMETERS,1);
            if(type==1000190002)MemoryUtil.memPutInt(ptr+VkPhysicalDeviceVertexAttributeDivisorFeaturesEXT.VERTEXATTRIBUTEINSTANCERATEDIVISOR,1);
            if(type==1000314007)MemoryUtil.memPutInt(ptr+VkPhysicalDeviceSynchronization2Features.SYNCHRONIZATION2,1);
            ptr=VkPhysicalDeviceProperties2.npNext(ptr);
        }
    }
    public static void vkGetPhysicalDeviceMemoryProperties(VkPhysicalDevice p,VkPhysicalDeviceMemoryProperties out){
        validate(p.id,"VkPhysicalDevice",instance);
        out.memoryHeapCount=1;out.memoryTypeCount=1;out.memoryHeaps.size=67108864;
        out.memoryHeaps.flags=0;out.memoryTypes.heapIndex=0;out.memoryTypes.propertyFlags=6;
    }
    public static void vkGetPhysicalDeviceExternalSemaphoreProperties(VkPhysicalDevice p,VkPhysicalDeviceExternalSemaphoreInfo info,VkExternalSemaphoreProperties out){
        validate(p.id,"VkPhysicalDevice",instance);
        out.externalSemaphoreFeatures=0;
    }
    public static int vkGetPhysicalDeviceImageFormatProperties2(VkPhysicalDevice p,VkPhysicalDeviceImageFormatInfo2 info,VkImageFormatProperties2 out){
        validate(p.id,"VkPhysicalDevice",instance);
        if(out.next instanceof VkExternalImageFormatProperties e)e.externalMemoryProperties.externalMemoryFeatures=0;
        return info.next==null&&info.type==1&&info.tiling==0&&supportedImage(info.format,info.usage)?0:-11;
    }
    private static boolean supportedImage(int format,int usage){
        return Set.of(37,43,44,50,126,129).contains(format)&&(usage&~(7|16|32|128))==0&&usage!=0;
    }
    static class Texture {
        final int w,h,format,usage;
        long memory;
        Texture(VkImageCreateInfo info){
            w=info.extent.width;h=info.extent.height;format=info.format;usage=info.usage;
        }
        long bytes(){return 4L*w*h;}
    }
    static class Memory {long size,bound,dedicated;}
    record View(long image,int format,int w,int h){}
    static View describe(long image){
        var r=validate(image,"image",device);
        if(r.data instanceof Texture t){
            if(t.memory==0)throw new IllegalStateException("unbound image");
            return new View(image,t.format,t.w,t.h);
        }
        return new View(image,37,width,height);
    }
    static int make(VkDevice d,ManagedVk info,VkAllocationCallbacks a,LongBuffer out,String kind,Object data){
        checkDevice(d);
        if(a!=null||info.structureType==0||out.isReadOnly()||!out.hasRemaining())return -3;
        out.put(out.position(),add(kind,d.id,data));return 0;
    }
    public static int vkCreateImage(VkDevice d,VkImageCreateInfo info,VkAllocationCallbacks a,LongBuffer out){
        if(info.next!=null||info.flags!=0||info.tiling!=0||info.mipLevels!=1||info.samples!=1||info.arrayLayers!=1||
            info.imageType!=1||info.sharingMode!=0||info.extent.depth!=1||!supportedImage(info.format,info.usage))return -11;
        var t=new Texture(info);
        if(t.w<=0||t.h<=0||t.w>8192||t.h>8192||t.bytes()>67108864)return -2;
        return make(d,info,a,out,"image",t);
    }
    public static void vkGetImageMemoryRequirements(VkDevice d,long image,VkMemoryRequirements out){
        checkDevice(d);var t=(Texture)validate(image,"image",d.id).data;
        out.size=t.bytes();out.memoryTypeBits=1;
    }
    public static int vkAllocateMemory(VkDevice d,VkMemoryAllocateInfo info,VkAllocationCallbacks a,LongBuffer out){
        if(info.memoryTypeIndex!=0||info.allocationSize<=0||info.allocationSize>67108864)return -2;
        Memory m=new Memory();m.size=info.allocationSize;
        for(ManagedVk p=info.next;p!=null;p=p.next){
            if(p instanceof VkMemoryDedicatedAllocateInfo dedicated)m.dedicated=dedicated.image;
            else return -1000072003;
        }
        long total=m.size;
        for(Resource r:resources.values())if(r.data instanceof Memory other)total+=other.size;
        if(total>67108864)return -2;
        return make(d,info,a,out,"memory",m);
    }
    public static int vkBindImageMemory(VkDevice d,long image,long memory,long offset){
        checkDevice(d);
        var t=(Texture)validate(image,"image",d.id).data;
        var m=(Memory)validate(memory,"memory",d.id).data;
        if(m.bound!=0||t.memory!=0||offset!=0||m.size<t.bytes()||m.dedicated!=0&&m.dedicated!=image)return -8;
        if(send("texture",(int)image,t.w,t.h,t.format,t.usage)!=1)return -2;
        t.memory=memory;m.bound=image;return 0;
    }
    public static void vkDestroyImage(VkDevice d,long id,VkAllocationCallbacks a){
        if(id==0)return;
        Texture t=(Texture)validate(id,"image",d.id).data;
        if(t.memory!=0)((Memory)validate(t.memory,"memory",d.id).data).bound=0;
        destroy(d,id,"image",a);
    }
    public static void vkFreeMemory(VkDevice d,long id,VkAllocationCallbacks a){
        if(id!=0&&((Memory)validate(id,"memory",d.id).data).bound!=0)throw new IllegalStateException("image bound");
        destroy(d,id,"memory",a);
    }
    static boolean whole(VkImageSubresourceRange r){
        return r.baseArrayLayer==0&&r.baseMipLevel==0&&r.levelCount==1&&r.layerCount==1;
    }
    public static int vkCreateImageView(VkDevice d,VkImageViewCreateInfo info,VkAllocationCallbacks a,LongBuffer out){
        var view=describe(info.image);
        if(info.viewType!=1||info.format!=view.format||!whole(info.subresourceRange))return -8;
        return make(d,info,a,out,"view",view);
    }
    public static void vkDestroyImageView(VkDevice d,long id,VkAllocationCallbacks a){destroy(d,id,"view",a);}
    record BufferView(long buffer,int offset,int size,int format){}
    public static int vkCreateBufferView(VkDevice d,VkBufferViewCreateInfo info,VkAllocationCallbacks a,LongBuffer out){
        int size=(int)validate(info.buffer,"buffer",d.id).data;
        long n=info.range==-1?size-info.offset:info.range;
        if(n<=0||n%4!=0||n>size||!Set.of(37,98,99,100).contains(info.format))return -11;
        int start=offset(info.buffer,info.offset,4,n);
        return make(d,info,a,out,"bufferView",new BufferView(info.buffer,start,(int)n,info.format));
    }
    public static void vkDestroyBufferView(VkDevice d,long id,VkAllocationCallbacks a){destroy(d,id,"bufferView",a);}
    public static int vkCreateSampler(VkDevice d,VkSamplerCreateInfo info,VkAllocationCallbacks a,LongBuffer out){
        if(info.mipLodBias!=0||info.anisotropyEnable&&(!(info.maxAnisotropy>=1&&info.maxAnisotropy<=16)
            ||info.minFilter!=1||info.magFilter!=1||info.mipmapMode!=1))return -8;
        int status=make(d,info,a,out,"sampler",null);if(status!=0)return status;
        long id=out.get(out.position());
        if(send("sampler",(int)id,info.addressModeU,info.addressModeV,info.minFilter,info.magFilter,info.mipmapMode,bits(info.maxLod),info.anisotropyEnable?(int)info.maxAnisotropy:1)!=1){
            remove(id);out.put(out.position(),0);return -8;
        }
        return 0;
    }
    public static void vkDestroySampler(VkDevice d,long id,VkAllocationCallbacks a){destroy(d,id,"sampler",a);}
    static void plane(VkImageSubresourceLayers s){
        if(s.layerCount!=1||s.baseArrayLayer!=0||s.mipLevel!=0||s.aspectMask!=1)throw new UnsupportedOperationException("single color plane");
    }
    static void region(View v,VkOffset3D at,VkExtent3D size){
        if(at.x<0||at.y<0||at.z!=0||size.depth!=1||size.width<1||size.height<1||at.x>v.w-size.width||at.y>v.h-size.height)
            throw new IllegalArgumentException("image region");
    }
    public static void vkCmdCopyBuffer(VkCommandBuffer cmd,long from,long to,VkBufferCopy.Buffer copies){
        if(from==to)throw new UnsupportedOperationException("self copy");
        for(var r:copies){
            if(r.size<=0||r.size%4!=0)throw new IllegalArgumentException("copy size");
            recording(cmd).append(10,(int)from,(int)to,offset(from,r.srcOffset,4,r.size),offset(to,r.dstOffset,4,r.size),(int)r.size);
        }
    }
    private static void transfer(VkCommandBuffer cmd,int op,long buffer,long image,VkBufferImageCopy.Buffer copies){
        var v=describe(image);
        for(var r:copies){
            plane(r.imageSubresource);var at=r.imageOffset;var ext=r.imageExtent;region(v,at,ext);
            int row=r.bufferRowLength==0?ext.width:r.bufferRowLength;
            if(row<ext.width||row>16777216)throw new IllegalArgumentException("stride");
            long n=((long)row*(ext.height-1)+ext.width)*4;
            recording(cmd).append(op,(int)buffer,(int)image,offset(buffer,r.bufferOffset,4,n),row*4,at.x,at.y,ext.width,ext.height);
        }
    }
    public static void vkCmdCopyBufferToImage(VkCommandBuffer c,long b,long image,int layout,VkBufferImageCopy.Buffer copies){transfer(c,11,b,image,copies);}
    public static void vkCmdCopyImageToBuffer(VkCommandBuffer c,long image,int layout,long b,VkBufferImageCopy.Buffer copies){transfer(c,12,b,image,copies);}
    public static void vkCmdCopyImage(VkCommandBuffer cmd,long from,int a,long to,int b,VkImageCopy.Buffer copies){
        var src=describe(from);var dst=describe(to);
        if(src.format!=dst.format||from==to)throw new UnsupportedOperationException("incompatible copy");
        for(var r:copies){
            plane(r.srcSubresource);plane(r.dstSubresource);region(src,r.srcOffset,r.extent);region(dst,r.dstOffset,r.extent);
            recording(cmd).append(13,(int)from,(int)to,r.srcOffset.x,r.srcOffset.y,r.dstOffset.x,r.dstOffset.y,r.extent.width,r.extent.height);
        }
    }
    public static void vkCmdBlitImage(VkCommandBuffer cmd,long from,int a,long to,int b,VkImageBlit.Buffer copies,int filter){
        var src=describe(from);var dst=describe(to);
        if(from==to||filter<0||filter>1)throw new UnsupportedOperationException("blit parameters");
        for(var r:copies){
            plane(r.srcSubresource);plane(r.dstSubresource);
            var x=r.srcOffsets.get(0);var y=r.srcOffsets.get(1);var p=r.dstOffsets.get(0);var q=r.dstOffsets.get(1);
            if(x.z!=0||p.z!=0||y.z!=1||q.z!=1||x.x==y.x||x.y==y.y||p.x==q.x||p.y==q.y)throw new IllegalArgumentException("blit area");
            recording(cmd).append(14,(int)from,(int)to,x.x,x.y,y.x,y.y,p.x,p.y,q.x,q.y,filter);
        }
    }
    public static void vkCmdClearColorImage(VkCommandBuffer c,long image,int layout,VkClearColorValue clear,VkImageSubresourceRange range){
        if(!whole(range)||range.aspectMask!=1||describe(image).format>=126)throw new IllegalArgumentException("clear plane");
        float[] v=clear.values;recording(c).append(15,(int)image,bits(v[0]),bits(v[1]),bits(v[2]),bits(v[3]));
    }
    public static void vkCmdClearDepthStencilImage(VkCommandBuffer c,long image,int layout,VkClearDepthStencilValue clear,VkImageSubresourceRange range){
        if(!whole(range)||describe(image).format<126||(range.aspectMask&6)==0)throw new IllegalArgumentException("depth clear");
        recording(c).append(16,(int)image,bits(clear.depth),clear.stencil,range.aspectMask);
    }
    public static void vkCmdPipelineBarrier(VkCommandBuffer c,int src,int dst,int flags,VkMemoryBarrier.Buffer mem,VkBufferMemoryBarrier.Buffer buf,VkImageMemoryBarrier.Buffer images){
        if(buf!=null||mem!=null)throw new UnsupportedOperationException("native barrier arrays");
        if(images!=null)for(var r:images)describe(r.image);
        recording(c).append(17);
    }
    record Binding(int type,int stages){}
    static class Layout extends TreeMap<Integer,Binding>{}
    static final class Pool {
        int remaining;
        final int max;
        final Map<Integer,Integer> capacity=new HashMap<>(),used=new HashMap<>();
        Pool(int n){max=remaining=n;}
    }
    record Slot(int type,int id,int offset,int size){}
    static final class Descriptor {
        final long layout;
        final Layout bindings;
        final Map<Integer,Slot> values=new HashMap<>();
        Descriptor(long id){layout=id;bindings=(Layout)validate(id,"setLayout",device).data;}
    }
    record PipelineLayout(long[] sets,int bytes){}
    static Descriptor descriptor(long id){
        var r=resources.get(id);
        if(r==null||!(r.data instanceof Descriptor set))throw new IllegalStateException("invalid set");
        validate(r.parent,"descriptorPool",device);return set;
    }
    public static int vkCreateDescriptorSetLayout(VkDevice d,VkDescriptorSetLayoutCreateInfo info,VkAllocationCallbacks a,LongBuffer out){
        Layout l=new Layout();
        if(info.pBindings!=null)for(var b:info.pBindings){
            if(b.binding<0||b.descriptorCount!=1||!Set.of(0,2,6,7,8,9).contains(b.descriptorType)||
                l.put(b.binding,new Binding(b.descriptorType,b.stageFlags))!=null)return -8;
        }
        return make(d,info,a,out,"setLayout",l);
    }
    public static void vkDestroyDescriptorSetLayout(VkDevice d,long id,VkAllocationCallbacks a){destroy(d,id,"setLayout",a);}
    public static int vkCreateDescriptorPool(VkDevice d,VkDescriptorPoolCreateInfo info,VkAllocationCallbacks a,LongBuffer out){
        if(info.maxSets<=0)return -3;
        Pool pool=new Pool(info.maxSets);
        if(info.pPoolSizes!=null)for(var s:info.pPoolSizes){
            if(s.descriptorCount<1)return -3;pool.capacity.merge(s.type,s.descriptorCount,Math::addExact);
        }
        return make(d,info,a,out,"descriptorPool",pool);
    }
    public static int vkAllocateDescriptorSets(VkDevice d,VkDescriptorSetAllocateInfo info,LongBuffer out){
        var pool=(Pool)validate(info.descriptorPool,"descriptorPool",d.id).data;
        var ids=info.pSetLayouts.duplicate();
        if(ids.remaining()>pool.remaining||ids.remaining()>out.remaining()||out.isReadOnly())return -1000069000;
        List<Descriptor> sets=new ArrayList<>();
        var used=new HashMap<>(pool.used);
        while(ids.hasRemaining()){
            var s=new Descriptor(ids.get());sets.add(s);
            for(var b:s.bindings.values())if(used.merge(b.type,1,Integer::sum)>pool.capacity.getOrDefault(b.type,0))return -1000069000;
        }
        pool.used.putAll(used);pool.remaining-=sets.size();
        for(int i=0;i<sets.size();i++)out.put(out.position()+i,add("descriptor",info.descriptorPool,sets.get(i)));
        return 0;
    }
    public static int vkResetDescriptorPool(VkDevice d,long id,int flags){
        Pool p=(Pool)validate(id,"descriptorPool",d.id).data;if(flags!=0)return -8;
        resources.entrySet().removeIf(e->e.getValue().parent==id);
        p.used.clear();p.remaining=p.max;return 0;
    }
    public static void vkDestroyDescriptorPool(VkDevice d,long id,VkAllocationCallbacks a){destroy(d,id,"descriptorPool",a);}
    public static void vkUpdateDescriptorSets(VkDevice d,VkWriteDescriptorSet.Buffer writes,VkCopyDescriptorSet.Buffer copies){
        checkDevice(d);if(copies!=null)throw new UnsupportedOperationException("descriptor copies");
        for(var w:writes){
            Descriptor set=descriptor(w.dstSet);
            Binding bind=set.bindings.get(w.dstBinding);
            if(bind==null||bind.type!=w.descriptorType||w.dstArrayElement!=0||w.descriptorCount!=1)throw new IllegalArgumentException("binding");
            int id,start=0,n=0;
            if(bind.type<=2){
                var r=w.pImageInfo.get(w.pImageInfo.position());
                id=bind.type==0?ref(r.sampler,"sampler",device):(int)((View)validate(r.imageView,"view",device).data).image;
            }else{
                var r=w.pBufferInfo.get(w.pBufferInfo.position());
                id=ref(r.buffer,"buffer",device);
                n=Math.toIntExact(r.range==-1?(int)resources.get(r.buffer).data-r.offset:r.range);
                if(n<=0)throw new IllegalArgumentException("binding size");
                start=offset(r.buffer,r.offset,256,n);
            }
            set.values.put(w.dstBinding,new Slot(bind.type,id,start,n));
        }
    }
    public static int vkCreatePipelineLayout(VkDevice d,VkPipelineLayoutCreateInfo info,VkAllocationCallbacks a,LongBuffer out){
        long[] sets=new long[info.pSetLayouts==null?0:info.pSetLayouts.remaining()];
        if(sets.length>4)return -8;
        for(int i=0;i<sets.length;i++)validate(sets[i]=info.pSetLayouts.get(info.pSetLayouts.position()+i),"setLayout",d.id);
        int size=0;
        if(info.pPushConstantRanges!=null)for(var range:info.pPushConstantRanges){
            if(range.offset!=0||range.size<4||range.size>128||range.size%4!=0||sets.length>=4)return -8;
            size=Math.max(size,range.size);
        }
        return make(d,info,a,out,"layout",new PipelineLayout(sets,size));
    }
    public static void vkDestroyPipelineLayout(VkDevice d,long id,VkAllocationCallbacks a){destroy(d,id,"layout",a);}
    public static void vkCmdBindDescriptorSets(VkCommandBuffer cmd,int point,long layout,int first,LongBuffer sets,IntBuffer dynamic){
        var l=(PipelineLayout)validate(layout,"layout",device).data;
        if(point!=0)throw new UnsupportedOperationException("graphics sets only");
        var offsets=dynamic==null?IntBuffer.allocate(0):dynamic.duplicate();
        var c=recording(cmd);
        for(int i=sets.position();i<sets.limit();i++,first++){
            Descriptor s=descriptor(sets.get(i));
            if(s.layout!=l.sets[first]||s.values.size()!=s.bindings.size())throw new IllegalStateException("incomplete set");
            c.append(20,first,s.bindings.size());
            for(int key:s.bindings.keySet()){
                Slot v=s.values.get(key);
                int start=v.type==8||v.type==9?Math.addExact(v.offset,offsets.get()):v.offset;
                if(v.type>=6)offset(v.id,start,256,v.size);
                c.append(key,v.type,v.id,start,v.size);
            }
        }
        if(offsets.hasRemaining())throw new IllegalArgumentException("dynamic offsets");
    }
    public static void vkCmdPushConstants(VkCommandBuffer cmd,long layout,int stages,int start,ByteBuffer data){
        var l=(PipelineLayout)validate(layout,"layout",device).data;
        if(start!=0||data.remaining()!=l.bytes||l.bytes==0)throw new UnsupportedOperationException("whole push range only");
        var words=data.duplicate().order(ByteOrder.LITTLE_ENDIAN).asIntBuffer();
        var c=recording(cmd);c.append(21,words.remaining());while(words.hasRemaining())c.append(words.get());
    }
    record RenderPass(int format,int load,int store,int count){}
    record Frame(long pass,View target){}
    public static int vkCreateRenderPass2(VkDevice d,VkRenderPassCreateInfo2 info,VkAllocationCallbacks a,LongBuffer out){
        if(info.pAttachments==null||info.pAttachments.remaining()!=1||info.pSubpasses==null||!info.pSubpasses.hasRemaining())return -8;
        var color=info.pAttachments.get(info.pAttachments.position());
        if(color.samples!=1||!Set.of(37,43,44,50).contains(color.format))return -11;
        for(var sub:info.pSubpasses){
            if(sub.colorAttachmentCount!=1||sub.pDepthStencilAttachment!=null||sub.pInputAttachments!=null||
                sub.pColorAttachments==null||sub.pColorAttachments.get(sub.pColorAttachments.position()).attachment!=0)return -8;
        }
        return make(d,info,a,out,"pass",new RenderPass(color.format,color.loadOp,color.storeOp,info.pSubpasses.remaining()));
    }
    public static void vkDestroyRenderPass(VkDevice d,long id,VkAllocationCallbacks a){destroy(d,id,"pass",a);}
    public static int vkCreateFramebuffer(VkDevice d,VkFramebufferCreateInfo info,VkAllocationCallbacks a,LongBuffer out){
        var pass=(RenderPass)validate(info.renderPass,"pass",d.id).data;
        if(info.layers!=1||info.pAttachments.remaining()!=1)return -8;
        var view=(View)validate(info.pAttachments.get(info.pAttachments.position()),"view",d.id).data;
        if(view.w!=info.width||view.h!=info.height||view.format!=pass.format)return -8;
        return make(d,info,a,out,"frame",new Frame(info.renderPass,view));
    }
    public static void vkDestroyFramebuffer(VkDevice d,long id,VkAllocationCallbacks a){destroy(d,id,"frame",a);}
    public static void vkCmdBeginRenderPass2(VkCommandBuffer cmd,VkRenderPassBeginInfo info,VkSubpassBeginInfo sub){
        var frame=(Frame)validate(info.framebuffer,"frame",device).data;
        var pass=(RenderPass)validate(info.renderPass,"pass",device).data;
        var c=recording(cmd);
        VkRect2D area=info.renderArea;
        if(c.pass!=null||frame.pass!=info.renderPass||sub.contents!=0||area.offset().x()!=0||area.offset().y()!=0||
            area.extent().width()!=frame.target.w||area.extent().height()!=frame.target.h)throw new IllegalArgumentException("render pass");
        float[] v=pass.load==1?info.pClearValues.get(info.pClearValues.position()).color.values:new float[4];
        c.pass=pass;c.subpass=0;c.image=frame.target.image;
        c.append(22,(int)c.image,pass.load,pass.store,bits(v[0]),bits(v[1]),bits(v[2]),bits(v[3]));
    }
    public static void vkCmdNextSubpass(VkCommandBuffer cmd,int contents){
        var c=recording(cmd);
        if(c.pass==null||contents!=0||c.subpass+1>=c.pass.count)throw new IllegalStateException("subpass");
        c.subpass++;c.append(23);
    }
    public static void vkCmdEndRenderPass2(VkCommandBuffer cmd,VkSubpassEndInfo info){
        var c=recording(cmd);
        if(c.pass==null||c.subpass+1!=c.pass.count||info.structureType==0)throw new IllegalStateException("end pass");
        c.append(24);c.pass=null;
    }
    static int buildPipeline(VkDevice d,VkGraphicsPipelineCreateInfo info){
        var pass=(RenderPass)validate(info.renderPass,"pass",d.id).data;
        var layout=(PipelineLayout)validate(info.layout,"layout",d.id).data;
        var vertex=info.pVertexInputState;var raster=info.pRasterizationState;var depth=info.pDepthStencilState;
        var ms=info.pMultisampleState;
        if(info.structureType==0||vertex==null||raster==null||info.pStages==null||info.pStages.remaining()!=2||info.subpass>=pass.count||
            raster.cullMode>2||raster.polygonMode!=0||raster.depthBiasEnable||raster.lineWidth!=1||
            depth!=null&&(depth.depthTestEnable||depth.depthWriteEnable||depth.stencilTestEnable)||
            ms!=null&&(ms.rasterizationSamples!=1||ms.sampleShadingEnable)||
            info.pViewportState==null||info.pViewportState.viewportCount!=1||info.pViewportState.scissorCount!=1||
            info.pInputAssemblyState==null||info.pColorBlendState==null||info.pColorBlendState.pAttachments.remaining()!=1)return -8;
        int vs=0,fs=0;
        for(var stage:info.pStages){
            int shader=ref(stage.module,"shader",device);
            String name=EXTDebugUtils.decode(stage.pName);
            if(stage.stage==1&&(name.equals("vs")||name.equals("main")))vs=shader;
            else if(stage.stage==16&&(name.equals("fs")||name.equals("main")))fs=shader;
            else return -8;
        }
        if(vs==0||fs==0)return -8;
        int[] strides=new int[8],rates=new int[8],divisors=new int[8];
        Arrays.fill(divisors,1);
        int slots=0;
        if(vertex.pVertexBindingDescriptions!=null)for(var b:vertex.pVertexBindingDescriptions){
            if(b.binding<0||b.binding>=8||b.stride<4||b.stride%4!=0||b.stride>2048||strides[b.binding]!=0||b.inputRate<0||b.inputRate>1)return -8;
            strides[b.binding]=b.stride;rates[b.binding]=b.inputRate;slots=Math.max(slots,b.binding+1);
        }
        if(vertex.next instanceof VkPipelineVertexInputDivisorStateCreateInfoEXT ext){
            for(var div:ext.pVertexBindingDivisors){
                if(div.binding<0||div.binding>=slots||rates[div.binding]!=1||div.divisor<1||div.divisor>256)return -8;
                divisors[div.binding]=div.divisor;
            }
        }else if(vertex.next!=null)return -8;
        var blend=info.pColorBlendState.pAttachments.get(info.pColorBlendState.pAttachments.position());
        int count=vertex.pVertexAttributeDescriptions==null?0:vertex.pVertexAttributeDescriptions.remaining();
        if(count>16)return -8;
        int[] args=Arrays.copyOf(new int[]{0,vs,fs,pass.format,info.pInputAssemblyState.topology,raster.cullMode,raster.frontFace,
            slots,count,blend.colorWriteMask,blend.blendEnable?1:0,blend.colorBlendOp,blend.srcColorBlendFactor,blend.dstColorBlendFactor,
            blend.alphaBlendOp,blend.srcAlphaBlendFactor,blend.dstAlphaBlendFactor,layout.bytes},18+3*slots+4*count);
        int j=18;
        for(int n=0;n<slots;n++){args[j++]=strides[n];args[j++]=rates[n];args[j++]=divisors[n];}
        if(count>0)for(var attr:vertex.pVertexAttributeDescriptions){
            if(attr.binding<0||attr.binding>=slots||strides[attr.binding]==0)return -8;
            args[j++]=attr.binding;
            args[j++]=attr.location;args[j++]=attr.format;args[j++]=attr.offset;
        }
        args[0]=(int)add("pipeline",d.id,layout);
        if(send("graphics",args)!=1){remove(args[0]);return -8;}
        return args[0];
    }
    public static int vkCreateGraphicsPipelines(VkDevice d,long cache,VkGraphicsPipelineCreateInfo.Buffer list,VkAllocationCallbacks a,LongBuffer out){
        checkDevice(d);
        if(cache!=0||a!=null||out.isReadOnly()||out.remaining()<list.remaining())return -3;
        int i=out.position();int status=0;
        for(var info:list){int id=buildPipeline(d,info);if(id<0)status=id;out.put(i++,Math.max(id,0));}
        return status;
    }
    public static int vkCreateQueryPool(VkDevice d,VkQueryPoolCreateInfo info,VkAllocationCallbacks a,LongBuffer out){
        checkDevice(d);if(info.queryType!=2||info.queryCount<1||info.queryCount>2048||send("timestamps")!=1)return -8;
        return make(d,info,a,out,"queries",new Long[info.queryCount]);
    }
    public static void vkDestroyQueryPool(VkDevice d,long id,VkAllocationCallbacks a){destroy(d,id,"queries",a);}
    static Long[] queries(long id){return (Long[])validate(id,"queries",device).data;}
    public static void vkResetQueryPool(VkDevice d,long id,int first,int count){
        checkDevice(d);Long[] q=queries(id);Objects.checkFromIndexSize(first,count,q.length);Arrays.fill(q,first,first+count,null);
    }
    public static int vkGetQueryPoolResults(VkDevice d,long id,int first,int n,LongBuffer out,long stride,int flags){
        checkDevice(d);Long[] q=queries(id);Objects.checkFromIndexSize(first,n,q.length);
        boolean available=(flags&4)!=0;
        if((flags&1)==0||stride%8!=0||n>1&&stride<(available?16:8))return -8;
        int status=0;
        for(int i=0;i<n;i++){
            int pos=Math.addExact(out.position(),Math.toIntExact(Math.multiplyExact((long)i,stride/8)));
            Long v=q[first+i];if(v!=null)out.put(pos,v);else status=1;
            if(available)out.put(pos+1,v==null?0:1);
        }
        return status;
    }

}

