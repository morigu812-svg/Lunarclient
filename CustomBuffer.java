package org.lwjgl.system;
import java.nio.*;
public abstract class CustomBuffer<T extends CustomBuffer<T>> {
    protected final LongBuffer view;
    protected CustomBuffer(LongBuffer data){view=data;}
    protected abstract T self();
    public abstract T slice(int start,int length);
    public abstract long address0();
    public abstract void free();
    public int capacity(){return view.capacity();}
    public int remaining(){return view.remaining();}
    public boolean hasRemaining(){return view.hasRemaining();}
    public int limit(){return view.limit();}
    public T limit(int n){view.limit(n);return self();}
    public T position(int i){view.position(i);return self();}
    public int position(){return view.position();}
    public T flip(){view.flip();return self();}
    public T rewind(){view.rewind();return self();}
    public T clear(){view.clear();return self();}
}
