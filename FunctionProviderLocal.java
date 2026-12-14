package org.lwjgl.system;
public interface FunctionProviderLocal extends FunctionProvider {
    long getFunctionAddress(long device,CharSequence name);
}
