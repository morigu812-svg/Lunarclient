package org.lwjgl.vulkan;
import java.nio.*;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.PointerBuffer;

public final class VkViewport {
    public static Buffer calloc(int n,MemoryStack stack){
        if(n!=1)throw new UnsupportedOperationException("single viewport");
        return new Buffer();
    }
    public static final class Buffer {
        float x,y,width,height,minDepth,maxDepth;
        public Buffer x(float value){x=value;return this;}
        public Buffer y(float value){y=value;return this;}
        public Buffer width(float value){width=value;return this;}
        public Buffer height(float value){height=value;return this;}
        public Buffer minDepth(float value){minDepth=value;return this;}
        public Buffer maxDepth(float value){maxDepth=value;return this;}
    }
}
