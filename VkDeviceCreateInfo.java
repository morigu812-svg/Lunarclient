package org.lwjgl.vulkan;
import java.nio.*;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.PointerBuffer;

public final class VkDeviceCreateInfo {
    boolean initialized;
    public static VkDeviceCreateInfo calloc(MemoryStack stack){return new VkDeviceCreateInfo();}
    public VkDeviceCreateInfo sType$Default(){initialized=true;return this;}
    VkDeviceQueueCreateInfo.Buffer pQueueCreateInfos;
    public VkDeviceCreateInfo pQueueCreateInfos(VkDeviceQueueCreateInfo.Buffer value){pQueueCreateInfos=value;return this;}
    long pNext;
    public VkDeviceCreateInfo pNext(long value){pNext=value;return this;}
    VkPhysicalDeviceFeatures pEnabledFeatures;
    public VkDeviceCreateInfo pEnabledFeatures(VkPhysicalDeviceFeatures value){pEnabledFeatures=value;return this;}
    PointerBuffer ppEnabledExtensionNames;
    public VkDeviceCreateInfo ppEnabledExtensionNames(PointerBuffer value){ppEnabledExtensionNames=value;return this;}
}
