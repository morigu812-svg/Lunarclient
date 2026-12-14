package org.lwjgl.vulkan;
import java.nio.*;
import java.util.*;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.*;
public final class VK {
    public static void create(){
        if(WebGPUDriver.current==null)throw new IllegalStateException("load SDL Vulkan first");
    }
    public static FunctionProvider getFunctionProvider(){create();return WebGPUDriver.current.lib;}
}
