package org.lwjgl.vulkan;
import java.nio.*;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.PointerBuffer;

public final class VkCommandBuffer {
    final long id;
    final VkDevice owner;
    public VkCommandBuffer(long id, VkDevice owner){
        WebGPUDriver.validate(id,"VkCommandBuffer",owner.id);
        this.id=id;this.owner=owner;
    }
    public long address(){return id;}
    public VkDevice getDevice(){return owner;}
}
