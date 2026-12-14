package org.lwjgl.vulkan;
import java.nio.*;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.PointerBuffer;

public final class VkInstance {
    final long id;
    public VkInstance(long id, VkInstanceCreateInfo info){
        WebGPUDriver.validate(id,"VkInstance",0);
        this.id=id;
    }
    public long address(){return id;}
}
