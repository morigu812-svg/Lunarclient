package org.lwjgl.vulkan;
import java.nio.*;
import java.util.*;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.*;
import static org.lwjgl.vulkan.WebGPUDriver.*;
public final class EXTDebugUtils {
    private static final Map<Long,VkDebugUtilsMessengerCallbackDataEXT> live=new HashMap<>();
    static VkDebugUtilsMessengerCallbackDataEXT message(long id){
        var m=live.get(id);if(m==null)throw new IllegalStateException("expired debug message");return m;
    }
    static String decode(ByteBuffer b){
        if(b==null)return "";
        var s=b.duplicate();int i=s.position();while(i<s.limit()&&s.get(i)!=0)i++;
        return java.nio.charset.StandardCharsets.UTF_8.decode(s.limit(i)).toString();
    }
    static void emit(String message,int severity,int kind){
        for(var r:new ArrayList<>(resources.values()))if(r.data instanceof VkDebugUtilsMessengerCreateInfoEXT d
            &&(d.messageSeverity&severity)!=0&&(d.messageType&kind)!=0){
            var m=new VkDebugUtilsMessengerCallbackDataEXT();m.pMessageString=message;
            long id=m.address();live.put(id,m);
            try{d.pfnUserCallback.invoke(severity,kind,id,0);}finally{live.remove(id);m.free();}
        }
    }
    public static int vkCreateDebugUtilsMessengerEXT(VkInstance i,VkDebugUtilsMessengerCreateInfoEXT info,VkAllocationCallbacks a,LongBuffer out){
        validate(i.id,"VkInstance",0);
        if(a!=null||info.pfnUserCallback==null||info.structureType==0||out.isReadOnly()||!out.hasRemaining())return -3;
        out.put(out.position(),add("debug",i.id,info));return 0;
    }
    public static void vkDestroyDebugUtilsMessengerEXT(VkInstance i,long id,VkAllocationCallbacks a){
        if(id!=0){validate(id,"debug",i.id);remove(id);}
    }
    public static int vkSetDebugUtilsObjectNameEXT(VkDevice d,VkDebugUtilsObjectNameInfoEXT info){
        checkDevice(d);Resource r=resources.get(info.objectHandle);if(r==null||info.structureType==0)return -3;
        r.label=decode(info.pObjectName);
        return 0;
    }
    public static void vkCmdBeginDebugUtilsLabelEXT(VkCommandBuffer cmd,VkDebugUtilsLabelEXT info){
        var c=VK12.recording(cmd);c.labels.push(decode(info.pLabelName));emit(c.labels.peek(),16,1);
    }
    public static void vkCmdEndDebugUtilsLabelEXT(VkCommandBuffer cmd){VK12.recording(cmd).labels.pop();}
}
