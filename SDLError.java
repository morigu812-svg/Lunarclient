package org.lwjgl.sdl;
public final class SDLError {
    static String error="";
    public static String SDL_GetError(){return error;}
}
