package org.lwjgl.vulkan;
import java.nio.*;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.PointerBuffer;

public final class VkCommandBufferBeginInfo {
    boolean initialized;
    public static VkCommandBufferBeginInfo calloc(MemoryStack stack){return new VkCommandBufferBeginInfo();}
    public VkCommandBufferBeginInfo sType$Default(){initialized=true;return this;}
    int flags;
    public VkCommandBufferBeginInfo flags(int value){flags=value;return this;}
}
