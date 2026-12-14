package org.lwjgl.util.vma;
import java.nio.*;
import java.util.*;
import org.lwjgl.system.*;
import org.lwjgl.vulkan.*;
import org.lwjgl.PointerBuffer;

public final class VmaAllocatorCreateInfo {
    public static VmaAllocatorCreateInfo calloc(MemoryStack s){return new VmaAllocatorCreateInfo();}

    private VkInstance instance;
    public VmaAllocatorCreateInfo instance(VkInstance v){instance=v;return this;}
    public VkInstance instance(){return instance;}
    private VkDevice device;
    public VmaAllocatorCreateInfo device(VkDevice v){device=v;return this;}
    public VkDevice device(){return device;}
    private VkPhysicalDevice physicalDevice;
    public VmaAllocatorCreateInfo physicalDevice(VkPhysicalDevice v){physicalDevice=v;return this;}
    public VkPhysicalDevice physicalDevice(){return physicalDevice;}
    private VmaVulkanFunctions pVulkanFunctions;
    public VmaAllocatorCreateInfo pVulkanFunctions(VmaVulkanFunctions v){pVulkanFunctions=v;return this;}
    public VmaVulkanFunctions pVulkanFunctions(){return pVulkanFunctions;}
    private int vulkanApiVersion;
    public VmaAllocatorCreateInfo vulkanApiVersion(int v){vulkanApiVersion=v;return this;}
    public int vulkanApiVersion(){return vulkanApiVersion;}
}
