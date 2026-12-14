package org.lwjgl.vulkan;
import java.nio.*;
import java.util.*;
import org.lwjgl.system.*;
import org.lwjgl.vulkan.*;
import org.lwjgl.PointerBuffer;

public final class VkBufferCreateInfo {
    public static VkBufferCreateInfo calloc(MemoryStack s){return new VkBufferCreateInfo();}
    private boolean initialized;
    public VkBufferCreateInfo sType$Default(){initialized=true;return this;}
    public boolean initialized(){return initialized;}
    private long size;
    public VkBufferCreateInfo size(long v){size=v;return this;}
    public long size(){return size;}
    private int usage;
    public VkBufferCreateInfo usage(int v){usage=v;return this;}
    public int usage(){return usage;}
    private int sharingMode;
    public VkBufferCreateInfo sharingMode(int v){sharingMode=v;return this;}
    public int sharingMode(){return sharingMode;}
    private IntBuffer pQueueFamilyIndices;
    public VkBufferCreateInfo pQueueFamilyIndices(IntBuffer v){pQueueFamilyIndices=v;return this;}
    public IntBuffer pQueueFamilyIndices(){return pQueueFamilyIndices;}
}
