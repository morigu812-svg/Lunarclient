package org.lwjgl.sdl;
public final class SDLInit {
    static int active;
    static final java.util.Map<String,String> properties=new java.util.HashMap<>();
    public static boolean SDL_SetAppMetadataProperty(CharSequence k,CharSequence v){
        if(k==null||k.isEmpty())return false;
        if(v==null)properties.remove(k.toString());else properties.put(k.toString(),v.toString());
        return true;
    }
    public static boolean SDL_Init(int flags){
        if((flags&~0x4020)!=0){SDLError.error="Only browser video and events supported";return false;}
        if((flags&32)!=0&&SDLVideo.screen(14)<=0){SDLError.error="No display";return false;}
        active|=flags;SDLLog.log(1,3,"Browser video initialized");return true;
    }
    public static void SDL_Quit(){SDLVideo.SDL_DestroyWindow(SDLVideo.current());properties.clear();SDLVideo.SDL_GL_UnloadLibrary();SDL.getLibrary().free();SDLLog.SDL_SetLogOutputFunction(null,0);active=0;}
}
