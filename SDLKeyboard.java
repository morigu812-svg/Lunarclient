package org.lwjgl.sdl;
public final class SDLKeyboard {
    private static native int state(int key);
    public static short SDL_GetModState(){return (short)state(-1);}
    public static java.nio.ByteBuffer SDL_GetKeyboardState(){
        var buf=java.nio.ByteBuffer.allocate(512);
        for(int i=state(-2);i>0;i=state(-2-i))buf.put(i,(byte)1);
        return buf;
    }

    public static int SDL_GetKeyFromScancode(int scan,short mods,boolean event){
        boolean shift=(mods&3)!=0;
        if(scan>=4&&scan<=29)return (shift^((mods&0x2000)!=0)?65:97)+scan-4;
        if(scan>=30&&scan<=39)return (shift?"!@#$%^&*()":"1234567890").charAt(scan-30);
        return switch(scan){case 40->13;case 41->27;case 42->8;case 43->9;case 44->32;case 0->0;default->0x40000000|scan;};
    }
    public static String SDL_GetKeyName(int key){
        if(key>32&&key<=126)return String.valueOf(Character.toUpperCase((char)key));
        return switch(key){case 13->"Return";case 27->"Escape";case 8->"Backspace";case 9->"Tab";case 32->"Space";
            case 0x4000004f->"Right";case 0x40000050->"Left";case 0x40000051->"Down";case 0x40000052->"Up";default->"";};
    }
    private static native int edit(int mode,int x,int y,int w,int h,int caret);
    private static boolean valid(long w){return w!=0&&w==SDLVideo.current();}
    public static boolean SDL_StartTextInput(long w){return valid(w)&&edit(1,0,0,0,0,0)!=0;}
    public static boolean SDL_StopTextInput(long w){return valid(w)&&edit(2,0,0,0,0,0)!=0;}
    public static boolean SDL_ClearComposition(long w){return valid(w)&&edit(3,0,0,0,0,0)!=0;}
    public static boolean SDL_SetTextInputArea(long w,SDL_Rect.Buffer area,int caret){
        if(!valid(w))return false;
        if(area==null)return edit(4,0,0,0,0,0)!=0;
        java.nio.IntBuffer d=area.data;
        return edit(4,d.get(0),d.get(1),d.get(2),d.get(3),caret)!=0;
    }
}
