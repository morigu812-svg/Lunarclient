package org.lwjgl.sdl;
public final class SDL_TextEditingEvent {
    private final SDL_Event data;
    SDL_TextEditingEvent(SDL_Event event){data=event;}
    public String textString(){return data.text;}
    public int start(){return (int)data.values[1];}
    public int length(){return (int)data.values[2];}
}
