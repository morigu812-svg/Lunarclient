package org.lwjgl.vulkan;
import java.nio.*;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.PointerBuffer;

public final class VkSemaphoreWaitInfo {
    boolean initialized;
    public static VkSemaphoreWaitInfo calloc(MemoryStack stack){return new VkSemaphoreWaitInfo();}
    public VkSemaphoreWaitInfo sType$Default(){initialized=true;return this;}
    int semaphoreCount;
    public VkSemaphoreWaitInfo semaphoreCount(int value){semaphoreCount=value;return this;}
    LongBuffer pSemaphores;
    public VkSemaphoreWaitInfo pSemaphores(LongBuffer value){pSemaphores=value;return this;}
    LongBuffer pValues;
    public VkSemaphoreWaitInfo pValues(LongBuffer value){pValues=value;return this;}
}
