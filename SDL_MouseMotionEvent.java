package org.lwjgl.sdl;
public final class SDL_MouseMotionEvent {
    private final SDL_Event data;
    SDL_MouseMotionEvent(SDL_Event event){data=event;}
    public float x(){return (float)data.values[0];}
    public float y(){return (float)data.values[1];}
    public float xrel(){return (float)data.values[2];}
    public float yrel(){return (float)data.values[3];}
}
