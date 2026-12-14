package org.lwjgl.opengl;
import static org.lwjgl.opengl.GL33C.*;
public final class ARBBaseInstance {
    public static void glDrawArraysInstancedBaseInstance(int mode,int first,int count,int n,int base){
        if(base!=0)throw new UnsupportedOperationException("base instance");glDrawArraysInstanced(mode,first,count,n);
    }
    public static void glDrawElementsInstancedBaseVertexBaseInstance(int mode,int count,int type,long off,int n,int vertex,int base){
        if(base!=0)throw new UnsupportedOperationException("base instance");glDrawElementsInstancedBaseVertex(mode,count,type,off,n,vertex);
    }
}
