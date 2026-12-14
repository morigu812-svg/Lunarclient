package org.lwjgl.sdl;
public final class SDL_MouseWheelEvent {
    private final SDL_Event data;
    SDL_MouseWheelEvent(SDL_Event event){data=event;}
    public float x(){return (float)data.values[0];}
    public float y(){return (float)data.values[1];}
}
