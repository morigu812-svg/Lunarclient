package org.lwjgl.sdl;
import org.lwjgl.system.*;
import java.nio.ByteBuffer;
public final class SDL_MessageBoxData extends Struct {
    int mode;
    String caption="",body="";
    SDL_MessageBoxButtonData.Buffer choices;
    private SDL_MessageBoxData(long p){super(p,56);}
    public static SDL_MessageBoxData calloc(MemoryStack stack){return new SDL_MessageBoxData(stack.ncalloc(8,1,56));}
    public SDL_MessageBoxData title(ByteBuffer s){caption=SDLClipboard.decode(s);return this;}
    public SDL_MessageBoxData message(ByteBuffer s){body=SDLClipboard.decode(s);return this;}
    public SDL_MessageBoxData flags(int flags){mode=flags;MemoryUtil.memPutInt(address(),flags);return this;}
    public SDL_MessageBoxData buttons(SDL_MessageBoxButtonData.Buffer b){choices=b;return this;}
}
