package org.lwjgl.opengl;
public final class GL {
    private static GLCapabilities capabilities;
    private static native int extensions();
    public static GLCapabilities createCapabilities(){
        int mask=extensions();
        if(mask<0)throw new IllegalStateException("missing WebGL context");
        return capabilities=new GLCapabilities((mask&1)!=0);
    }
    public static GLCapabilities getCapabilities(){
        if(capabilities==null)throw new IllegalStateException("uninitialized context");return capabilities;
    }
    public static void destroy(){capabilities=null;provider=null;KHRDebug.reset();}

    private static org.lwjgl.system.FunctionProvider provider;
    public static void create(org.lwjgl.system.FunctionProvider p){provider=java.util.Objects.requireNonNull(p);}
    public static org.lwjgl.system.FunctionProvider getFunctionProvider(){
        if(provider==null)provider=org.lwjgl.sdl.SDLVideo::SDL_GL_GetProcAddress;
        return provider;
    }
}
