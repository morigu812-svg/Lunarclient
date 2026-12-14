package org.lwjgl.vulkan;
import java.nio.*;
import java.util.*;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.*;
import static org.lwjgl.vulkan.WebGPUDriver.*;
abstract class ManagedVk extends Struct {
    private long pointer;
    private ManagedVk owner;
    private int displacement;
    final void viewOf(ManagedVk parent,int offset){owner=parent;displacement=offset;}
    int structureType;
    ManagedVk next;
    private MemoryStack stack;
    @SuppressWarnings("unchecked")
    final <T extends ManagedVk>T bind(MemoryStack stack){this.stack=stack;return (T)this;}
    ManagedVk(){super(0,256);}
    final void init(int v){structureType=v;if(pointer!=0)MemoryUtil.memPutInt(pointer,v);}
    final void chain(ManagedVk value){
        if(value!=null){
            for(ManagedVk p=this;p!=null;p=p.next)if(p==value)throw new IllegalArgumentException("pNext cycle");
            value.next=next;
        }
        next=value;
        if(pointer!=0)MemoryUtil.memPutLong(pointer+8,value==null?0:value.address());
    }
    public long address(){
        if(owner!=null)return owner.address()+displacement;
        if(pointer==0){
            pointer=stack==null?MemoryUtil.nmemCalloc(1,256):stack.ncalloc(8,1,256);
            MemoryUtil.memPutInt(pointer,structureType);
            if(next!=null)MemoryUtil.memPutLong(pointer+8,next.address());
        }
        return pointer;
    }
    public void free(){if(pointer!=0){if(stack==null)MemoryUtil.nmemFree(pointer);pointer=0;}}
}
