package org.lwjgl.openal;
import java.util.*;
import org.lwjgl.system.MemoryUtil;
public final class SOFTSystemEvents {
    private static SOFTSystemEventProcI callback;
    private static long user;
    private static final Set<Integer> enabled=new HashSet<>();
    private static native int events(int action);
    public static int alcEventIsSupportedSOFT(int event,int type){
        return type==6612&&event>=6614&&event<=6616&&events(0)!=0?6617:6618;
    }
    public static boolean alcEventControlSOFT(int[] types,boolean turnOn){
        for(int key:types)if(alcEventIsSupportedSOFT(key,6612)!=6617)return false;
        for(int key:types)if(turnOn)enabled.add(key);else enabled.remove(key);
        events(callback!=null&&!enabled.isEmpty()?1:2);
        return true;
    }
    public static void alcEventCallbackSOFT(SOFTSystemEventProcI listener,long userdata){
        callback=listener;user=userdata;events(listener!=null&&!enabled.isEmpty()?1:2);
    }
    public static void pump(){
        if(callback==null||enabled.isEmpty())return;
        for(int i=0;i<32&&callback!=null;i++){
            int e=events(3);if(e==0)return;if(!enabled.contains(e))continue;
            String text=switch(e){case 6615->"Audio output added";case 6616->"Audio output removed";default->"Default audio output changed";};
            var bytes=MemoryUtil.memUTF8(text);
            int n=bytes.remaining();long p=MemoryUtil.nmemAlloc(n);
            try{MemoryUtil.memByteBuffer(p,n).put(bytes);callback.invoke(e,6612,0,n-1,p,user);}
            finally{MemoryUtil.nmemFree(p);}
        }
    }
}
