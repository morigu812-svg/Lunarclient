package org.lwjgl.sdl;
public final class SDL_Event {
    final double[] values=new double[4];
    int code;
    String text;
    public static SDL_Event malloc(){return new SDL_Event();}
    public void close(){code=0;text=null;}
    public int type(){return code;}
    public SDL_MouseMotionEvent motion(){return new SDL_MouseMotionEvent(this);}
    public SDL_MouseButtonEvent button(){return new SDL_MouseButtonEvent(this);}
    public SDL_MouseWheelEvent wheel(){return new SDL_MouseWheelEvent(this);}
    public SDL_KeyboardEvent key(){return new SDL_KeyboardEvent(this);}
    public SDL_WindowEvent window(){return new SDL_WindowEvent(this);}
    public SDL_TextInputEvent text(){return new SDL_TextInputEvent(this);}
    public SDL_TextEditingEvent edit(){return new SDL_TextEditingEvent(this);}

    public SDL_DisplayEvent display(){return new SDL_DisplayEvent();}
    public SDL_DropEvent drop(){return new SDL_DropEvent(text);}
}
