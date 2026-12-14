package org.lwjgl.system;
// Pointers in this runtime are 64-bit logical addresses into MemoryUtil.
public interface Pointer {
    int POINTER_SIZE=8,POINTER_SHIFT=3,CLONG_SIZE=8,CLONG_SHIFT=3;
    boolean BITS32=false,BITS64=true;
    long address();
}
