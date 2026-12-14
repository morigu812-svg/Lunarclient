package org.lwjgl.sdl;
public final class SDLMessageBox {
    private static native int show(String title,String message);
    public static boolean SDL_ShowSimpleMessageBox(int flags,CharSequence title,CharSequence msg,long window){
        return show(title.toString(),msg.toString())!=0;
    }
}
