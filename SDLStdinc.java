package org.lwjgl.sdl;
import java.nio.IntBuffer;
import java.util.*;
import org.lwjgl.PointerBuffer;
public final class SDLStdinc {
    private static final Map<IntBuffer,Long> allocations=new IdentityHashMap<>();
    static IntBuffer displayList(){
        long p=org.lwjgl.system.MemoryUtil.nmemAlloc(4);
        IntBuffer out=org.lwjgl.system.MemoryUtil.memIntBuffer(p,1);out.put(0,1);
        allocations.put(out,p);return out;
    }
    public static void SDL_free(IntBuffer b){
        if(b==null)return;
        Long p=allocations.remove(b);
        if(p!=null)org.lwjgl.system.MemoryUtil.nmemFree(p);
        b.clear().limit(0);
    }
    public static void SDL_free(PointerBuffer b){if(b!=null)b.free();}
}
