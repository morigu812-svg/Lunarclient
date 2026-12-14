package org.lwjgl.util.vma;
import java.nio.*;
import java.util.*;
import org.lwjgl.system.*;
import org.lwjgl.vulkan.*;
import org.lwjgl.PointerBuffer;

public final class VmaAllocationInfo {
    int type=-1;
    public static VmaAllocationInfo calloc(MemoryStack s){return new VmaAllocationInfo();}
    public int memoryType(){return type;}
}
