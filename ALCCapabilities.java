package org.lwjgl.openal;

public final class ALCCapabilities {
    final long device;
    public final boolean ALC_SOFT_HRTF=false,OpenALC11;
    ALCCapabilities(long d){device=d;OpenALC11=ALC10.valid(d);}
}
