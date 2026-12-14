package org.lwjgl.sdl;
import java.nio.*;
import org.lwjgl.system.MemoryStack;
public final class SDL_DisplayMode {
    private ByteBuffer values;
    private SDL_DisplayMode(ByteBuffer bytes){values=bytes;}
    public static SDL_DisplayMode malloc(MemoryStack stack){return new SDL_DisplayMode(stack.malloc(32));}
    public static SDL_DisplayMode create(long p){return new SDL_DisplayMode(org.lwjgl.system.MemoryUtil.memByteBuffer(p,32));}
    static SDL_DisplayMode browser(){return new SDL_DisplayMode(ByteBuffer.allocate(32).order(ByteOrder.LITTLE_ENDIAN)).update();}
    SDL_DisplayMode update(){
        values.putInt(0,1).putInt(4,0x16762004).putInt(8,SDLVideo.screen(14)).putInt(12,SDLVideo.screen(15)).putFloat(16,1f);
        return this;
    }
    public int format(){return values.getInt(4);}
    public int w(){return values.getInt(8);}
    public int h(){return values.getInt(12);}
    public float refresh_rate(){return values.getFloat(20);}
    ByteBuffer bytes(){return values.duplicate();}
}
