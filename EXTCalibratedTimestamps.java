package org.lwjgl.vulkan;
import java.nio.*;
import java.util.*;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.*;
import static org.lwjgl.vulkan.WebGPUDriver.*;
public final class EXTCalibratedTimestamps {
    public static int vkGetCalibratedTimestampsEXT(VkDevice d,VkCalibratedTimestampInfoKHR.Buffer requests,LongBuffer values,LongBuffer deviation){
        checkDevice(d);
        if(requests.remaining()>values.remaining()||!deviation.hasRemaining())return -3;
        for(var r:requests)if(r.timeDomain!=1)return -8; // no correlation with GPU or Win32 clocks
        long start=System.nanoTime();
        for(int i=0;i<requests.remaining();i++)values.put(values.position()+i,start);
        deviation.put(deviation.position(),Math.max(1,System.nanoTime()-start));return 0;
    }
}
