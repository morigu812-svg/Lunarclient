package org.lwjgl.sdl;
public final class SDLMisc {
    private static native int open(String url);
    public static boolean SDL_OpenURL(CharSequence url){
        boolean ok=url!=null&&open(url.toString())!=0;
        if(!ok)SDLError.error="URL rejected or blocked";return ok;
    }
}
