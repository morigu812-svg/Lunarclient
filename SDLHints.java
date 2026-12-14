package org.lwjgl.sdl;
public final class SDLHints {
    private static native int hint(String key,String value);
    public static boolean SDL_SetHint(CharSequence key,CharSequence value){
        if(key==null)return false;
        int result=hint(key.toString(),value==null?"":value.toString());
        if(result==0)SDLError.error="Unsupported SDL browser hint: "+key;
        return result!=0;
    }
}
