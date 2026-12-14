package org.lwjgl.vulkan;
import java.nio.*;
import java.util.*;
import org.lwjgl.system.*;
import org.lwjgl.vulkan.*;
import org.lwjgl.PointerBuffer;

public final class VkSurfaceFormatKHR {
    int format,space;
    public int format(){return format;}
    public int colorSpace(){return space;}
    public static Buffer calloc(int count){return new Buffer(count);}
    public static final class Buffer implements Iterable<VkSurfaceFormatKHR>,AutoCloseable {
        final List<VkSurfaceFormatKHR> values=new ArrayList<>();
        Buffer(int n){
            if(n<0)throw new IllegalArgumentException();
            for(int i=0;i<n;i++)values.add(new VkSurfaceFormatKHR());
        }
        public VkSurfaceFormatKHR get(int i){return values.get(i);}
        public Iterator<VkSurfaceFormatKHR> iterator(){return Collections.unmodifiableList(values).iterator();}
        public void close(){values.clear();}
    }
}
