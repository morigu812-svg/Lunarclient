package org.lwjgl.vulkan;
import java.nio.*;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.PointerBuffer;

public final class VkApplicationInfo {
    boolean initialized;
    public static VkApplicationInfo calloc(MemoryStack stack){return new VkApplicationInfo();}
    public VkApplicationInfo sType$Default(){initialized=true;return this;}
    int applicationVersion;
    public VkApplicationInfo applicationVersion(int value){applicationVersion=value;return this;}
    int engineVersion;
    public VkApplicationInfo engineVersion(int value){engineVersion=value;return this;}
    int apiVersion;
    public VkApplicationInfo apiVersion(int value){apiVersion=value;return this;}
    ByteBuffer pApplicationName;
    public VkApplicationInfo pApplicationName(ByteBuffer value){pApplicationName=value;return this;}
    ByteBuffer pEngineName;
    public VkApplicationInfo pEngineName(ByteBuffer value){pEngineName=value;return this;}
}
