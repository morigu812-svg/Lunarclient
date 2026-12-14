package org.lwjgl.system;
public interface SharedLibrary extends FunctionProvider {
    String getPath();
    String getName();
    void free();
}
