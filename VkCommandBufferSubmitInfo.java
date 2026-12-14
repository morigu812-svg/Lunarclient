package org.lwjgl.vulkan;
import java.nio.*;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.PointerBuffer;

public final class VkCommandBufferSubmitInfo {
    public static Buffer calloc(int n,MemoryStack stack){return new Buffer(n);}
    boolean initialized;
    VkCommandBuffer commandBuffer;
    public static final class Buffer extends org.lwjgl.system.CustomBuffer<Buffer> {
        final VkCommandBufferSubmitInfo[] values;
        private Buffer(int n){
            super(LongBuffer.allocate(n));
            values=new VkCommandBufferSubmitInfo[n];
            for(int i=0;i<n;i++)values[i]=new VkCommandBufferSubmitInfo();
        }
        public Buffer sType$Default(){values[position()].initialized=true;return this;}
        public Buffer commandBuffer(VkCommandBuffer v){values[position()].commandBuffer=v;return this;}
        public Buffer position(int i){view.position(i);return this;}
        protected Buffer self(){return this;}
        public Buffer slice(int start,int n){
            java.util.Objects.checkFromIndexSize(start,n,limit());
            Buffer b=new Buffer(n);
            System.arraycopy(values,start,b.values,0,n);return b;
        }
        public long address0(){throw new UnsupportedOperationException("managed submission");}
        public void free(){view.clear();}
    }
}
