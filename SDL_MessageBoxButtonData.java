package org.lwjgl.sdl;
import org.lwjgl.system.*;
import java.nio.ByteBuffer;
public final class SDL_MessageBoxButtonData extends Struct {
    int id;
    String label="";
    private SDL_MessageBoxButtonData(long p){super(p,16);}
    public SDL_MessageBoxButtonData buttonID(int n){id=n;MemoryUtil.memPutInt(address()+4,n);return this;}
    public SDL_MessageBoxButtonData text(ByteBuffer s){label=SDLClipboard.decode(s);return this;}
    public static Buffer calloc(int n,MemoryStack stack){return new Buffer(stack.ncalloc(8,n,16),n);}
    public static final class Buffer {
        final SDL_MessageBoxButtonData[] entries;
        Buffer(long p,int n){
            entries=new SDL_MessageBoxButtonData[n];for(int i=0;i<n;i++)entries[i]=new SDL_MessageBoxButtonData(p+16L*i);
        }
        public Struct get(int index){return entries[index];}
    }
}
