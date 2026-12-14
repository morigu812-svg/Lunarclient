package org.lwjgl.sdl;
public final class SDL_MouseButtonEvent {
    private final SDL_Event data;
    SDL_MouseButtonEvent(SDL_Event event){data=event;}
    public byte button(){return (byte)data.values[0];}
}
