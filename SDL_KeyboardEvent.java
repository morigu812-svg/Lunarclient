package org.lwjgl.sdl;
public final class SDL_KeyboardEvent {
    private final SDL_Event data;
    SDL_KeyboardEvent(SDL_Event event){data=event;}
    public int key(){return (int)data.values[0];}
    public int scancode(){return (int)data.values[1];}
    public short mod(){return (short)data.values[2];}
    public boolean repeat(){return data.values[3]!=0;}
    public int type(){return data.type();}
}
