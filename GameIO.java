package kazu;
import java.nio.*;
import static org.lwjgl.openal.ALC10.*;
import javax.sound.sampled.AudioFormat;
import com.mojang.blaze3d.vertex.*;
import com.mojang.blaze3d.audio.*;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;

public final class GameIO {
    private static native void submit(byte[] vertices,int count,int indices,int stride,boolean quads);
    public static void draw(MeshData mesh,VertexFormat format){
        var state=mesh.drawState();
        boolean quads=state.primitiveTopology()==PrimitiveTopology.QUADS;
        if(!quads&&state.primitiveTopology()!=PrimitiveTopology.TRIANGLES)
            throw new UnsupportedOperationException("topology");
        if(!format.equals(DefaultVertexFormat.POSITION_COLOR)||mesh.indexBuffer()!=null)
            throw new UnsupportedOperationException("vertex layout");
        ByteBuffer buffer=mesh.vertexBuffer();
        int length=Math.multiplyExact(format.getVertexSize(),state.vertexCount());
        if(buffer.remaining()!=length)throw new IllegalArgumentException("mesh size");
        if(useGL){
            try{
                int hits=CanvasVK.draw(buffer.duplicate(),state.vertexCount(),state.indexCount(),quads);
                Boot.report("vk","SPIR-V → WGSL · "+hits+" / 768 px",1);
                Boot.report("gpu","WebGPU · 直接・間接描画 · "+state.vertexCount()+" 頂点",1);
            }catch(Throwable e){
                Boot.report("vk",Boot.cause(e),-1);
                CanvasGL.draw(buffer,state.vertexCount(),state.indexCount(),quads);
            }
            return;
        }
        byte[] bytes=new byte[length];
        buffer.get(bytes);
        submit(bytes,state.vertexCount(),state.indexCount(),format.getVertexSize(),quads);
    }
    private static boolean useGL;
    public static void render(float[] bars,boolean gl){
        useGL=gl;
        VertexFormat format=DefaultVertexFormat.POSITION_COLOR;
        try(var slab=new ByteBufferBuilder(8192)){
            BufferBuilder b=new BufferBuilder(slab,PrimitiveTopology.QUADS,format);
            for(int i=0;i<bars.length;i+=12){
                for(int j:new int[]{0,2,10,4}){
                    float x=bars[i+j];
                    b.addVertex(x,bars[i+j+1],0.5f).setColor(90,(int)(190+50*x),(int)(215-35*x),255);
                }
            }
            try(MeshData mesh=b.buildOrThrow()){draw(mesh,format);}
        }
    }
    private static int sourceId(Channel c) throws Exception {
        var field=Channel.class.getDeclaredField("source");
        field.setAccessible(true);
        return field.getInt(c);
    }
    public static void play(float[] samples,int rate) throws Exception {
        long device=alcOpenDevice((CharSequence)null);
        if(device==0)throw new IllegalStateException("Web Audio unavailable");
        long context=alcCreateContext(device,(IntBuffer)null);
        try{
            if(context==0||!alcMakeContextCurrent(context))throw new IllegalStateException("Web Audio context");
            org.lwjgl.openal.AL.createCapabilities(org.lwjgl.openal.ALC.createCapabilities(device));
            playBuffer(samples,rate);
        }finally{
            if(context!=0)alcDestroyContext(context);
            alcCloseDevice(device);
        }
    }
    static void playBuffer(float[] samples,int rate) throws Exception {
        var create=Channel.class.getDeclaredMethod("create");
        create.setAccessible(true);
        var channel=(Channel)create.invoke(null);
        ByteBuffer data=ByteBuffer.allocate(samples.length*2).order(ByteOrder.LITTLE_ENDIAN);
        for(float f:samples)data.putShort((short)Math.round(f*32767));
        data.flip();
        var sound=new SoundBuffer(data,new AudioFormat(rate,16,1,true,false));
        try {
            channel.attachStaticBuffer(sound);
            channel.setVolume(0.5f);
            channel.setPitch(1f);
            channel.setRelative(true);
            org.lwjgl.openal.AL10.alSourcefv(sourceId(channel),0x1004,new float[]{0f,0f,-1f});
            channel.setLooping(false);
            channel.play();
            if(!channel.playing())throw new IllegalStateException("source inactive");
        } finally {
            channel.destroy();
            sound.discardAlBuffer();
        }
    }
}


