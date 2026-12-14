package org.lwjgl.openal;

public final class AL {
    public static ALCapabilities createCapabilities(ALCCapabilities caps){
        if(ALC10.current==0||!ALC10.valid(caps.device))throw new IllegalStateException("missing context");
        return new ALCapabilities();
    }
}
