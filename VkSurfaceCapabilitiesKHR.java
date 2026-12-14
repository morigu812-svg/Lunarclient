package org.lwjgl.vulkan;
import java.nio.*;
import java.util.*;
import org.lwjgl.system.*;
import org.lwjgl.vulkan.*;
import org.lwjgl.PointerBuffer;

public final class VkSurfaceCapabilitiesKHR {
    private final VkExtent2D extent=new VkExtent2D();
    int minimum,maximum,transform;
    public static VkSurfaceCapabilitiesKHR calloc(MemoryStack s){return new VkSurfaceCapabilitiesKHR();}
    void configure(int w,int h){
        minimum=2;maximum=3;transform=1;extent.set(w,h);
    }
    public VkExtent2D minImageExtent(){return extent;}
    public VkExtent2D maxImageExtent(){return extent;}
    public VkExtent2D currentExtent(){return extent;}
    public int minImageCount(){return minimum;}
    public int maxImageCount(){return maximum;}
    public int currentTransform(){return transform;}
}
