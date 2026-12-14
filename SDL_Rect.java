package org.lwjgl.sdl;
import java.nio.*;
import org.lwjgl.system.MemoryStack;
public final class SDL_Rect {
    final IntBuffer data;
    private SDL_Rect(IntBuffer data){this.data=data;}
    public static SDL_Rect malloc(MemoryStack s){return new SDL_Rect(s.mallocInt(4));}
    public static Buffer malloc(int count,MemoryStack s){return new Buffer(s.mallocInt(Math.multiplyExact(count,4)));}
    public int x(){return data.get(0);}
    public int y(){return data.get(1);}
    public int w(){return data.get(2);}
    public int h(){return data.get(3);}
    public static final class Buffer{
        final IntBuffer data;
        Buffer(IntBuffer v){data=v;}
        public Buffer x(int v){data.put(0,v);return this;}
        public Buffer y(int v){data.put(1,v);return this;}
        public Buffer w(int v){data.put(2,v);return this;}
        public Buffer h(int v){data.put(3,v);return this;}
    }
}
