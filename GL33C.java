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
    public static void glCompileShader(int id){op(4,id,0,0,0,0,0);
        if(glGetShaderi(id,0x8b81)==0)KHRDebug.emit(0x8248,0x824c,id,0x9146,KHRDebug.label(0x82e1,id)+" "+glGetShaderInfoLog(id,2048));}
    public static int glCreateProgram(){return op(5,0,0,0,0,0,0);}
    public static void glAttachShader(int p,int s){op(6,p,s,0,0,0,0);}
    public static void glLinkProgram(int p){op(7,p,0,0,0,0,0);
        if(glGetProgrami(p,0x8b82)==0)KHRDebug.emit(0x8248,0x824c,p,0x9146,KHRDebug.label(0x82e2,p)+" "+glGetProgramInfoLog(p,2048));}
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
    public static int glGetError(){int error=op(15,0,0,0,0,0,0);
        if(error!=0)KHRDebug.emit(0x8246,0x824c,error,0x9146,"WebGL error 0x"+Integer.toHexString(error));return error;}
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

    private static native double feature(int op,int a,int b,int c,int d);
    private static native String info(int kind,int handle,int max);
    private static native void download(int target,int offset,byte[] dest,int size);
    private static native void clearValues(int key,int index,float a,float b,float c,float d);
    public static int bound(int key){return (int)feature(1,key,0,0,0);}
    public static void glClearBufferfv(int key,int index,float[] v){
        if(v.length==0)throw new IllegalArgumentException();
        clearValues(key,index,v[0],v.length>1?v[1]:0,v.length>2?v[2]:0,v.length>3?v[3]:0);
    }
    public static float glGetFloat(int key){return (float)feature(2,key,0,0,0);}
    public static long glGetInteger64(int key){return (long)feature(2,key,0,0,0);}
    public static String glGetString(int key){return info(1,key,0);}
    public static String glGetProgramInfoLog(int p,int max){return info(2,p,max);}
    public static String glGetShaderInfoLog(int p,int max){return info(3,p,max);}
    public static long glFenceSync(int cond,int flags){return (int)feature(3,cond,flags,0,0);}
    public static void glDeleteSync(long id){feature(4,(int)id,0,0,0);}
    public static int glClientWaitSync(long id,int flags,long timeout){return (int)feature(5,(int)id,flags,(int)Math.min(Integer.MAX_VALUE,timeout),0);}
    public static void glGenQueries(int[] ids){for(int i=0;i<ids.length;i++)ids[i]=(int)feature(6,0,0,0,0);}
    public static void glDeleteQueries(int[] ids){for(int id:ids)feature(7,id,0,0,0);}
    public static int glGetQueryObjecti(int id,int key){return (int)feature(8,id,key,0,0);}
    public static long glGetQueryObjectui64(int id,int key){return (long)feature(8,id,key,0,0);}
    public static void glQueryCounter(int id,int key){feature(9,id,key,0,0);}
    private record Range(int offset,int flags,long address,int size){}
    private static final java.util.Map<Integer,Range> ranges=new java.util.HashMap<>();
    private static int buffer(int target){
        int key=switch(target){
            case 0x8892->0x8894;case 0x8893->0x8895;case 0x8f36,0x8f37->target;
            case 0x88eb->0x88ed;case 0x88ec->0x88ef;case 0x8a11->0x8a28;
            default->throw new UnsupportedOperationException("buffer target");
        };
        int id=bound(key);if(id==0)throw new IllegalStateException("buffer not bound");return id;
    }
    public static long nglMapBufferRange(int target,long offset,long length,int access){
        int id=buffer(target),size=Math.toIntExact(length),start=Math.toIntExact(offset);
        if(start<0||size<=0||ranges.containsKey(id)||(access&3)==0)throw new IllegalArgumentException("map range");
        if((access&0xc0)!=0)throw new UnsupportedOperationException("persistent mapping");
        long address=org.lwjgl.system.MemoryUtil.nmemAlloc(size);
        try{
            if((access&1)!=0){
                byte[] data=new byte[size];download(target,start,data,size);
                org.lwjgl.system.MemoryUtil.memByteBuffer(address,size).put(data);
            }
            ranges.put(id,new Range(start,access,address,size));return address;
        }catch(Throwable e){org.lwjgl.system.MemoryUtil.nmemFree(address);throw e;}
    }
    public static ByteBuffer glMapBufferRange(int target,long offset,long length,int access){
        return org.lwjgl.system.MemoryUtil.memByteBuffer(nglMapBufferRange(target,offset,length,access),Math.toIntExact(length));
    }
    public static void glFlushMappedBufferRange(int target,long offset,long length){
        Range r=ranges.get(buffer(target));
        if(r==null||(r.flags&2)==0||offset<0||length<0||offset>r.size-length)throw new IllegalArgumentException("flush range");
        glBufferSubData(target,r.offset+offset,org.lwjgl.system.MemoryUtil.memByteBuffer(r.address+offset,(int)length));
    }
    public static boolean glUnmapBuffer(int target){
        int id=buffer(target);Range r=ranges.get(id);if(r==null)return false;
        try{if((r.flags&0x12)==2)glFlushMappedBufferRange(target,0,r.size);return true;}
        finally{ranges.remove(id);org.lwjgl.system.MemoryUtil.nmemFree(r.address);}
    }
    public static void nglShaderSource(int shader,int count,long strings,long lengths){
        var text=new StringBuilder();
        for(int i=0;i<count;i++){
            long addr=org.lwjgl.system.MemoryUtil.memGetAddress(strings+i*8L);
            int n=lengths==0?-1:org.lwjgl.system.MemoryUtil.memGetInt(lengths+i*4L);
            text.append(n<0?org.lwjgl.system.MemoryUtil.memUTF8(addr):java.nio.charset.StandardCharsets.UTF_8.decode(org.lwjgl.system.MemoryUtil.memByteBuffer(addr,n)).toString());
        }
        glShaderSource(shader,text);
    }
    public static void nglMultiDrawArrays(int mode,long offsets,long counts,int n){
        for(int i=0;i<n;i++)glDrawArrays(mode,org.lwjgl.system.MemoryUtil.memGetInt(offsets+i*4L),org.lwjgl.system.MemoryUtil.memGetInt(counts+i*4L));
    }
    public static void nglMultiDrawElementsBaseVertex(int mode,long counts,int type,long indices,int n,long bases){
        for(int i=0;i<n;i++)glDrawElementsInstancedBaseVertex(mode,org.lwjgl.system.MemoryUtil.memGetInt(counts+i*4L),type,
            org.lwjgl.system.MemoryUtil.memGetAddress(indices+i*8L),1,org.lwjgl.system.MemoryUtil.memGetInt(bases+i*4L));
    }


    private static native void pixels(int x,int y,int w,int h,int fmt,int type,byte[] dest,int n);
    public static void glReadPixels(int x,int y,int w,int h,int format,int type,long addr){
        if(type!=0x1401||format!=0x1908)throw new UnsupportedOperationException("RGBA8 readback only");
        int n=Math.multiplyExact(Math.multiplyExact(w,h),4);
        byte[] dest=new byte[n];pixels(x,y,w,h,format,type,dest,n);
        org.lwjgl.system.MemoryUtil.memByteBuffer(addr,n).put(dest);
    }
    public static void glTexSubImage2D(int target,int level,int x,int y,int w,int h,int format,int type,long addr){
        if(type!=0x1401||format!=0x1908)throw new UnsupportedOperationException("RGBA8 upload only");
        int n=Math.multiplyExact(Math.multiplyExact(w,h),4);
        glTexSubImage2D(target,level,x,y,w,h,format,type,org.lwjgl.system.MemoryUtil.memByteBuffer(addr,n));
    }

    static native int raster(int op,int a,int b,int c);
    public static int glGetTexLevelParameteri(int target,int level,int pname){return raster(2,target,level,pname);}
    public static void glPolygonMode(int face,int mode){raster(3,face,mode,0);}
    public static void glTexBuffer(int target,int format,int buffer){raster(4,target,format,buffer);}
}
