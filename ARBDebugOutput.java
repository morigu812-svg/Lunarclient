package org.lwjgl.opengl;
public final class ARBDebugOutput {
    public static void glDebugMessageCallbackARB(GLDebugMessageARBCallbackI cb,long user){KHRDebug.glDebugMessageCallback(cb==null?null:cb::invoke,user);}
    public static void glDebugMessageControlARB(int s,int t,int sev,int[] ids,boolean enabled){KHRDebug.glDebugMessageControl(s,t,sev,ids,enabled);}
}
