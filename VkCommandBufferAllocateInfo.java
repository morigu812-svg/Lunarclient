package org.lwjgl.vulkan;
import java.nio.*;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.PointerBuffer;

public final class VkCommandBufferAllocateInfo {
    boolean initialized;
    public static VkCommandBufferAllocateInfo calloc(MemoryStack stack){return new VkCommandBufferAllocateInfo();}
    public VkCommandBufferAllocateInfo sType$Default(){initialized=true;return this;}
    long commandPool;
    public VkCommandBufferAllocateInfo commandPool(long value){commandPool=value;return this;}
    int level;
    public VkCommandBufferAllocateInfo level(int value){level=value;return this;}
    int commandBufferCount;
    public VkCommandBufferAllocateInfo commandBufferCount(int value){commandBufferCount=value;return this;}
}
