package org.lwjgl.opengl;
import java.nio.*;
import static org.lwjgl.opengl.GL33C.*;
public final class ARBBufferStorage {
    public static void glBufferStorage(int target,long size,int flags){check(flags);glBufferData(target,size,(flags&0x100)!=0?0x88e8:0x88e4);}
    public static void glBufferStorage(int target,ByteBuffer data,int flags){check(flags);glBufferData(target,data,(flags&0x100)!=0?0x88e8:0x88e4);}
    static void check(int flags){if((flags&0xc0)!=0)throw new UnsupportedOperationException("persistent storage");}
}
