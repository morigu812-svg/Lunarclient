package org.lwjgl.sdl;
public final class SDL_DropEvent {
    private final String name;
    SDL_DropEvent(String name){this.name=name;}
    public String dataString(){return name;}
}
