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
    public static java.nio.IntBuffer SDL_GetDisplays(){return SDLStdinc.displayList();}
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

    static int screen(int op){return video(op,0,0,"");}
    static final java.util.Map<Integer,Integer> attributes=new java.util.HashMap<>();
    public static SDL_DisplayMode SDL_GetDesktopDisplayMode(int id){return id==1?SDL_DisplayMode.browser():null;}
    public static SDL_DisplayMode SDL_GetCurrentDisplayMode(int id){return SDL_GetDesktopDisplayMode(id);}
    public static boolean SDL_GetDisplayBounds(int id,SDL_Rect rect){
        if(id!=1||rect==null)return false;
        rect.data.put(0,0).put(1,0).put(2,screen(14)).put(3,screen(15));return true;
    }
    public static boolean SDL_GetClosestFullscreenDisplayMode(int id,int w,int h,float hz,boolean high,SDL_DisplayMode out){
        if(id!=1||out==null||w>screen(14)||h>screen(15))return false;out.update();return true;
    }
    public static SDL_DisplayMode SDL_GetWindowFullscreenMode(long w){return valid(w)&&screen(16)!=0?SDL_DisplayMode.browser():null;}
    public static long SDL_GetWindowFlags(long w){return valid(w)?screen(17):0;}
    public static boolean SDL_SetWindowFullscreen(long w,boolean full){return valid(w)&&video(18,full?1:0,0,"")!=0;}
    public static boolean SDL_RestoreWindow(long w){return valid(w)&&SDL_SetWindowFullscreen(w,false)&&SDL_ShowWindow(w);}
    public static boolean SDL_SetWindowMaximumSize(long w,int x,int y){return valid(w)&&video(19,x,y,"")!=0;}
    public static boolean SDL_SetWindowMinimumSize(long w,int x,int y){return valid(w)&&video(20,x,y,"")!=0;}
    public static boolean SDL_SetWindowBordered(long w,boolean border){return valid(w)&&video(21,border?1:0,0,"")!=0;}
    public static boolean SDL_SetWindowPosition(long w,int x,int y){return valid(w)&&video(22,x,y,"")!=0;}
    public static boolean SDL_SyncWindow(long w){return valid(w)&&screen(23)!=0;}
    public static boolean SDL_GL_MakeCurrent(long w,long c){return valid(w)&&context!=0&&context==c&&screen(24)!=0;}
    public static boolean SDL_GL_SetAttribute(int key,int value){
        if(key<0||key>27)return false;
        attributes.put(key,value);return true;
    }
    public static boolean SDL_GL_GetAttribute(int key,IntBuffer value){
        if(value==null)return false;
        int v=context!=0?video(25,key,0,""):attributes.getOrDefault(key,-1);
        if(v<0)return false;value.put(value.position(),v);return true;
    }
    public static boolean SDL_GL_SetSwapInterval(int n){return context!=0&&video(26,n,0,"")!=0;}

    public static boolean SDL_SetWindowFullscreenMode(long w,SDL_DisplayMode mode){
        if(!valid(w))return false;
        // The display exposes only the native desktop mode.
        return mode==null||mode.w()==screen(14)&&mode.h()==screen(15);
    }
    public static boolean SDL_SetWindowMouseGrab(long w,boolean grab){return valid(w)&&video(28,grab?1:0,0,"")!=0;}
    public static int SDL_GetWindowProperties(long w){return valid(w)?(int)w:0;}

    private static final org.lwjgl.system.BrowserLibrary glLib=new org.lwjgl.system.BrowserLibrary("webgl2",org.lwjgl.opengl.GL33C.class,org.lwjgl.opengl.KHRDebug.class,org.lwjgl.opengl.ARBDirectStateAccess.class);
    private static boolean loaded;
    private static native int icon(int w,int h,int pitch,int format,byte[] data,int length);
    public static boolean SDL_GL_LoadLibrary(java.nio.ByteBuffer name){
        if(name!=null&&!SDLClipboard.decode(name).isEmpty()){SDLError.error="External GL libraries unavailable";return false;}
        loaded=screen(29)!=0;
        if(!loaded)SDLError.error="WebGL 2 unavailable";
        return loaded;
    }
    public static void SDL_GL_UnloadLibrary(){loaded=false;glLib.free();}
    public static long SDL_GL_GetProcAddress(CharSequence key){
        if(!loaded&&context==0)return 0;
        return glLib.getFunctionAddress(key);
    }
    public static org.lwjgl.PointerBuffer SDL_GetFullscreenDisplayModes(int id){
        if(id!=1)return null;
        var list=org.lwjgl.PointerBuffer.allocateDirect(1);
        list.put(SDL_DisplayMode.browser().bytes());list.flip();return list;
    }
    public static boolean SDL_SetWindowIcon(long w,SDL_Surface image){
        if(!valid(w)||image==null||image.pixels==null||image.w()>1024||image.h()>1024)return false;
        int n=Math.multiplyExact(image.pitch,image.h());if(n>8388608)return false;
        byte[] data=new byte[n];image.pixels.duplicate().get(data);
        return icon(image.w(),image.h(),image.pitch,image.format,data,n)!=0;
    }
}
