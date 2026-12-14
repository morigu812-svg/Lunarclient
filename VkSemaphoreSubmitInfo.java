package org.lwjgl.vulkan;
import java.nio.*;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.PointerBuffer;

public final class VkSemaphoreSubmitInfo {
    public static Buffer calloc(int n,MemoryStack stack){return new Buffer(n);}
    boolean initialized;
    long semaphore;
    long stageMask;
    long value;
    public static final class Buffer extends org.lwjgl.system.CustomBuffer<Buffer> {
        final VkSemaphoreSubmitInfo[] values;
        private Buffer(int n){
            super(LongBuffer.allocate(n));
            values=new VkSemaphoreSubmitInfo[n];
            for(int i=0;i<n;i++)values[i]=new VkSemaphoreSubmitInfo();
        }
        public Buffer sType$Default(){values[position()].initialized=true;return this;}
        public Buffer semaphore(long v){values[position()].semaphore=v;return this;}
        public Buffer stageMask(long v){values[position()].stageMask=v;return this;}
        public Buffer value(long v){values[position()].value=v;return this;}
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
