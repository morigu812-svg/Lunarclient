package org.lwjgl.opengl;
public final class ARBDrawIndirect {
    private static native void execute(int mode,int type,int offset,int count,int stride);
    static void run(int mode,int type,long offset,int count,int stride){
        int width=type==0?16:20;
        if(count<0||offset<0||(offset&3)!=0||stride<0||(stride&3)!=0)throw new IllegalArgumentException("indirect range");
        if(count!=0)execute(mode,type,Math.toIntExact(offset),count,stride==0?width:stride);
    }
    public static void glDrawArraysIndirect(int mode,long offset){run(mode,0,offset,1,0);}
    public static void glDrawElementsIndirect(int mode,int type,long offset){run(mode,type,offset,1,0);}
}
