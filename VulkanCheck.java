import org.lwjgl.sdl.*;
import java.nio.LongBuffer;
public class VulkanCheck {
    public static void main(String[] args){
        if(SDLVulkan.SDL_Vulkan_LoadLibrary(null))throw new AssertionError("unexpected Vulkan driver");
        if(SDLVulkan.SDL_Vulkan_GetVkGetInstanceProcAddr()!=0||SDLVulkan.SDL_Vulkan_GetInstanceExtensions()!=null)throw new AssertionError();
        if(SDLVulkan.SDL_Vulkan_GetPresentationSupport(null,null,0))throw new AssertionError();
        LongBuffer dst=LongBuffer.wrap(new long[]{777L});
        if(SDLVulkan.SDL_Vulkan_CreateSurface(0,null,null,dst)||dst.get(0)!=777L)throw new AssertionError();
        SDLVulkan.SDL_Vulkan_UnloadLibrary();
        System.out.println("PASS no Vulkan driver: rejected initialization, no spurious handles or surface");
    }
}
