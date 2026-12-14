package org.lwjgl.vulkan;
import java.nio.*;
import java.util.*;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.*;
import static org.lwjgl.vulkan.WebGPUDriver.*;
public final class KHRSurface {
    public static void vkDestroySurfaceKHR(VkInstance i,long id,VkAllocationCallbacks a){
        if(id==0)return;
        validate(id,"surface",i.id);
        if(a!=null)throw new UnsupportedOperationException("allocator");
        for(Resource r:resources.values())if(r.kind.equals("chain"))throw new IllegalStateException("active swapchain");
        remove(id);surface=0;
    }
    private static void check(VkPhysicalDevice p,long id){
        validate(p.id,"VkPhysicalDevice",instance);validate(id,"surface",instance);
    }
    public static int vkGetPhysicalDeviceSurfaceCapabilitiesKHR(VkPhysicalDevice p,long id,VkSurfaceCapabilitiesKHR out){
        check(p,id);out.configure(width,height);return 0;
    }
    public static int vkGetPhysicalDeviceSurfaceFormatsKHR(VkPhysicalDevice p,long id,IntBuffer count,VkSurfaceFormatKHR.Buffer out){
        check(p,id);int i=count.position();
        if(out!=null){
            if(count.get(i)<1||out.values.isEmpty()){count.put(i,0);return 5;}
            out.get(0).format=37;out.get(0).space=0;
        }
        count.put(i,1);return 0;
    }
    public static int vkGetPhysicalDeviceSurfacePresentModesKHR(VkPhysicalDevice p,long id,IntBuffer count,IntBuffer out){
        check(p,id);int i=count.position();
        if(out!=null){
            if(count.get(i)<1||!out.hasRemaining()){count.put(i,0);return 5;}
            out.put(out.position(),2);
        }
        count.put(i,1);return 0;
    }
}
