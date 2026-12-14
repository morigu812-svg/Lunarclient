package org.lwjgl.opengl;
import static org.lwjgl.opengl.GL33C.*;
public final class ARBVertexAttribBinding {
    private static native void vertex(int op,int a,int b,int c,int d,int e);
    public static void glBindVertexBuffer(int slot,int buf,long off,int stride){vertex(1,slot,buf,Math.toIntExact(off),stride,0);}
    public static void glVertexAttribBinding(int attrib,int slot){vertex(2,attrib,slot,0,0,0);}
    public static void glVertexAttribFormat(int attrib,int n,int type,boolean norm,int off){vertex(3,attrib,n,type,norm?1:0,off);}
    public static void glVertexAttribIFormat(int attrib,int n,int type,int off){vertex(4,attrib,n,type,0,off);}
    public static void glVertexBindingDivisor(int slot,int divisor){vertex(5,slot,divisor,0,0,0);}
}
