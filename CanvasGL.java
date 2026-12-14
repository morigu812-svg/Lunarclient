package kazu;
import java.nio.*;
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
    private static native int coverage();
    static void draw(ByteBuffer vertices,int count,int indices,boolean quads){
        long win=SDL_CreateWindow("Java 26.4 · MeshData",768,100,2L);
        if(win==0)throw new IllegalStateException("SDL canvas");
        try {
            if(SDL_GL_CreateContext(win)==0)throw new IllegalStateException("WebGL 2");
            IntBuffer w=IntBuffer.allocate(1),h=IntBuffer.allocate(1);
            if(!SDL_GetWindowSizeInPixels(win,w,h))throw new IllegalStateException("SDL size");
            glViewport(0,0,w.get(0),h.get(0));
            glClearColor(.05f,.09f,.16f,1f);
            glClear(0x4000);
            int vs=shader(0x8b31,"layout(location=0) in vec3 p; layout(location=1) in vec4 tint; out vec4 col; void main(){gl_Position=vec4(p,1.);col=tint;}");
            int fs=shader(0x8b30,"in vec4 col; out vec4 outCol; void main(){outCol=col;}");
            int program=glCreateProgram();
            glAttachShader(program,vs);glAttachShader(program,fs);
            glLinkProgram(program);
            if(glGetProgrami(program,0x8b82)==0)throw new IllegalStateException("GL program");
            glUseProgram(program);
            int vbo=glGenBuffers();
            glBindBuffer(0x8892,vbo);
            glBufferData(0x8892,vertices,0x88e4);
            glEnableVertexAttribArray(0);glEnableVertexAttribArray(1);
            glVertexAttribPointer(0,3,0x1406,false,16,0);
            glVertexAttribPointer(1,4,0x1401,true,16,12);
            if(quads){
                if(count%4!=0||indices!=count/4*6)throw new IllegalArgumentException("quads");
                ByteBuffer ix=ByteBuffer.allocate(indices*4).order(ByteOrder.LITTLE_ENDIAN);
                for(int i=0;i<count;i+=4)ix.putInt(i).putInt(i+1).putInt(i+2).putInt(i+2).putInt(i+3).putInt(i);
                int ibo=glGenBuffers();glBindBuffer(0x8893,ibo);
                glBufferData(0x8893,ix.flip(),0x88e4);
                glDrawElements(4,indices,0x1405,0);
                glDeleteBuffers(ibo);
            }else glDrawArrays(4,0,count);
            if(!SDL_GL_SwapWindow(win)||glGetError()!=0)throw new IllegalStateException("GL draw");
            int pixels=coverage();
            if(pixels<w.get(0)*.45||pixels>w.get(0)*.9)throw new IllegalStateException("GL readback: "+pixels);
            glDeleteBuffers(vbo);glUseProgram(0);glDeleteProgram(program);glDeleteShader(vs);glDeleteShader(fs);
            Boot.report("gpu","SDL → WebGL 2 · "+count+" 頂点",1);
        }finally{SDL_DestroyWindow(win);}
    }
}
