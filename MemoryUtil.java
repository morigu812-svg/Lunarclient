package org.lwjgl.system;
import java.nio.*;
import java.util.HashMap;
import java.util.Map;

// Virtual addresses only. High 32 bits identify a managed byte buffer.
public final class MemoryUtil {
    public interface MemoryAllocator {
        long malloc(long size);
        long realloc(long ptr,long size);
        void free(long ptr);
    }
    private static final Arena arena=new Arena();
    public static MemoryAllocator getAllocator(boolean debug){return arena;}
    private static final class Arena implements MemoryAllocator {
        private final Map<Integer, ByteBuffer> views=new HashMap<>();
        private int next=1;
        private long used;
        public synchronized long malloc(long size) {
            if(size<0||used+size>64L*1024*1024)throw new OutOfMemoryError("vertex memory");
            int id=next++;
            views.put(id,ByteBuffer.allocate((int)size).order(ByteOrder.LITTLE_ENDIAN));
            used+=size;
            return ((long)id)<<32;
        }
        public synchronized void free(long ptr){
            if(ptr==0)return;
            if((int)ptr!=0)throw new IllegalArgumentException();
            ByteBuffer b=views.remove((int)(ptr>>>32));
            if(b==null)throw new IllegalStateException("unknown vertex buffer");
            used-=b.capacity();
        }
        public synchronized long realloc(long ptr,long size){
            if(ptr==0)return malloc(size);
            ByteBuffer b=at(ptr);
            long dest=malloc(size);
            memCopy(ptr,dest,Math.min(b.capacity(),size));
            free(ptr);
            return dest;
        }
        synchronized ByteBuffer at(long addr){
            ByteBuffer view=views.get((int)(addr>>>32));
            if(view==null)throw new IllegalStateException("unmapped vertex buffer");
            return view;
        }
    }
    public static void memPutFloat(long a,float f){arena.at(a).putFloat((int)a,f);}
    public static void memPutInt(long a,int i){arena.at(a).putInt((int)a,i);}
    public static void memPutShort(long a,short v){arena.at(a).putShort((int)a,v);}
    public static void memPutByte(long a,byte v){arena.at(a).put((int)a,v);}
    public static int memGetInt(long a){return arena.at(a).getInt((int)a);}
    public static ByteBuffer memByteBuffer(long a,int n){
        return arena.at(a).slice((int)a,n).order(ByteOrder.LITTLE_ENDIAN);
    }
    public static void memCopy(long src,long dst,long n){
        int len=Math.toIntExact(n);
        memByteBuffer(dst,len).put(memByteBuffer(src,len));
    }
}
