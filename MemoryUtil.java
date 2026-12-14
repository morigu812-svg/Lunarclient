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

    public static long nmemAlloc(long n){return arena.malloc(n);}
    public static long nmemCalloc(long n,long size){return arena.malloc(Math.multiplyExact(n,size));}
    public static void nmemFree(long ptr){arena.free(ptr);}
    public static void memPutLong(long addr,long v){arena.at(addr).putLong((int)addr,v);}
    public static long memGetAddress(long addr){return arena.at(addr).getLong((int)addr);}
    public static byte memGetByte(long addr){return arena.at(addr).get((int)addr);}
    public static IntBuffer memIntBuffer(long ptr,int n){return memByteBuffer(ptr,Math.multiplyExact(n,4)).asIntBuffer();}
    public static void memSet(long ptr,int value,long count){var b=memByteBuffer(ptr,Math.toIntExact(count));while(b.hasRemaining())b.put((byte)value);}
    public static void memCopy(ByteBuffer src,ByteBuffer dst){dst.duplicate().put(src.duplicate());}
    public static ByteBuffer memSlice(ByteBuffer src,int start,int n){return src.slice(start,n).order(src.order());}
    public static ByteBuffer memAlloc(int n){return ByteBuffer.allocate(n).order(ByteOrder.LITTLE_ENDIAN);}
    public static ByteBuffer memCalloc(int n){return memAlloc(n);}
    public static IntBuffer memAllocInt(int n){return memAlloc(Math.multiplyExact(n,4)).asIntBuffer();}
    public static ByteBuffer memRealloc(ByteBuffer old,int n){
        var b=memAlloc(n);if(old==null)return b;
        b.put(old.duplicate().clear().limit(Math.min(old.capacity(),n)));
        return b.clear().position(Math.min(old.position(),n));
    }
    public static String memASCII(long p,int n){byte[] v=new byte[n];memByteBuffer(p,n).get(v);return new String(v,java.nio.charset.StandardCharsets.US_ASCII);}
    static int length(long p){int i=0;while(memGetByte(p+i)!=0)i++;return i;}
    public static String memASCII(long p){return memASCII(p,length(p));}
    public static String memUTF8(long p){return java.nio.charset.StandardCharsets.UTF_8.decode(memByteBuffer(p,length(p))).toString();}
    public static ByteBuffer memUTF8(CharSequence s,boolean zero){
        var bytes=s.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
        return ByteBuffer.wrap(zero?java.util.Arrays.copyOf(bytes,bytes.length+1):bytes);
    }
    public static ByteBuffer memUTF8(CharSequence s){return memUTF8(s,true);}


    public static long memAddress(CustomBuffer<?> b){return b.address0()+8L*b.position();}
    public static org.lwjgl.PointerBuffer memAllocPointer(int n){return org.lwjgl.PointerBuffer.allocateDirect(n);}
    public static void memFree(CustomBuffer<?> b){if(b!=null)b.free();}

    public static void memSet(CustomBuffer<?> b,int value){
        if(!(b instanceof org.lwjgl.PointerBuffer))throw new UnsupportedOperationException("typed buffer");
        memSet(memAddress(b),value,Math.multiplyExact(b.remaining(),8));
    }
}
