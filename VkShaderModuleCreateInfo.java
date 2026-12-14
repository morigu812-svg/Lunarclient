package org.lwjgl.vulkan;
import java.nio.*;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.PointerBuffer;

public final class VkShaderModuleCreateInfo {
    boolean initialized;
    public static VkShaderModuleCreateInfo calloc(MemoryStack stack){return new VkShaderModuleCreateInfo();}
    public VkShaderModuleCreateInfo sType$Default(){initialized=true;return this;}
    ByteBuffer pCode;
    public VkShaderModuleCreateInfo pCode(ByteBuffer value){pCode=value;return this;}
}
