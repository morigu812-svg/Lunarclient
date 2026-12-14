package org.lwjgl.openal;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

// Web Audio handles are independent of the JVM. Static PCM and queued buffers.
public final class AL10 {
    public static void alSourceQueueBuffers(int id,int[] buffers){
        for(int buffer:buffers)control(id,7,buffer);
    }
    public static void alSourceUnqueueBuffers(int id,int[] out){
        if(query(id,0x1016)<out.length)throw new IllegalStateException("unprocessed buffers");
        for(int i=0;i<out.length;i++)out[i]=query(id,-1);
    }
    private static int next=1;
    private static native void vector(int id,int key,float x,float y,float z);
    public static void alSourcefv(int id,int key,float[] v){vector(id,key,v[0],v[1],v[2]);}
    public static void alSource3f(int id,int key,float x,float y,float z){vector(id,key,x,y,z);}
    public static void alListener3f(int key,float x,float y,float z){vector(0,key,x,y,z);}
    public static void alListenerfv(int key,float[] v){
        if(key==0x100f){
            vector(0,key,v[0],v[1],v[2]);
            vector(0,-key,v[3],v[4],v[5]);
        }else vector(0,key,v[0],v[1],v[2]);
    }
    private static native void control(int src,int key,float value);
    private static native int query(int src,int key);
    private static native void upload(int id,float[] pcm,int frames,int channels,int rate);
    public static void alGenSources(int[] ids){for(int i=0;i<ids.length;i++){ids[i]=next++;control(ids[i],1,0);}}
    public static void alGenBuffers(int[] ids){for(int i=0;i<ids.length;i++)ids[i]=next++;}
    public static void alDeleteBuffers(int[] ids){for(int id:ids)control(id,2,0);}
    public static void alDeleteSources(int[] ids){for(int id:ids)control(id,3,0);}
    public static void alSourcePlay(int id){control(id,4,0);}
    public static void alSourcePause(int id){control(id,5,0);}
    public static void alSourceStop(int id){control(id,6,0);}
    public static int alGetSourcei(int id,int key){return query(id,key);}
    public static void alSourcei(int id,int key,int value){control(id,key,value);}
    public static void alSourcef(int id,int key,float value){control(id,key,value);}
    public static int alGetError(){return query(0,0);}
    public static void alBufferData(int id,int format,ByteBuffer data,int rate){
        if(format<0x1100||format>0x1103)throw new IllegalArgumentException("PCM format");
        ByteBuffer input=data.duplicate().order(ByteOrder.LITTLE_ENDIAN);
        int bytes=1+(format&1),channels=format<0x1102?1:2;
        if(input.remaining()%(bytes*channels)!=0)throw new IllegalArgumentException("PCM frame");
        float[] samples=new float[input.remaining()/bytes];
        for(int i=0;i<samples.length;i++)
            samples[i]=bytes==2?input.getShort()/32768f:((input.get()&255)-128)/128f;
        upload(id,samples,samples.length/channels,channels,rate);
    }

    public static void alEnable(int key){control(0,8,key);}

}
