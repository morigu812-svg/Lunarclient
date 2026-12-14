package com.mojang.jtracy;
import java.util.HashMap;
public final class MemoryPool {
    private final HashMap<Long,Integer> allocations=new HashMap<>();
    public synchronized void malloc(long addr,int length){allocations.put(addr,length);}
    public synchronized void free(long addr){allocations.remove(addr);}
}
