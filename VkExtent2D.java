package org.lwjgl.vulkan;
import java.nio.*;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.PointerBuffer;

public final class VkExtent2D {
    int a,b;
    public static VkExtent2D calloc(MemoryStack stack){return new VkExtent2D();}
    public int width(){return a;}
    public int height(){return b;}
    public VkExtent2D set(int x,int y){a=x;b=y;return this;}
}
