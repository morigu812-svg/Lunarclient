package org.lwjgl.vulkan;
import java.nio.*;
import java.util.*;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.*;
import static org.lwjgl.vulkan.WebGPUDriver.*;
// A serial queue can report its last completed marker, but not hardware crash state.
public final class NVDeviceDiagnosticCheckpoints {
    static final class State {long marker;}
    public static void vkCmdSetCheckpointNV(VkCommandBuffer c,long marker){
        if(marker==0)throw new IllegalArgumentException("checkpoint");
        VK12.recording(c).marker=marker;
    }
    public static void vkGetQueueCheckpointData2NV(VkQueue q,IntBuffer count,VkCheckpointData2NV.Buffer out){
        var state=(State)validate(q.id,"VkQueue",device).data;
        int n=state.marker==0?0:1;
        if(out!=null){
            n=Math.min(n,Math.min(count.get(count.position()),out.remaining()));
            if(n>0){var point=out.get(out.position());point.stage=8192;point.pCheckpointMarker=state.marker;}
        }
        count.put(count.position(),n);
    }
}
