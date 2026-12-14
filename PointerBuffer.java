package org.lwjgl;
import org.lwjgl.system.*;
import java.nio.*;
import java.util.*;
public final class PointerBuffer extends CustomBuffer<PointerBuffer> {
    private final long address;
    private final boolean owner;
    private final List<Long> allocations;
    private boolean closed;
    private PointerBuffer(long ptr,int size,boolean owner,List<Long> blocks){
        super(MemoryUtil.memByteBuffer(ptr,Math.multiplyExact(size,8)).asLongBuffer());
        address=ptr;this.owner=owner;allocations=blocks;
    }
    public static PointerBuffer allocateDirect(int n){return new PointerBuffer(MemoryUtil.nmemCalloc(n,8),n,true,new ArrayList<>());}
    public static PointerBuffer stack(long ptr,int n,List<Long> allocations){return new PointerBuffer(ptr,n,false,allocations);}
    public static PointerBuffer wrap(long ptr,int n){return new PointerBuffer(ptr,n,false,new ArrayList<>());}
    protected PointerBuffer self(){return this;}
    public long address0(){return address;}
    public long get(){check();return view.get();}
    public long get(int i){check();return view.get(i);}
    public PointerBuffer put(int index,long p){check();view.put(index,p);return this;}
    public PointerBuffer put(long p){check();view.put(p);return this;}
    public PointerBuffer put(ByteBuffer src){return put(copy(src));}
    public PointerBuffer put(int i,ByteBuffer src){view.put(i,copy(src));return this;}
    private long copy(ByteBuffer src){
        check();long p=MemoryUtil.nmemAlloc(src.remaining());
        allocations.add(p);MemoryUtil.memByteBuffer(p,src.remaining()).put(src.duplicate());return p;
    }
    public PointerBuffer slice(int start,int n){
        check();Objects.checkFromIndexSize(start,n,limit());return new PointerBuffer(address+start*8L,n,false,allocations);
    }
    private void check(){if(closed)throw new IllegalStateException("released pointer buffer");}
    public void free(){if(closed)return;closed=true;if(owner){for(long p:allocations)MemoryUtil.nmemFree(p);MemoryUtil.nmemFree(address);}}
}
