package org.lwjgl.vulkan;
import java.nio.*;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.PointerBuffer;

public final class VkDevice {
    final long id;
    final VkPhysicalDevice owner;
    public VkDevice(long id, VkPhysicalDevice owner, VkDeviceCreateInfo info){
        WebGPUDriver.validate(id,"VkDevice",owner.id);
        this.id=id;this.owner=owner;
    }
    private final VKCapabilitiesDevice capabilities=new VKCapabilitiesDevice();
    public VKCapabilitiesDevice getCapabilities(){return capabilities;}
    public long address(){return id;}
    public VkPhysicalDevice getPhysicalDevice(){return owner;}
}
