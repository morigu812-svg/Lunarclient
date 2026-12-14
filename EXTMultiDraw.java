package org.lwjgl.vulkan;
import java.nio.*;
import java.util.*;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.*;
import static org.lwjgl.vulkan.WebGPUDriver.*;
public final class EXTMultiDraw {
    static void range(int n,int stride,int bytes){
        if(n<0||n>65536||n>1&&(stride<bytes||stride%4!=0))throw new IllegalArgumentException("draw list");
    }
    public static void nvkCmdDrawMultiEXT(VkCommandBuffer cmd,int n,long p,int instances,int first,int stride){
        range(n,stride,8);
        for(int i=0;i<n;i++,p+=stride){VK12.recording(cmd).append(26,i);VK12.vkCmdDraw(cmd,MemoryUtil.memGetInt(p+4),instances,MemoryUtil.memGetInt(p),first);}
    }
    public static void nvkCmdDrawMultiIndexedEXT(VkCommandBuffer cmd,int n,long p,int instances,int first,int stride,long base){
        range(n,stride,base==0?12:8);
        for(int i=0;i<n;i++,p+=stride){VK12.recording(cmd).append(26,i);VK12.vkCmdDrawIndexed(cmd,MemoryUtil.memGetInt(p+4),instances,MemoryUtil.memGetInt(p),MemoryUtil.memGetInt(base==0?p+8:base),first);}
    }
}
