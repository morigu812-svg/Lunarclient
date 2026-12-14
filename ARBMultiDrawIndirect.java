package org.lwjgl.opengl;
public final class ARBMultiDrawIndirect {
    public static void glMultiDrawArraysIndirect(int mode,long offset,int count,int stride){ARBDrawIndirect.run(mode,0,offset,count,stride);}
    public static void glMultiDrawElementsIndirect(int mode,int type,long offset,int count,int stride){ARBDrawIndirect.run(mode,type,offset,count,stride);}
}
