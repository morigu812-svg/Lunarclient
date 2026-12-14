package org.lwjgl.sdl;
public final class SDLMessageBox {
    private static native int show(String title,String message);
    public static boolean SDL_ShowSimpleMessageBox(int flags,CharSequence title,CharSequence msg,long window){
        return show(title.toString(),msg.toString())!=0;
    }

    private static native int choose(int flags,String title,String body,String choices);
    public static boolean SDL_ShowMessageBox(SDL_MessageBoxData data,java.nio.IntBuffer result){
        if(data==null||data.choices==null||data.choices.entries.length==0)return false;
        java.util.StringJoiner labels=new java.util.StringJoiner("\u001f");
        for(var choice:data.choices.entries)labels.add(choice.label.replace((char)31,' '));
        int i=choose(data.mode,data.caption,data.body,labels.toString());
        if(i< -1||i>=data.choices.entries.length)return false;
        if(result!=null)result.put(result.position(),i==-1?-1:data.choices.entries[i].id);
        return true;
    }
}
