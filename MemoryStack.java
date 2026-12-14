package org.lwjgl.system;
import java.nio.*;
import java.util.ArrayList;
public final class MemoryStack implements AutoCloseable {
    private static final ThreadLocal<MemoryStack> top=ThreadLocal.withInitial(()->new MemoryStack(null));
    private final MemoryStack parent;
    private final ArrayList<Long> blocks=new ArrayList<>();
    private int used;
    private MemoryStack(MemoryStack parent){this.parent=parent;}
    public static MemoryStack stackGet(){return top.get();}
    public static MemoryStack stackPush(){return stackGet().push();}
    public MemoryStack push(){
        if(this!=stackGet())throw new IllegalStateException("inactive frame");
        var child=new MemoryStack(this);top.set(child);return child;
    }
    public int getPointer(){return (parent==null?16777216:parent.getPointer())-used;}
    public long ncalloc(int align,int count,int size){
        int bytes=Math.multiplyExact(count,size);
        if(bytes<0||bytes>getPointer()||align<=0||(align&(align-1))!=0)throw new IllegalArgumentException();
        long p=MemoryUtil.nmemAlloc(bytes);blocks.add(p);used+=bytes;return p;
    }
    public ByteBuffer malloc(int count){return MemoryUtil.memByteBuffer(ncalloc(8,count,1),count);}
    public IntBuffer mallocInt(int n){return malloc(Math.multiplyExact(4,n)).asIntBuffer();}
    public IntBuffer callocInt(int n){return mallocInt(n);}
    public LongBuffer callocLong(int n){return malloc(Math.multiplyExact(n,8)).asLongBuffer();}
    public FloatBuffer mallocFloat(int n){return malloc(Math.multiplyExact(n,4)).asFloatBuffer();}
    public FloatBuffer callocFloat(int n){return mallocFloat(n);}
    public IntBuffer ints(int a){return mallocInt(1).put(0,a);}
    public IntBuffer ints(int a,int b){return mallocInt(2).put(0,a).put(1,b);}
    public LongBuffer longs(long a){return callocLong(1).put(0,a);}
    public ByteBuffer UTF8(CharSequence s){return UTF8(s,true);}
    public ByteBuffer UTF8(CharSequence s,boolean zero){ByteBuffer bytes=MemoryUtil.memUTF8(s,zero);return malloc(bytes.remaining()).put(bytes).flip();}
    public ByteBuffer ASCII(CharSequence s){byte[] bytes=s.toString().getBytes(java.nio.charset.StandardCharsets.US_ASCII);return malloc(bytes.length+1).put(bytes).rewind();}
    public void close(){
        if(this!=stackGet()||parent==null)throw new IllegalStateException("stack order");
        for(long p:blocks)MemoryUtil.nmemFree(p);
        blocks.clear();top.set(parent);
    }
    public org.lwjgl.PointerBuffer callocPointer(int n){
        return org.lwjgl.PointerBuffer.stack(ncalloc(8,n,8),n,blocks);
    }
    public org.lwjgl.PointerBuffer mallocPointer(int n){return callocPointer(n);}
}
