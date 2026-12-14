package org.lwjgl.openal;
import java.nio.*;

public final class ALC10 {
    static final String NAME="Web Audio";
    private static long serial,device,context;
    static long current;
    private static int error,rate;
    private static native int engine(int op);
    private static final int[] attributes={0x1007,0,0x1010,128,0x1011,16,0};
    static boolean valid(long d){return d!=0&&d==device;}
    public static long alcOpenDevice(CharSequence name){
        if(device!=0||name!=null&&!name.isEmpty()&&!NAME.contentEquals(name))return 0;
        rate=engine(0);if(rate<=0){error=0xa001;return 0;}
        attributes[1]=rate;return device=++serial;
    }
    public static boolean alcCloseDevice(long d){
        if(!valid(d)||context!=0){error=0xa001;return false;}
        device=0;engine(2);return true;
    }
    public static long alcCreateContext(long d,IntBuffer attrs){
        if(!valid(d)||context!=0){error=0xa002;return 0;}
        if(attrs!=null)for(int i=attrs.position();i<attrs.limit()&&attrs.get(i)!=0;i+=2){
            if(i+1>=attrs.limit()){error=0xa004;return 0;}
            int key=attrs.get(i);
            if(key!=0x1007&&key!=0x1010&&key!=0x1011&&key!=0x1008&&key!=0x1009){error=0xa003;return 0;}
        }
        return context=++serial;
    }
    public static boolean alcMakeContextCurrent(long c){
        if(c!=0&&c!=context){error=0xa002;return false;}
        if(engine(c==0?3:1)==0)return false;current=c;return true;
    }
    public static void alcDestroyContext(long c){
        if(c==0||c!=context){error=0xa002;return;}
        if(current==c)alcMakeContextCurrent(0);
        context=0;engine(4);
    }
    public static int alcGetError(long d){int n=error;error=0;return n;}
    public static int alcGetInteger(long d,int key){
        if(d!=0&&!valid(d)){error=0xa001;return 0;}
        return switch(key){
            case 0x1000,0x1001->1;case 0x1002->attributes.length;
            case 0x1007->rate;case 0x1010->128;case 0x1011->16;case 0x313->valid(d)?1:0;
            default->{error=0xa003;yield 0;}
        };
    }
    public static void alcGetIntegerv(long d,int key,IntBuffer out){
        if(key==0x1003){if(!valid(d)||out.remaining()<attributes.length){error=0xa004;return;}out.duplicate().put(attributes);}
        else out.put(out.position(),alcGetInteger(d,key));
    }
    public static boolean alcIsExtensionPresent(long d,CharSequence key){
        if("ALC_SOFT_system_events".contentEquals(key))return SOFTSystemEvents.alcEventIsSupportedSOFT(6614,6612)==6617;
        return (d==0||valid(d))&&("ALC_ENUMERATION_EXT".contentEquals(key)||"ALC_ENUMERATE_ALL_EXT".contentEquals(key));
    }
    public static String alcGetString(long d,int key){
        if(d!=0&&!valid(d)){error=0xa001;return null;}
        return switch(key){
            case 0x1004,0x1005,0x1012,0x1013->NAME;
            case 0x1006->"ALC_ENUMERATION_EXT ALC_ENUMERATE_ALL_EXT";
            case 0xa001->"Invalid device";case 0xa002->"Invalid context";case 0xa003->"Invalid enum";case 0xa004->"Invalid value";
            default->{error=0xa003;yield null;}
        };
    }
}
