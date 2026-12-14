package org.lwjgl.sdl;

import java.nio.LongBuffer;
import java.util.*;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.vulkan.*;

// SDL Vulkan WSI bridge. A WebGL or WebGPU canvas by itself is not a Vulkan driver.
// Never hand fabricated Vulkan handles to the game or load arbitrary URLs/OS libraries.
public final class SDLVulkan {
    public interface Driver extends AutoCloseable {
        boolean open(String name);
        long instanceProcAddress();
        List<String> requiredInstanceExtensions();
        boolean canPresent(VkInstance instance,VkPhysicalDevice physicalDevice,int queue);
        long createSurface(long window,VkInstance instance,VkAllocationCallbacks allocator);
        @Override void close();
    }
    private static Driver driver;
    private static PointerBuffer extensions;
    private static int references;
    private static boolean fail(String reason){SDLError.error=reason;return false;}

    public static synchronized boolean SDL_Vulkan_LoadLibrary(CharSequence name){
        if(driver!=null){references++;return true;}
        String request=name==null?"":name.toString();
        try{
            for(Driver d:ServiceLoader.load(Driver.class,SDLVulkan.class.getClassLoader())){
                PointerBuffer array=null;
                try{
                    if(!d.open(request)||d.instanceProcAddress()==0)continue;
                    var needed=new LinkedHashSet<>(d.requiredInstanceExtensions());
                    if(!needed.contains("VK_KHR_surface"))continue;
                    array=PointerBuffer.allocateDirect(needed.size());
                    for(String key:needed){
                        if(!key.startsWith("VK_")||key.indexOf(0)>=0)throw new IllegalArgumentException("invalid Vulkan extension");
                        array.put(MemoryUtil.memUTF8(key));
                    }
                    array.flip();extensions=array;driver=d;references=1;return true;
                }finally{
                    if(driver!=d){if(array!=null)array.free();d.close();}
                }
            }
        }catch(ServiceConfigurationError|RuntimeException|LinkageError err){return fail("Vulkan driver initialization failed: "+err.getClass().getSimpleName());}
        return fail("No Vulkan presentation driver is installed in this browser runtime");
    }
    public static synchronized void SDL_Vulkan_UnloadLibrary(){
        if(driver==null||--references>0)return;
        try{driver.close();}finally{driver=null;extensions.free();extensions=null;}
    }
    public static synchronized long SDL_Vulkan_GetVkGetInstanceProcAddr(){
        if(driver==null){fail("Vulkan unavailable");return 0;}
        return driver.instanceProcAddress();
    }
    public static synchronized PointerBuffer SDL_Vulkan_GetInstanceExtensions(){
        if(driver==null){fail("Vulkan unavailable");return null;}
        return extensions.slice(0,extensions.limit());
    }
    public static synchronized boolean SDL_Vulkan_GetPresentationSupport(VkInstance instance,VkPhysicalDevice gpu,int queue){
        if(driver==null||gpu==null||instance==null||queue<0)return fail("No Vulkan adapter or invalid queue");
        return driver.canPresent(instance,gpu,queue);
    }
    public static synchronized boolean SDL_Vulkan_CreateSurface(long window,VkInstance instance,VkAllocationCallbacks allocator,LongBuffer result){
        if(driver==null||window==0||window!=SDLVideo.current()||instance==null||result==null||result.isReadOnly()||!result.hasRemaining())
            return fail("Vulkan surface unavailable");
        long surface=driver.createSurface(window,instance,allocator);
        if(surface==0)return fail("Vulkan driver could not create a surface");
        result.put(result.position(),surface);return true;
    }
}
