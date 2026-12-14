package org.lwjgl.sdl;
public final class SDLEvents {
    private static native int poll(boolean consume);
    private static native double read(int index);
    private static native String text();
    private static native void flush(int lo,int hi);
    public static boolean SDL_PollEvent(SDL_Event e){
        org.lwjgl.openal.SOFTSystemEvents.pump();
        int code=poll(e!=null);
        if(code==0)return false;
        if(e!=null){
            e.code=code;
            for(int i=0;i<4;i++)e.values[i]=read(i);
            e.text=(code==770||code==771||code==0x1001)?text():null;
        }
        return true;
    }
    public static long SDL_GetWindowFromEvent(SDL_Event e){return e==null||e.code==0?0:SDLVideo.current();}
    public static void SDL_FlushEvents(int min,int max){flush(min,max);}
    public static void SDL_PumpEvents(){SDLVideo.screen(27);}
}
