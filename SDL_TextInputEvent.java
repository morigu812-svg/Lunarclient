package org.lwjgl.sdl;
public final class SDL_TextInputEvent {
    private final SDL_Event data;
    SDL_TextInputEvent(SDL_Event event){data=event;}
    public String textString(){return data.text;}
}
