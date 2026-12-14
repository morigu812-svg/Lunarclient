package org.lwjgl.openal;

public final class ALC {
    public static ALCCapabilities createCapabilities(long d){
        if(!ALC10.valid(d))throw new IllegalStateException("invalid device");
        return new ALCCapabilities(d);
    }
}
