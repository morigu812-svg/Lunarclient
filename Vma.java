package org.lwjgl.util.vma;

import java.nio.*;
import java.util.*;
import org.lwjgl.PointerBuffer;
import org.lwjgl.vulkan.*;
import org.lwjgl.system.MemoryUtil;

// Host-visible buffers only. Synchronize shadow memory on the final unmap.
// No persistent mappings or GPU writes to mapped resources.
public final class Vma {
    static final class Allocation {
        long address,buffer;
        int size,maps;
    }
    static final class Allocator {
        final VkDevice device;
        final Map<Long,Allocation> allocations=new HashMap<>();
        Allocator(VkDevice device){this.device=device;}
    }
    private static final Map<Long,Allocator> allocators=new HashMap<>();
    private static long next;
    private static Allocator allocator(long id){
        var a=allocators.get(id);
        if(a==null)throw new IllegalArgumentException("unknown allocator");
        return a;
    }
    private static Allocation allocation(Allocator a,long id){
        var b=a.allocations.get(id);
        if(b==null)throw new IllegalArgumentException("unknown allocation");
        return b;
    }
    public static int vmaCreateAllocator(VmaAllocatorCreateInfo info,PointerBuffer out){
        var d=info.device();var f=info.pVulkanFunctions();
        if(d==null||f==null||f.instance!=info.instance()||f.device!=d||d.getPhysicalDevice()!=info.physicalDevice()||
            Integer.compareUnsigned(info.vulkanApiVersion(),0x402fff)>0||!out.hasRemaining())return -3;
        long id=++next;
        out.put(out.position(),id);allocators.put(id,new Allocator(d));return 0;
    }
    public static void vmaDestroyAllocator(long id){
        if(!allocator(id).allocations.isEmpty())throw new IllegalStateException("live allocations");
        allocators.remove(id);
    }
    public static void releaseDevice(long device){
        var it=allocators.values().iterator();
        while(it.hasNext()){
            var a=it.next();if(a.device.address()!=device)continue;
            for(Allocation b:a.allocations.values())MemoryUtil.nmemFree(b.address);
            it.remove();
        }
    }
    public static int vmaCreateBuffer(long id,VkBufferCreateInfo info,VmaAllocationCreateInfo request,
            LongBuffer buffer,PointerBuffer result,VmaAllocationInfo details){
        var a=allocator(id);
        if(!info.initialized()||info.size()<=0||info.size()>67108864||buffer.isReadOnly()||
            !buffer.hasRemaining()||!result.hasRemaining())return -3;
        if(info.sharingMode()!=0||(info.usage()&~0x1c0)!=0||info.usage()==0||
            (request.requiredFlags()&~6)!=0||(request.flags()&~0xc00)!=0||
            !Set.of(0,2,3,7,9).contains(request.usage()))return -8;
        var b=new Allocation();b.size=(int)info.size();
        try{
            b.address=MemoryUtil.nmemAlloc(b.size);
            b.buffer=WebGPUDriver.uploadBuffer(a.device,MemoryUtil.memByteBuffer(b.address,b.size));
        }catch(OutOfMemoryError|IllegalStateException err){
            MemoryUtil.nmemFree(b.address);return -2;
        }
        long key=++next;
        a.allocations.put(key,b);buffer.put(buffer.position(),b.buffer);result.put(result.position(),key);
        if(details!=null)details.type=0;
        return 0;
    }
    public static int vmaMapMemory(long id,long key,PointerBuffer result){
        var b=allocation(allocator(id),key);
        result.put(result.position(),b.address);b.maps++;return 0;
    }
    public static void vmaUnmapMemory(long id,long key){
        var a=allocator(id);var b=allocation(a,key);
        if(b.maps<1)throw new IllegalStateException("not mapped");
        if(--b.maps==0)WebGPUDriver.updateBuffer(a.device,b.buffer,MemoryUtil.memByteBuffer(b.address,b.size));
    }
    public static void vmaDestroyBuffer(long id,long buffer,long key){
        var a=allocator(id);var b=allocation(a,key);
        if(b.buffer!=buffer||b.maps!=0)throw new IllegalStateException("wrong buffer or active map");
        VK12.vkDestroyBuffer(a.device,buffer,null);
        MemoryUtil.nmemFree(b.address);a.allocations.remove(key);
    }
}
