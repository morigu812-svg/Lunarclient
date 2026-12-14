package kazu;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.*;
import com.mojang.renderpearl.api.GpuFormat;
import java.util.OptionalDouble;
class TextureProbe {
    static void run(GpuDevice gpu) throws Exception{
        try(var sampler=gpu.createSampler(AddressMode.CLAMP_TO_EDGE,AddressMode.CLAMP_TO_EDGE,FilterMode.LINEAR,FilterMode.LINEAR,1,OptionalDouble.of(0));
            var texture=gpu.createTexture("Kazu GPU check",15,GpuFormat.RGBA8_UNORM,64,32,1,1);
            var view=gpu.createTextureView(texture)){
            var enc=gpu.createCommandEncoder();
            enc.clearColorTexture(texture,new org.joml.Vector4f(.2f,.8f,.4f,1f));
            enc.submit();
            if(org.lwjgl.vulkan.WebGPUDriver.testImage(64,32)!=64)throw new IllegalStateException("texture clear readback");
            enc=gpu.createCommandEncoder();
            enc.clearColorTexture(texture,new org.joml.Vector4f(.2f,0,.4f,1f));
            enc.submit();
            if(org.lwjgl.vulkan.WebGPUDriver.testImage(64,32)!=0)throw new IllegalStateException("texture reset readback");
        }
    }
}
