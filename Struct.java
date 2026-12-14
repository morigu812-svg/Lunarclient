package org.lwjgl.system;
public abstract class Struct {
    private final long ptr;
    private final int bytes;
    protected Struct(long p,int n){ptr=p;bytes=n;}
    public final long address(){return ptr;}
    public final int sizeof(){return bytes;}
}
