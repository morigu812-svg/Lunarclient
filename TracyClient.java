package com.mojang.jtracy;
public final class TracyClient {
    public static boolean isAvailable(){return false;}
    public static MemoryPool createMemoryPool(String label){return new MemoryPool();}
}

