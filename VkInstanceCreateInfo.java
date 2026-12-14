package org.lwjgl.vulkan;
import java.nio.*;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.PointerBuffer;

public final class VkInstanceCreateInfo {
    boolean initialized;
    public static VkInstanceCreateInfo calloc(MemoryStack stack){return new VkInstanceCreateInfo();}
    public VkInstanceCreateInfo sType$Default(){initialized=true;return this;}
    int flags;
    public VkInstanceCreateInfo flags(int value){flags=value;return this;}
    VkApplicationInfo pApplicationInfo;
    public VkInstanceCreateInfo pApplicationInfo(VkApplicationInfo value){pApplicationInfo=value;return this;}
    PointerBuffer ppEnabledExtensionNames;
    public VkInstanceCreateInfo ppEnabledExtensionNames(PointerBuffer value){ppEnabledExtensionNames=value;return this;}
    PointerBuffer ppEnabledLayerNames;
    public VkInstanceCreateInfo ppEnabledLayerNames(PointerBuffer value){ppEnabledLayerNames=value;return this;}
    VkDebugUtilsMessengerCreateInfoEXT pNext;
    public VkInstanceCreateInfo pNext(VkDebugUtilsMessengerCreateInfoEXT value){pNext=value;return this;}
}
