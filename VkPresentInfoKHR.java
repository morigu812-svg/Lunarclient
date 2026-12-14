package org.lwjgl.vulkan;
import java.nio.*;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.PointerBuffer;

public final class VkPresentInfoKHR {
    boolean initialized;
    public static VkPresentInfoKHR calloc(MemoryStack stack){return new VkPresentInfoKHR();}
    public VkPresentInfoKHR sType$Default(){initialized=true;return this;}
    int swapchainCount;
    public VkPresentInfoKHR swapchainCount(int value){swapchainCount=value;return this;}
    LongBuffer pSwapchains;
    public VkPresentInfoKHR pSwapchains(LongBuffer value){pSwapchains=value;return this;}
    LongBuffer pWaitSemaphores;
    public VkPresentInfoKHR pWaitSemaphores(LongBuffer value){pWaitSemaphores=value;return this;}
    IntBuffer pImageIndices;
    public VkPresentInfoKHR pImageIndices(IntBuffer value){pImageIndices=value;return this;}
}
