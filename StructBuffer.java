package org.lwjgl.system;
import java.nio.*;
import java.util.*;
import java.util.stream.*;
import java.util.function.*;
public abstract class StructBuffer<S extends Struct,T extends StructBuffer<S,T>> extends CustomBuffer<T> implements Iterable<S>,AutoCloseable {
    private final ArrayList<S> data;
    protected StructBuffer(int n,Supplier<S> factory){
        super(LongBuffer.allocate(Objects.checkIndex(n,65537)));
        data=new ArrayList<>(n);
        for(int i=0;i<n;i++)data.add(factory.get());
    }
    public S get(int i){return data.get(Objects.checkIndex(i,limit()));}
    public S get(){int i=position();S s=get(i);view.position(i+1);return s;}
    public T put(S value){
        int i=position();
        if(!hasRemaining())throw new BufferOverflowException();
        data.set(i,copy(value));view.position(i+1);return self();
    }
    protected abstract S copy(S value);
    public Iterator<S> iterator(){return Collections.unmodifiableList(data.subList(position(),limit())).iterator();}
    public Stream<S> stream(){return data.subList(position(),limit()).stream();}
    public long address0(){throw new UnsupportedOperationException("managed structure array");}
    public void free(){data.clear();view.clear().limit(0);}
    public void close(){free();}
}
