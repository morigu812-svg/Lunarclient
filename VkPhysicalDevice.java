package org.lwjgl.vulkan;
import java.nio.*;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.PointerBuffer;

public final class VkPhysicalDevice {
    final long id;
    final VkInstance owner;
    public VkPhysicalDevice(long id, VkInstance owner){
        WebGPUDriver.validate(id,"VkPhysicalDevice",owner.id);
        this.id=id;this.owner=owner;
    }
    public long address(){return id;}
    public VkInstance getInstance(){return owner;}
}
