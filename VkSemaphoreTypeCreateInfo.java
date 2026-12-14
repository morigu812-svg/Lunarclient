package org.lwjgl.vulkan;
import java.nio.*;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.PointerBuffer;

public final class VkSemaphoreTypeCreateInfo {
    boolean initialized;
    public static VkSemaphoreTypeCreateInfo calloc(MemoryStack stack){return new VkSemaphoreTypeCreateInfo();}
    public VkSemaphoreTypeCreateInfo sType$Default(){initialized=true;return this;}
    int semaphoreType;
    public VkSemaphoreTypeCreateInfo semaphoreType(int value){semaphoreType=value;return this;}
    long initialValue;
    public VkSemaphoreTypeCreateInfo initialValue(long value){initialValue=value;return this;}
}
