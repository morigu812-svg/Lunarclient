package org.lwjgl.sdl;
public final class SDLKeyboard {
    private static native int state(int key);
    public static short SDL_GetModState(){return (short)state(-1);}
    public static java.nio.ByteBuffer SDL_GetKeyboardState(){
        var buf=java.nio.ByteBuffer.allocate(512);
        for(int i=state(-2);i>0;i=state(-2-i))buf.put(i,(byte)1);
        return buf;
    }
}
