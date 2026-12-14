package kazu;
import java.nio.*;
import static org.lwjgl.opengl.ARBDirectStateAccess.*;
import static org.lwjgl.sdl.SDLVideo.*;
import static org.lwjgl.opengl.GL33C.*;

final class CanvasGL {
    private static int shader(int type,String text){
        int s=glCreateShader(type);
        glShaderSource(s,"#version 300 es\nprecision highp float;\n"+text);
        glCompileShader(s);
        if(glGetShaderi(s,0x8b81)==0)throw new IllegalStateException("GLSL ES");
        return s;
    }
    private static int coverage(){
        try(var frame=org.lwjgl.system.MemoryStack.stackPush()){
            long p=frame.ncalloc(4,768,4);
            glReadPixels(0,50,768,1,0x1908,0x1401,p);
            int result=0;
            for(int i=0;i<768;i++)if((org.lwjgl.system.MemoryUtil.memGetByte(p+i*4+1)&255)>100)result++;
            return result;
        }
    }
    static void draw(ByteBuffer vertices,int count,int indices,boolean quads){
        if(!org.lwjgl.sdl.SDLInit.SDL_Init(0x4020))throw new IllegalStateException("SDL initialization");
        if(!SDL_GL_LoadLibrary(null))throw new IllegalStateException("WebGL library");
        var modes=SDL_GetFullscreenDisplayModes(1);
        try{
            if(modes==null||org.lwjgl.sdl.SDL_DisplayMode.create(modes.get(0)).w()<=0)throw new IllegalStateException("display mode");
        }finally{org.lwjgl.sdl.SDLStdinc.SDL_free(modes);}
        long win=SDL_CreateWindow("Java 26.4 · MeshData",768,100,2L);
        if(win==0)throw new IllegalStateException("SDL canvas");
        try {
            if(SDL_GL_CreateContext(win)==0)throw new IllegalStateException("WebGL 2");
            if(!SDL_GL_MakeCurrent(win,SDL_GL_GetCurrentContext()))throw new IllegalStateException("GL context");
            IntBuffer w=IntBuffer.allocate(1),h=IntBuffer.allocate(1);
            if(!SDL_GetWindowSizeInPixels(win,w,h))throw new IllegalStateException("SDL size");
            org.lwjgl.opengl.GL.create(org.lwjgl.sdl.SDLVideo::SDL_GL_GetProcAddress);
            org.lwjgl.opengl.GL.createCapabilities();
            org.lwjgl.opengl.KHRDebug.glPushDebugGroup(0x824a,1,"MeshData");
            org.lwjgl.opengl.ARBClipControl.glClipControl(0x8ca1,0x935e);
            glPolygonMode(0x408,0x1b02);
            int vao=glGenVertexArrays();glBindVertexArray(vao);
            glViewport(0,0,w.get(0),h.get(0));
            glEnable(0x0c11);glScissor(0,0,w.get(0),h.get(0));glClearDepth(1);
            int target=glCreateFramebuffers(),color=glGenTextures();
            glBindTexture(0x0de1,color);
            glTexImage2D(0x0de1,0,0x8058,w.get(0),h.get(0),0,0x1908,0x1401,null);
            if(glGetTexLevelParameteri(0x0de1,0,4096)!=w.get(0))throw new IllegalStateException("texture width");
            glBindFramebuffer(0x8d40,target);
            glNamedFramebufferTexture(target,0x8ce0,color,0);
            glDrawBuffers(new int[]{0x8ce0});
            glClearBufferfv(0x1800,0,new float[]{.05f,.09f,.16f,1f});
            int vs=shader(0x8b31,"layout(location=0) in vec3 p; layout(location=1) in vec4 tint; out vec4 col; void main(){gl_Position=vec4(p,1.);col=tint;}");
            int fs=shader(0x8b30,"in vec4 col; out vec4 outCol; void main(){outCol=col;}");
            int program=glCreateProgram();
            glAttachShader(program,vs);glAttachShader(program,fs);
            glLinkProgram(program);
            if(glGetProgrami(program,0x8b82)==0)throw new IllegalStateException("GL program");
            glUseProgram(program);
            int vbo=glCreateBuffers();
            glBindBuffer(0x8892,vbo);
            glNamedBufferData(vbo,(long)vertices.remaining(),0x88e4);
            glMapNamedBufferRange(vbo,0,vertices.remaining(),2).put(vertices.duplicate());
            if(!glUnmapNamedBuffer(vbo))throw new IllegalStateException("GL upload");
            glEnableVertexAttribArray(0);glEnableVertexAttribArray(1);
            glVertexAttribPointer(0,3,0x1406,false,16,0);
            glVertexAttribPointer(1,4,0x1401,true,16,12);
            if(quads){
                if(count%4!=0||indices!=count/4*6)throw new IllegalArgumentException("quads");
                ByteBuffer ix=ByteBuffer.allocate(indices*4).order(ByteOrder.LITTLE_ENDIAN);
                for(int i=0;i<count;i+=4)ix.putInt(i).putInt(i+1).putInt(i+2).putInt(i+2).putInt(i+3).putInt(i);
                int ibo=glGenBuffers();glBindBuffer(0x8893,ibo);
                glBufferData(0x8893,ix.flip(),0x88e4);
                int indirect=glGenBuffers();
                glBindBuffer(0x8f3f,indirect);
                int half=indices/2;
                ByteBuffer cmds=ByteBuffer.allocate(40).order(ByteOrder.LITTLE_ENDIAN);
                cmds.putInt(half).putInt(1).putInt(0).putInt(0).putInt(0);
                cmds.putInt(indices-half).putInt(1).putInt(half).putInt(0).putInt(0);
                glBufferData(0x8f3f,cmds.flip(),0x88e4);
                org.lwjgl.opengl.ARBMultiDrawIndirect.glMultiDrawElementsIndirect(4,0x1405,0,2,20);
                glDeleteBuffers(indirect);
                glDeleteBuffers(ibo);
            }else glDrawArrays(4,0,count);
            glBindFramebuffer(0x8ca9,0);
            glBlitFramebuffer(0,0,w.get(0),h.get(0),0,0,w.get(0),h.get(0),0x4000,0x2600);
            glBindFramebuffer(0x8d40,0);
            glDeleteFramebuffers(target);glDeleteTextures(color);
            glBindVertexArray(0);glDeleteVertexArrays(vao);
            if(!SDL_GL_SwapWindow(win)||glGetError()!=0)throw new IllegalStateException("GL draw");
            int pixels=coverage();
            if(pixels<w.get(0)*.45||pixels>w.get(0)*.9)throw new IllegalStateException("GL readback: "+pixels);
            glDeleteBuffers(vbo);glUseProgram(0);glDeleteProgram(program);glDeleteShader(vs);glDeleteShader(fs);
            org.lwjgl.opengl.KHRDebug.glPopDebugGroup();
            Boot.report("gpu","WebGL 2 · 間接描画 · "+count+" 頂点",1);
        }finally{org.lwjgl.opengl.GL.destroy();SDL_DestroyWindow(win);org.lwjgl.sdl.SDLInit.SDL_Quit();}
    }
}
