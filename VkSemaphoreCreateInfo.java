package org.lwjgl.vulkan;
import java.nio.*;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.PointerBuffer;

public final class VkSemaphoreCreateInfo {
    boolean initialized;
    public static VkSemaphoreCreateInfo calloc(MemoryStack stack){return new VkSemaphoreCreateInfo();}
    public VkSemaphoreCreateInfo sType$Default(){initialized=true;return this;}
    VkSemaphoreTypeCreateInfo pNext;
    public VkSemaphoreCreateInfo pNext(VkSemaphoreTypeCreateInfo value){pNext=value;return this;}
}
