package org.lwjgl.util.vma;
import java.nio.*;
import java.util.*;
import org.lwjgl.system.*;
import org.lwjgl.vulkan.*;
import org.lwjgl.PointerBuffer;

public final class VmaVulkanFunctions {
    VkInstance instance;
    VkDevice device;
    public static VmaVulkanFunctions calloc(MemoryStack s){return new VmaVulkanFunctions();}
    public VmaVulkanFunctions set(VkInstance i,VkDevice d){
        if(i.address()!=d.getPhysicalDevice().getInstance().address())throw new IllegalArgumentException("device owner");
        instance=i;device=d;return this;
    }
}
