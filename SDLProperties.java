package org.lwjgl.sdl;
public final class SDLProperties {
    // DOM surfaces have no native HWND, NSWindow or X11 pointer.
    public static long SDL_GetPointerProperty(int properties,CharSequence key,long fallback){
        if(properties==0||properties!=SDLVideo.current())SDLError.error="Invalid window properties";
        return fallback;
    }
}
