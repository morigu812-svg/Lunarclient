package org.lwjgl.system;
public abstract class Struct implements Pointer {
    private final long ptr;
    private final int bytes;
    protected Struct(long p,int n){ptr=p;bytes=n;}
    public long address(){return ptr;}
    public int sizeof(){return bytes;}
}

