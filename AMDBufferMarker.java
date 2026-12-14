package org.lwjgl.vulkan;
import java.nio.*;
import java.util.*;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.*;
import static org.lwjgl.vulkan.WebGPUDriver.*;
public final class AMDBufferMarker {
    public static void vkCmdWriteBufferMarker2AMD(VkCommandBuffer cmd,long stage,long buffer,long at,int word){
        VK12.recording(cmd).append(18,(int)buffer,VK12.offset(buffer,at,4,4),word);
    }
}
