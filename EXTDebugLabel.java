package org.lwjgl.opengl;
public final class EXTDebugLabel {
    public static void glLabelObjectEXT(int type,int id,CharSequence label){
        int kind=switch(type){case 0x9151->0x82e0;case 0x8b48->0x82e1;case 0x8b40->0x82e2;case 0x9153->0x82e3;default->type;};
        KHRDebug.glObjectLabel(kind,id,label);
    }
}
