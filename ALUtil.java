package org.lwjgl.openal;

public final class ALUtil {
    public static java.util.List<String> getStringList(long d,int key){
        String v=ALC10.alcGetString(d,key);return v==null?java.util.List.of():java.util.List.of(v);
    }
}
