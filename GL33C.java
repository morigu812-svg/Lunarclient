package org.lwjgl.opengl;
import java.nio.ByteBuffer;

// WebGL 2 subset. Offsets are byte offsets into bound buffers, never host pointers.
public final class GL33C {
    private static native int op(int code,int a,int b,int c,int d,int e,int f);
    private static native void source(int shader,String text);
    private static native void upload(int target,byte[] data,int length,int usage);
    private static native void color(float r,float g,float b,float a);
    public static void glViewport(int x,int y,int w,int h){op(1,x,y,w,h,0,0);}
    public static void glClearColor(float r,float g,float b,float a){color(r,g,b,a);}
    public static void glClear(int mask){op(2,mask,0,0,0,0,0);}
    public static int glCreateShader(int type){return op(3,type,0,0,0,0,0);}
    public static void glShaderSource(int id,CharSequence text){source(id,text.toString());}
    public static void glCompileShader(int id){op(4,id,0,0,0,0,0);}
    public static int glCreateProgram(){return op(5,0,0,0,0,0,0);}
    public static void glAttachShader(int p,int s){op(6,p,s,0,0,0,0);}
    public static void glLinkProgram(int p){op(7,p,0,0,0,0,0);}
    public static void glUseProgram(int p){op(8,p,0,0,0,0,0);}
    public static int glGenBuffers(){return op(9,0,0,0,0,0,0);}
    public static void glBindBuffer(int target,int id){op(10,target,id,0,0,0,0);}
    public static void glBufferData(int target,ByteBuffer data,int usage){
        byte[] copy=new byte[data.remaining()];data.duplicate().get(copy);
        upload(target,copy,copy.length,usage);
    }
    public static void glVertexAttribPointer(int i,int size,int type,boolean norm,int stride,long offset){
        op(11,i,size,type,norm?1:0,stride,Math.toIntExact(offset));
    }
    public static void glEnableVertexAttribArray(int i){op(12,i,0,0,0,0,0);}
    public static void glDrawElements(int mode,int n,int type,long offset){op(13,mode,n,type,Math.toIntExact(offset),0,0);}
    public static void glDrawArrays(int mode,int first,int count){op(14,mode,first,count,0,0,0);}
    public static int glGetError(){return op(15,0,0,0,0,0,0);}
    public static void glDeleteBuffers(int id){op(16,id,0,0,0,0,0);}
    public static void glDeleteShader(int id){op(17,id,0,0,0,0,0);}
    public static void glDeleteProgram(int id){op(18,id,0,0,0,0,0);}
    public static int glGetShaderi(int id,int key){return op(19,id,key,0,0,0,0);}
    public static int glGetProgrami(int id,int key){return op(20,id,key,0,0,0,0);}
    public static void glEnable(int cap){op(21,cap,0,0,0,0,0);}
    public static void glDisable(int cap){op(22,cap,0,0,0,0,0);}
    public static void glDepthFunc(int func){op(23,func,0,0,0,0,0);}
    public static void glDepthMask(boolean b){op(24,b?1:0,0,0,0,0,0);}
    public static void glBlendFuncSeparate(int a,int b,int c,int d){op(25,a,b,c,d,0,0);}
    public static void glBlendEquationSeparate(int a,int b){op(26,a,b,0,0,0,0);}
    public static void glActiveTexture(int t){op(27,t,0,0,0,0,0);}
    public static int glGenTextures(){return op(28,0,0,0,0,0,0);}
    public static void glBindTexture(int t,int handle){op(29,t,handle,0,0,0,0);}
    public static void glDeleteTextures(int handle){op(30,handle,0,0,0,0,0);}
}
