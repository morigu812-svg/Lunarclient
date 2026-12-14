package org.lwjgl.sdl;
public final class SDL_WindowEvent {
    private final SDL_Event data;
    SDL_WindowEvent(SDL_Event event){data=event;}
    public int data1(){return (int)data.values[0];}
    public int data2(){return (int)data.values[1];}
}
