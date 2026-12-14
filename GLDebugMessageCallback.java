package org.lwjgl.opengl;
import org.lwjgl.system.MemoryUtil;
public final class GLDebugMessageCallback implements GLDebugMessageCallbackI,AutoCloseable {
    private GLDebugMessageCallbackI callback;
    private GLDebugMessageCallback(GLDebugMessageCallbackI cb){callback=java.util.Objects.requireNonNull(cb);}
    public static GLDebugMessageCallback create(GLDebugMessageCallbackI cb){return new GLDebugMessageCallback(cb);}
    public static String getMessage(int n,long p){return java.nio.charset.StandardCharsets.UTF_8.decode(MemoryUtil.memByteBuffer(p,n)).toString();}
    public void invoke(int s,int t,int id,int sev,int n,long ptr,long user){if(callback!=null)callback.invoke(s,t,id,sev,n,ptr,user);}
    public void free(){close();}
    public void close(){callback=null;}
}
