package org.lwjgl.sdl;
public final class SDL_LogOutputFunction implements SDL_LogOutputFunctionI,AutoCloseable {
    private SDL_LogOutputFunctionI callback;
    private SDL_LogOutputFunction(SDL_LogOutputFunctionI cb){callback=java.util.Objects.requireNonNull(cb);}
    public static SDL_LogOutputFunction create(SDL_LogOutputFunctionI fn){return new SDL_LogOutputFunction(fn);}
    public void invoke(long user,int category,int priority,long p){if(callback!=null)callback.invoke(user,category,priority,p);}
    public void close(){callback=null;}
    public void free(){close();}
}
