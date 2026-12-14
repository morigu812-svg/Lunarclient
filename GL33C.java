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
    // Extended WebGL 2 operations
    public static int glGenFramebuffers(){return op(31,0,0,0,0,0,0);}
    public static int glGenVertexArrays(){return op(32,0,0,0,0,0,0);}
    public static int glGenSamplers(){return op(33,0,0,0,0,0,0);}
    public static void glBindFramebuffer(int a,int b){op(34,a,b,0,0,0,0);}
    public static void glBindVertexArray(int a){op(35,a,0,0,0,0,0);}
    public static void glBindSampler(int a,int b){op(36,a,b,0,0,0,0);}
    public static void glDeleteFramebuffers(int a){op(37,a,0,0,0,0,0);}
    public static void glDeleteVertexArrays(int a){op(38,a,0,0,0,0,0);}
    public static void glDeleteSamplers(int a){op(39,a,0,0,0,0,0);}
    public static void glFramebufferTexture2D(int a,int b,int c,int d,int e){op(40,a,b,c,d,e,0);}
    public static void glTexParameteri(int a,int b,int c){op(41,a,b,c,0,0,0);}
    public static void glSamplerParameteri(int a,int b,int c){op(42,a,b,c,0,0,0);}
    public static void glScissor(int a,int b,int c,int d){op(43,a,b,c,d,0,0);}
    public static void glClearStencil(int a){op(44,a,0,0,0,0,0);}
    public static void glStencilFuncSeparate(int a,int b,int c,int d){op(45,a,b,c,d,0,0);}
    public static void glStencilOpSeparate(int a,int b,int c,int d){op(46,a,b,c,d,0,0);}
    public static void glStencilMaskSeparate(int a,int b){op(47,a,b,0,0,0,0);}
    public static void glStencilMask(int a){op(48,a,0,0,0,0,0);}
    public static void glUniformBlockBinding(int a,int b,int c){op(49,a,b,c,0,0,0);}
    public static void glUniform1i(int a,int b){op(50,a,b,0,0,0,0);}
    public static void glBindBufferRange(int a,int b,int c,long d,long e){op(51,a,b,c,Math.toIntExact(d),Math.toIntExact(e),0);}
    public static void glBufferData(int a,long b,int c){op(52,a,Math.toIntExact(b),c,0,0,0);}
    public static void glCopyBufferSubData(int a,int b,long c,long d,long e){op(53,a,b,Math.toIntExact(c),Math.toIntExact(d),Math.toIntExact(e),0);}
    public static void glDrawArraysInstanced(int a,int b,int c,int d){op(54,a,b,c,d,0,0);}
    public static void glDrawElementsInstancedBaseVertex(int a,int b,int c,long d,int e,int f){op(55,a,b,c,Math.toIntExact(d),e,f);}
    public static void glDrawBuffer(int a){op(56,a,0,0,0,0,0);}
    public static void glDrawBuffers(int a){op(57,a,0,0,0,0,0);}
    public static void glVertexAttribDivisor(int a,int b){op(58,a,b,0,0,0,0);}
    public static void glVertexAttribIPointer(int a,int b,int c,int d,long e){op(59,a,b,c,d,Math.toIntExact(e),0);}
    public static void glPixelStorei(int a,int b){op(60,a,b,0,0,0,0);}
    public static void glFinish(){op(61,0,0,0,0,0,0);}
    public static int glGetInteger(int a){return op(62,a,0,0,0,0,0);}
    public static void glColorMaski(int a,boolean b,boolean c,boolean d,boolean e){op(63,a,b?1:0,c?1:0,d?1:0,e?1:0,0);}
    public static void glEnablei(int a,int b){op(64,a,b,0,0,0,0);}
    public static void glDisablei(int a,int b){op(65,a,b,0,0,0,0);}
    private static native void floats(int kind,int a,int b,float c,float d);
    private static native int uniform(int program,String name,boolean block);
    private static native void bytes(int op,int target,int level,int x,int y,int w,int h,int format,int type,byte[] data,int size);
    private static native void buffers(int[] ids,int size);
    private static native void blit(int x,int y,int z,int w,int a,int b,int c,int d,int mask,int filter);
    public static void glBlitFramebuffer(int x,int y,int z,int w,int a,int b,int c,int d,int mask,int filter){
        blit(x,y,z,w,a,b,c,d,mask,filter);
    }
    public static int glGetUniformBlockIndex(int p,CharSequence name){return uniform(p,name.toString(),true);}
    public static int glGetUniformLocation(int p,CharSequence name){return uniform(p,name.toString(),false);}
    public static void glDrawBuffers(int[] ids){buffers(ids,ids.length);}
    public static void glClearDepth(double d){floats(1,0,0,(float)d,0);}
    public static void glPolygonOffset(float factor,float units){floats(2,0,0,factor,units);}
    public static void glSamplerParameterf(int id,int key,float value){floats(3,id,key,value,0);}
    private static byte[] copy(ByteBuffer data){
        if(data==null)return null;
        byte[] b=new byte[data.remaining()];data.duplicate().get(b);return b;
    }
    public static void glTexImage2D(int t,int l,int internal,int w,int h,int border,int fmt,int type,ByteBuffer data){
        bytes(1,t,l,internal,border,w,h,fmt,type,copy(data),data==null?0:data.remaining());
    }
    public static void glTexSubImage2D(int t,int l,int x,int y,int w,int h,int fmt,int type,ByteBuffer data){
        bytes(2,t,l,x,y,w,h,fmt,type,copy(data),data.remaining());
    }
    public static void glBufferSubData(int target,long offset,ByteBuffer data){
        bytes(3,target,Math.toIntExact(offset),0,0,0,0,0,0,copy(data),data.remaining());
    }
}
