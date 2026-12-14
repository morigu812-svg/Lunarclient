package org.lwjgl.opengl;
import java.nio.*;
import static org.lwjgl.opengl.GL33C.*;
public final class ARBDirectStateAccess {
    private static final int R=0x8f36,W=0x8f37;
    private static void with(int id,Runnable action){
        int old=bound(W);glBindBuffer(W,id);
        try{action.run();}finally{glBindBuffer(W,old);}
    }
    public static int glCreateBuffers(){int id=glGenBuffers();with(id,()->{});return id;}
    public static int glCreateFramebuffers(){
        int prev=bound(0x8ca6),id=glGenFramebuffers();
        glBindFramebuffer(0x8ca9,id);glBindFramebuffer(0x8ca9,prev);return id;
    }
    public static void glNamedBufferData(int id,long size,int usage){with(id,()->glBufferData(W,size,usage));}
    public static void glNamedBufferData(int id,ByteBuffer src,int usage){with(id,()->glBufferData(W,src,usage));}
    public static void glNamedBufferSubData(int id,long off,ByteBuffer src){with(id,()->glBufferSubData(W,off,src));}
    public static void glNamedBufferStorage(int id,long size,int flags){with(id,()->ARBBufferStorage.glBufferStorage(W,size,flags));}
    public static void glNamedBufferStorage(int id,ByteBuffer src,int flags){with(id,()->ARBBufferStorage.glBufferStorage(W,src,flags));}
    public static void glCopyNamedBufferSubData(int src,int dst,long off,long pos,long n){
        int old=bound(R);glBindBuffer(R,src);
        try{with(dst,()->glCopyBufferSubData(R,W,off,pos,n));}finally{glBindBuffer(R,old);}
    }
    public static ByteBuffer glMapNamedBufferRange(int id,long off,long n,int flags){
        int old=bound(W);glBindBuffer(W,id);
        try{return glMapBufferRange(W,off,n,flags);}finally{glBindBuffer(W,old);}
    }
    public static boolean glUnmapNamedBuffer(int id){
        int old=bound(W);glBindBuffer(W,id);
        try{return glUnmapBuffer(W);}finally{glBindBuffer(W,old);}
    }
    public static void glFlushMappedNamedBufferRange(int id,long off,long n){with(id,()->glFlushMappedBufferRange(W,off,n));}
    public static void glNamedFramebufferTexture(int id,int attachment,int texture,int level){
        int old=bound(0x8ca6);glBindFramebuffer(0x8ca9,id);
        try{glFramebufferTexture2D(0x8ca9,attachment,0x0de1,texture,level);}finally{glBindFramebuffer(0x8ca9,old);}
    }
    public static void glBlitNamedFramebuffer(int src,int dst,int x,int y,int w,int h,int x2,int y2,int w2,int h2,int mask,int filter){
        int a=bound(0x8caa),b=bound(0x8ca6);glBindFramebuffer(0x8ca8,src);glBindFramebuffer(0x8ca9,dst);
        try{glBlitFramebuffer(x,y,w,h,x2,y2,w2,h2,mask,filter);}
        finally{glBindFramebuffer(0x8ca8,a);glBindFramebuffer(0x8ca9,b);}
    }
}
