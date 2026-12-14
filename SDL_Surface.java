package org.lwjgl.sdl;
import java.nio.*;
public final class SDL_Surface {
    final int width,height,format,pitch;
    ByteBuffer pixels;
    final java.util.List<SDL_Surface> images=new java.util.ArrayList<>();
    SDL_Surface(int w,int h,int fmt,ByteBuffer src,int pitch){width=w;height=h;format=fmt;this.pitch=pitch;pixels=src.slice();}
    public int w(){return width;}
    public int h(){return height;}
}
