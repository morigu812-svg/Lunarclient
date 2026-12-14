package org.lwjgl.vulkan;
import java.nio.*;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.PointerBuffer;

public final class VkCommandPoolCreateInfo {
    boolean initialized;
    public static VkCommandPoolCreateInfo calloc(MemoryStack stack){return new VkCommandPoolCreateInfo();}
    public VkCommandPoolCreateInfo sType$Default(){initialized=true;return this;}
    int flags;
    public VkCommandPoolCreateInfo flags(int value){flags=value;return this;}
    int queueFamilyIndex;
    public VkCommandPoolCreateInfo queueFamilyIndex(int value){queueFamilyIndex=value;return this;}
}
