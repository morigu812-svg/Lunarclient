package org.lwjgl.vulkan;
import java.nio.*;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.PointerBuffer;

public final class VkSwapchainCreateInfoKHR {
    boolean initialized;
    public static VkSwapchainCreateInfoKHR calloc(MemoryStack stack){return new VkSwapchainCreateInfoKHR();}
    public VkSwapchainCreateInfoKHR sType$Default(){initialized=true;return this;}
    long surface;
    public VkSwapchainCreateInfoKHR surface(long value){surface=value;return this;}
    int minImageCount;
    public VkSwapchainCreateInfoKHR minImageCount(int value){minImageCount=value;return this;}
    int imageFormat;
    public VkSwapchainCreateInfoKHR imageFormat(int value){imageFormat=value;return this;}
    int imageColorSpace;
    public VkSwapchainCreateInfoKHR imageColorSpace(int value){imageColorSpace=value;return this;}
    VkExtent2D imageExtent;
    public VkSwapchainCreateInfoKHR imageExtent(VkExtent2D value){imageExtent=value;return this;}
    int imageArrayLayers;
    public VkSwapchainCreateInfoKHR imageArrayLayers(int value){imageArrayLayers=value;return this;}
    int imageUsage;
    public VkSwapchainCreateInfoKHR imageUsage(int value){imageUsage=value;return this;}
    int imageSharingMode;
    public VkSwapchainCreateInfoKHR imageSharingMode(int value){imageSharingMode=value;return this;}
    int preTransform;
    public VkSwapchainCreateInfoKHR preTransform(int value){preTransform=value;return this;}
    int compositeAlpha;
    public VkSwapchainCreateInfoKHR compositeAlpha(int value){compositeAlpha=value;return this;}
    int presentMode;
    public VkSwapchainCreateInfoKHR presentMode(int value){presentMode=value;return this;}
    boolean clipped;
    public VkSwapchainCreateInfoKHR clipped(boolean value){clipped=value;return this;}
}
