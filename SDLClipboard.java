package org.lwjgl.sdl;
import java.nio.*;
public final class SDLClipboard {
    private static native String read();
    private static native boolean write(String text);
    public static String SDL_GetClipboardText(){
        String s=read();if(s==null){SDLError.error="Clipboard permission required";return "";}return s;
    }
    public static boolean SDL_SetClipboardText(ByteBuffer text){
        boolean ok=write(decode(text));if(!ok)SDLError.error="Clipboard permission required";return ok;
    }
    static String decode(ByteBuffer data){
        if(data==null)return "";
        var b=data.duplicate();
        for(int i=b.position();i<b.limit();i++)if(b.get(i)==0){b.limit(i);break;}
        return java.nio.charset.StandardCharsets.UTF_8.decode(b).toString();
    }
}
