package org.lwjgl.vulkan;
import java.nio.*;
import java.util.*;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.*;
import static org.lwjgl.vulkan.WebGPUDriver.*;
public final class KHRExternalMemoryWin32 {
    public static int vkGetMemoryWin32HandlePropertiesKHR(VkDevice d,int type,long osHandle,VkMemoryWin32HandlePropertiesKHR out){
        checkDevice(d);
        // Browser processes cannot import a Win32 handle. Never dereference it or publish memory types.
        out.memoryTypeBits=0;return -1000072003; // VK_ERROR_INVALID_EXTERNAL_HANDLE
    }
}
