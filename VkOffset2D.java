package org.lwjgl.vulkan;
import java.nio.*;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.PointerBuffer;

public final class VkOffset2D {
    int a,b;
    public static VkOffset2D calloc(MemoryStack stack){return new VkOffset2D();}
    public int x(){return a;}
    public int y(){return b;}
    public VkOffset2D set(int x,int y){a=x;b=y;return this;}
}
