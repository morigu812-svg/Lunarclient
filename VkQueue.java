package org.lwjgl.vulkan;
import java.nio.*;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.PointerBuffer;

public final class VkQueue {
    final long id;
    final VkDevice owner;
    public VkQueue(long id, VkDevice owner){
        WebGPUDriver.validate(id,"VkQueue",owner.id);
        this.id=id;this.owner=owner;
    }
    public long address(){return id;}
    public VkDevice getDevice(){return owner;}
}
