package org.lwjgl.openal;

public final class ALC {
    public static ALCCapabilities createCapabilities(long d){
        if(!ALC10.valid(d))throw new IllegalStateException("invalid device");
        return new ALCCapabilities(d);
    }

    private static final org.lwjgl.system.FunctionProviderLocal library=new org.lwjgl.system.BrowserLibrary("webaudio",
        ALC10.class,ALC11.class,AL10.class,SOFTSystemEvents.class);
    public static org.lwjgl.system.FunctionProviderLocal getFunctionProvider(){return library;}
}
