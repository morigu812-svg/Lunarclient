package org.lwjgl.sdl;
import org.lwjgl.system.MemoryUtil;
public final class SDLLog {
    private static SDL_LogOutputFunctionI handler;
    private static long userdata;
    private static int threshold=3;
    public static void SDL_SetLogOutputFunction(SDL_LogOutputFunctionI fn,long u){handler=fn;userdata=u;}
    public static void SDL_SetLogPriorities(int p){threshold=p;}
    static void log(int category,int priority,String text){
        if(handler==null||priority<threshold)return;
        var b=MemoryUtil.memUTF8(text);long ptr=MemoryUtil.nmemAlloc(b.remaining());
        try{MemoryUtil.memByteBuffer(ptr,b.remaining()).put(b);handler.invoke(userdata,category,priority,ptr);}
        finally{MemoryUtil.nmemFree(ptr);}
    }
}
