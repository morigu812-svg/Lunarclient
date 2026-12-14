package org.lwjgl.sdl;
import java.nio.IntBuffer;

// Single HTML canvas, with logical handles owned by this VM.
public final class SDLVideo {
    private static native int video(int op,int a,int b,String title);
    private static long window, context;
    static long current(){return window;}
    public static boolean SDL_ShowWindow(long w){return valid(w)&&video(9,0,0,"")!=0;}
    public static int SDL_GetPrimaryDisplay(){return 1;}
    public static int SDL_GetDisplayForWindow(long w){return valid(w)?1:0;}
    public static java.nio.IntBuffer SDL_GetDisplays(){return IntBuffer.wrap(new int[]{1});}
    public static String SDL_GetDisplayName(int id){return id==1?"Browser":null;}
    public static float SDL_GetWindowPixelDensity(long w){return valid(w)?video(10,0,0,"")/1000f:0;}
    public static boolean SDL_GetWindowPosition(long w,IntBuffer x,IntBuffer y){
        if(!valid(w))return false;
        if(x!=null)x.put(x.position(),video(11,0,0,""));
        if(y!=null)y.put(y.position(),video(12,0,0,""));
        return true;
    }
    private static int serial;
    private static boolean valid(long w){return w!=0 && w==window;}
    public static long SDL_CreateWindow(CharSequence title,int w,int h,long flags){
        if(window!=0 || video(1,w,h,title.toString())==0)return 0;
        return window=++serial;
    }
    public static String SDL_GetCurrentVideoDriver(){return "web";}
    public static long SDL_GL_CreateContext(long w){
        if(!valid(w)||context!=0||video(2,0,0,"")==0)return 0;
        return context=++serial;
    }
    public static long SDL_GL_GetCurrentWindow(){return context==0?0:window;}
    public static long SDL_GL_GetCurrentContext(){return context;}
    public static boolean SDL_GL_SwapWindow(long w){return valid(w)&&context!=0&&video(3,0,0,"")!=0;}
    public static boolean SDL_SetWindowTitle(long w,CharSequence t){return valid(w)&&video(4,0,0,t.toString())!=0;}
    public static boolean SDL_SetWindowSize(long w,int x,int y){return valid(w)&&video(5,x,y,"")!=0;}
    public static boolean SDL_GetWindowSizeInPixels(long w,IntBuffer x,IntBuffer y){
        if(!valid(w))return false;
        if(x!=null)x.put(x.position(),video(6,0,0,""));
        if(y!=null)y.put(y.position(),video(7,0,0,""));
        return true;
    }
    public static boolean SDL_GL_DestroyContext(long c){
        if(c==0||c!=context)return false;
        video(8,0,0,"");context=0;return true;
    }
    public static void SDL_DestroyWindow(long w){
        if(!valid(w))return;
        SDL_GL_DestroyContext(context);video(13,0,0,"");window=0;
    }
}
