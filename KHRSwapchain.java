package org.lwjgl.vulkan;
import java.nio.*;
import java.util.*;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.*;
import static org.lwjgl.vulkan.WebGPUDriver.*;
import static org.lwjgl.vulkan.VK12.*;
public final class KHRSwapchain {
    static final class Chain {
        long[] images;
        boolean[] busy;
        int next;
        Chain(int count){images=new long[count];busy=new boolean[count];}
    }
    static Chain lookup(VkDevice d,long id){return (Chain)validate(id,"chain",d.id).data;}
    public static int vkCreateSwapchainKHR(VkDevice d,VkSwapchainCreateInfoKHR info,VkAllocationCallbacks a,LongBuffer out){
        checkDevice(d);
        if(!info.initialized||a!=null||surface==0||info.surface!=surface||!out.hasRemaining()||out.isReadOnly())return -3;
        if(info.imageFormat!=37||info.imageColorSpace!=0||info.imageArrayLayers!=1||info.imageUsage!=16||
           info.imageSharingMode!=0||info.preTransform!=1||info.compositeAlpha!=1||info.presentMode!=2||
           info.minImageCount<1||info.minImageCount>3)return -8;
        if(info.imageExtent.width()!=width||info.imageExtent.height()!=height)return -1000001004;
        Chain c=new Chain(Math.max(2,info.minImageCount));
        long id=add("chain",d.id,c);
        for(int i=0;i<c.images.length;i++){
            c.images[i]=add("image",d.id,c);
            if(send("image",(int)c.images[i],width,height)!=1){vkDestroySwapchainKHR(d,id,null);return -2;}
        }
        out.put(out.position(),id);return 0;
    }
    public static void vkDestroySwapchainKHR(VkDevice d,long id,VkAllocationCallbacks a){
        if(id==0)return;
        if(a!=null)throw new UnsupportedOperationException("allocator");
        for(long image:lookup(d,id).images)remove(image);
        remove(id);
    }
    public static int vkGetSwapchainImagesKHR(VkDevice d,long id,IntBuffer count,LongBuffer images){
        long[] src=lookup(d,id).images;
        int size=src.length;
        if(images!=null){
            size=Math.min(size,Math.min(images.remaining(),count.get(count.position())));
            if(size<0)return -3;
            for(int i=0;i<size;i++)images.put(images.position()+i,src[i]);
        }
        count.put(count.position(),size);return size==src.length?0:5;
    }
    public static int vkAcquireNextImageKHR(VkDevice d,long id,long timeout,long semaphore,long fence,IntBuffer out){
        Chain c=lookup(d,id);
        if(fence!=0||semaphore==0||sem(semaphore).timeline||sem(semaphore).value!=0)return -8;
        for(int i=0;i<c.images.length;i++){
            int index=(c.next+i)%c.images.length;
            if(c.busy[index])continue;
            out.put(out.position(),index);c.busy[index]=true;c.next=(index+1)%c.images.length;
            sem(semaphore).value=1;return 0;
        }
        return timeout==0?1:2;
    }
    public static int vkQueuePresentKHR(VkQueue q,VkPresentInfoKHR info){
        validate(q.id,"VkQueue",device);
        if(!info.initialized||info.swapchainCount!=1)return -8;
        Chain c=lookup(q.owner,info.pSwapchains.get(info.pSwapchains.position()));
        int i=info.pImageIndices.get(info.pImageIndices.position());
        if(i<0||i>=c.images.length||!c.busy[i])return -1000001004;
        LongBuffer waits=info.pWaitSemaphores;
        if(waits!=null)for(int j=waits.position();j<waits.limit();j++){
            var s=sem(waits.get(j));if(s.timeline||s.value!=1)return -8;
        }
        if(send("present",(int)c.images[i])!=1)return -4;
        if(waits!=null)for(int j=waits.position();j<waits.limit();j++)sem(waits.get(j)).value=0;
        c.busy[i]=false;return 0;
    }
}
