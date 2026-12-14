package org.lwjgl.vulkan;
import java.nio.*;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.PointerBuffer;

public final class VkSubmitInfo2 {
    public static Buffer calloc(int n,MemoryStack stack){return new Buffer(n);}
    boolean initialized;
    VkCommandBufferSubmitInfo.Buffer pCommandBufferInfos;
    VkSemaphoreSubmitInfo.Buffer pSignalSemaphoreInfos;
    VkSemaphoreSubmitInfo.Buffer pWaitSemaphoreInfos;
    public static final class Buffer extends org.lwjgl.system.CustomBuffer<Buffer> {
        final VkSubmitInfo2[] values;
        private Buffer(int n){
            super(LongBuffer.allocate(n));
            values=new VkSubmitInfo2[n];
            for(int i=0;i<n;i++)values[i]=new VkSubmitInfo2();
        }
        public Buffer sType$Default(){values[position()].initialized=true;return this;}
        public Buffer pCommandBufferInfos(VkCommandBufferSubmitInfo.Buffer v){values[position()].pCommandBufferInfos=v;return this;}
        public Buffer pSignalSemaphoreInfos(VkSemaphoreSubmitInfo.Buffer v){values[position()].pSignalSemaphoreInfos=v;return this;}
        public Buffer pWaitSemaphoreInfos(VkSemaphoreSubmitInfo.Buffer v){values[position()].pWaitSemaphoreInfos=v;return this;}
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
