package org.lwjgl.sdl;
public final class SDLMouse {
    private static native float pointer(int key,float value);
    public static int SDL_GetMouseState(java.nio.FloatBuffer x,java.nio.FloatBuffer y){
        if(x!=null)x.put(x.position(),pointer(0,0));
        if(y!=null)y.put(y.position(),pointer(1,0));
        return (int)pointer(2,0);
    }
    public static boolean SDL_HideCursor(){return pointer(3,0)>0;}
    public static boolean SDL_ShowCursor(){return pointer(3,1)>0;}
    public static boolean SDL_SetWindowRelativeMouseMode(long w,boolean value){return w!=0&&w==SDLVideo.current()&&pointer(4,value?1:0)>0;}
    public static void SDL_WarpMouseInWindow(long w,float x,float y){
        if(w!=0&&w==SDLVideo.current()){pointer(5,x);pointer(6,y);}
    }

    public static long SDL_CreateSystemCursor(int id){return id>=0&&id<20?id+1:0;}
    public static long SDL_GetDefaultCursor(){return 1;}
    public static boolean SDL_SetCursor(long c){return c>=0&&c<=20&&pointer(7,(int)c)>0;}
    public static int SDL_GetGlobalMouseState(java.nio.FloatBuffer x,java.nio.FloatBuffer y){
        if(x!=null)x.put(x.position(),pointer(0,0)+SDLVideo.screen(11));
        if(y!=null)y.put(y.position(),pointer(1,0)+SDLVideo.screen(12));
        return (int)pointer(2,0);
    }
}
