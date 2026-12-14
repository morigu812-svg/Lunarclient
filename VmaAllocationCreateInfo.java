package org.lwjgl.util.vma;
import java.nio.*;
import java.util.*;
import org.lwjgl.system.*;
import org.lwjgl.vulkan.*;
import org.lwjgl.PointerBuffer;

public final class VmaAllocationCreateInfo {
    public static VmaAllocationCreateInfo calloc(MemoryStack s){return new VmaAllocationCreateInfo();}

    private int flags;
    public VmaAllocationCreateInfo flags(int v){flags=v;return this;}
    public int flags(){return flags;}
    private int usage;
    public VmaAllocationCreateInfo usage(int v){usage=v;return this;}
    public int usage(){return usage;}
    private int preferredFlags;
    public VmaAllocationCreateInfo preferredFlags(int v){preferredFlags=v;return this;}
    public int preferredFlags(){return preferredFlags;}
    private int requiredFlags;
    public VmaAllocationCreateInfo requiredFlags(int v){requiredFlags=v;return this;}
    public int requiredFlags(){return requiredFlags;}
}
