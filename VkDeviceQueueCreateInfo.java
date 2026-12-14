package org.lwjgl.vulkan;
import java.nio.*;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.PointerBuffer;

public final class VkDeviceQueueCreateInfo {
    public static Buffer calloc(int n,MemoryStack stack){
        if(n!=1)throw new UnsupportedOperationException("one graphics queue");
        return new Buffer();
    }
    public static final class Buffer extends org.lwjgl.system.CustomBuffer<Buffer> {
        private Buffer(){super(LongBuffer.allocate(1));}
        boolean initialized;
        int family;
        FloatBuffer priorities;
        public Buffer sType$Default(){initialized=true;return this;}
        public Buffer pQueuePriorities(FloatBuffer v){priorities=v;return this;}
        public Buffer queueFamilyIndex(int index){family=index;return this;}
        public int position(){return view.position();}
        public Buffer position(int i){view.position(i);return this;}
        protected Buffer self(){return this;}
        public Buffer slice(int start,int n){if(start!=0||n!=1)throw new IndexOutOfBoundsException();return this;}
        public long address0(){throw new UnsupportedOperationException("managed queue");}
        public void free(){view.clear();}
    }
}
