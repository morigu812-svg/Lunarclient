package org.lwjgl.sdl;
import java.nio.*;
public final class SDLSurface {
    public static SDL_Surface SDL_CreateSurfaceFrom(int w,int h,int fmt,ByteBuffer src,int pitch){
        if(src==null||w<1||h<1||pitch<w*4L||pitch*(long)h>src.remaining())return null;
        return new SDL_Surface(w,h,fmt,src,pitch);
    }
    public static boolean SDL_AddSurfaceAlternateImage(SDL_Surface base,SDL_Surface alt){
        return base!=null&&alt!=null&&alt!=base&&base.pixels!=null&&alt.pixels!=null&&base.images.add(alt);
    }
    public static void SDL_DestroySurface(SDL_Surface s){if(s!=null){s.pixels=null;s.images.clear();}}
}
