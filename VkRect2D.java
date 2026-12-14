package org.lwjgl.vulkan;
import java.nio.*;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.PointerBuffer;

public final class VkRect2D {
    final VkExtent2D size=new VkExtent2D();
    final VkOffset2D at=new VkOffset2D();
    public VkOffset2D offset(){return at;}
    public VkExtent2D extent(){return size;}
    public static VkRect2D calloc(MemoryStack stack){return new VkRect2D();}
    public static Buffer calloc(int n,MemoryStack stack){
        if(n!=1)throw new UnsupportedOperationException("single scissor");
        return new Buffer();
    }
    public static final class Buffer {
        final VkRect2D rect=new VkRect2D();
        public VkExtent2D extent(){return rect.size;}
        public VkOffset2D offset(){return rect.at;}
    }
}
