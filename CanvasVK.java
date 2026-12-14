package kazu;
import java.nio.*;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.*;
import org.lwjgl.sdl.SDLInit;
import org.lwjgl.util.vma.*;
import static org.lwjgl.util.vma.Vma.*;
import static org.lwjgl.sdl.SDLVideo.*;
import static org.lwjgl.sdl.SDLVulkan.*;
import static org.lwjgl.vulkan.VK12.*;
import static org.lwjgl.vulkan.KHRSwapchain.*;

final class CanvasVK {
    private static void check(int result,String step){
        if(result!=0)throw new IllegalStateException(step+" ("+result+")");
    }
    static int draw(ByteBuffer vertices,int count,int indices,boolean quads){
        if(!SDLInit.SDL_Init(0x4020))throw new IllegalStateException("SDL");
        long win=0;
        boolean loaded=false;
        try(var stack=MemoryStack.stackPush()){
            loaded=SDL_Vulkan_LoadLibrary(null);
            if(!loaded)throw new IllegalStateException(org.lwjgl.sdl.SDLError.SDL_GetError());
            win=SDL_CreateWindow("Java 26.4 · Vulkan / WebGPU",768,100,0x10000000L);
            if(win==0)throw new IllegalStateException("SDL window");
            VK.create();
            if(SDL_Vulkan_GetVkGetInstanceProcAddr()==0)throw new IllegalStateException("SDL Vulkan dispatch");
            var out=PointerBuffer.allocateDirect(1);
            try{
                var app=VkApplicationInfo.calloc(stack).sType$Default().apiVersion(0x402000).pApplicationName(stack.UTF8("KazuClient"));
                var ii=VkInstanceCreateInfo.calloc(stack).sType$Default().pApplicationInfo(app)
                    .ppEnabledExtensionNames(SDL_Vulkan_GetInstanceExtensions());
                check(vkCreateInstance(ii,null,out),"instance");
                var instance=new VkInstance(out.get(0),ii);
                check(vkEnumeratePhysicalDevices(instance,stack.ints(1),out),"adapter");
                var physical=new VkPhysicalDevice(out.get(0),instance);
                try{
                    GameAdapter.verify(physical);
                }catch(Throwable e){Boot.report("adapter",Boot.cause(e),-1);}

                try{
                    GameAdapter.verify(physical);
                }catch(Throwable e){Boot.report("adapter",Boot.cause(e),-1);}
                var handle=stack.callocLong(1);
                if(!SDL_Vulkan_GetPresentationSupport(instance,physical,0)||!SDL_Vulkan_CreateSurface(win,instance,null,handle))
                    throw new IllegalStateException("SDL surface");
                long surface=handle.get(0);
                var qi=VkDeviceQueueCreateInfo.calloc(1,stack).sType$Default().queueFamilyIndex(0).pQueuePriorities(FloatBuffer.wrap(new float[]{1}));
                var di=VkDeviceCreateInfo.calloc(stack).sType$Default().pQueueCreateInfos(qi);
                var names=PointerBuffer.allocateDirect(3);
                try{
                    names.put(stack.UTF8("VK_KHR_swapchain")).put(stack.UTF8("VK_KHR_synchronization2")).put(stack.UTF8("VK_EXT_vertex_attribute_divisor")).flip();di.ppEnabledExtensionNames(names);
                    check(vkCreateDevice(physical,di,null,out),"device");
                }finally{names.free();}
                var d=new VkDevice(out.get(0),physical,di);
                vkGetDeviceQueue(d,0,0,out);
                var queue=new VkQueue(out.get(0),d);
                var caps=VkSurfaceCapabilitiesKHR.calloc(stack);
                check(KHRSurface.vkGetPhysicalDeviceSurfaceCapabilitiesKHR(physical,surface,caps),"capabilities");
                var modes=stack.ints(0);
                check(KHRSurface.vkGetPhysicalDeviceSurfacePresentModesKHR(physical,surface,stack.ints(1),modes),"modes");
                var formats=VkSurfaceFormatKHR.calloc(1);
                check(KHRSurface.vkGetPhysicalDeviceSurfaceFormatsKHR(physical,surface,stack.ints(1),formats),"formats");
                var sci=VkSwapchainCreateInfoKHR.calloc(stack).sType$Default().surface(surface).minImageCount(caps.minImageCount())
                    .imageFormat(formats.get(0).format()).imageColorSpace(formats.get(0).colorSpace()).imageExtent(caps.currentExtent())
                    .imageArrayLayers(1).imageUsage(16).imageSharingMode(0).preTransform(caps.currentTransform()).compositeAlpha(1).presentMode(modes.get(0)).clipped(true);
                formats.close();
                check(vkCreateSwapchainKHR(d,sci,null,handle),"swapchain");
                long chain=handle.get(0);
                var images=stack.callocLong(2);
                check(vkGetSwapchainImagesKHR(d,chain,stack.ints(2),images),"images");
                var semaphore=VkSemaphoreCreateInfo.calloc(stack).sType$Default();
                check(vkCreateSemaphore(d,semaphore,null,handle),"acquire semaphore");long ready=handle.get(0);
                check(vkCreateSemaphore(d,semaphore,null,handle),"present semaphore");long done=handle.get(0);
                IntBuffer index=stack.ints(0);
                check(vkAcquireNextImageKHR(d,chain,-1L,ready,0,index),"acquire");
                long image=images.get(index.get(0));
                check(vkCreateShaderModule(d,VkShaderModuleCreateInfo.calloc(stack).sType$Default().pCode(ProbeShader.code()),null,handle),"SPIR-V");
                long shader=handle.get(0);var graphics=new GraphicsCheck(d,stack,shader);long pipeline=graphics.pipeline;
                vkDestroyShaderModule(d,shader,null);
                check(vkCreateCommandPool(d,VkCommandPoolCreateInfo.calloc(stack).sType$Default().queueFamilyIndex(0),null,handle),"pool");
                long pool=handle.get(0);
                var alloc=VkCommandBufferAllocateInfo.calloc(stack).sType$Default().commandPool(pool).level(0).commandBufferCount(1);
                check(vkAllocateCommandBuffers(d,alloc,out),"allocate");
                var command=new VkCommandBuffer(out.get(0),d);
                check(vkBeginCommandBuffer(command,VkCommandBufferBeginInfo.calloc(stack).sType$Default().flags(1)),"begin");
                graphics.begin(command);
                vkCmdBindPipeline(command,0,pipeline);
                vkCmdSetViewport(command,0,VkViewport.calloc(1,stack).x(0).y(0).width(768).height(100).minDepth(0).maxDepth(1));
                var scissor=VkRect2D.calloc(1,stack);
                scissor.offset().set(0,0);scissor.extent().set(768,100);
                vkCmdSetScissor(command,0,scissor);
                var ptr=stack.callocPointer(1);
                var allocatorInfo=VmaAllocatorCreateInfo.calloc(stack).device(d).physicalDevice(physical).instance(instance)
                    .vulkanApiVersion(0x402000).pVulkanFunctions(VmaVulkanFunctions.calloc(stack).set(instance,d));
                check(vmaCreateAllocator(allocatorInfo,ptr),"VMA allocator");
                long allocator=ptr.get(0);
                var bufferInfo=VkBufferCreateInfo.calloc(stack).sType$Default().usage(128).size(vertices.remaining()).sharingMode(0);
                var request=VmaAllocationCreateInfo.calloc(stack).requiredFlags(6).usage(3);
                check(vmaCreateBuffer(allocator,bufferInfo,request,handle,ptr,VmaAllocationInfo.calloc(stack)),"VMA vertex buffer");
                long allocation=ptr.get(0),vb=handle.get(0),ib=0,indirect=0;
                check(vmaMapMemory(allocator,allocation,ptr),"VMA map");
                org.lwjgl.system.MemoryUtil.memByteBuffer(ptr.get(0),vertices.remaining()).put(vertices.duplicate());
                vmaUnmapMemory(allocator,allocation);
                vkCmdBindVertexBuffers(command,0,stack.longs(vb),stack.longs(0));
                long tint=WebGPUDriver.uploadBuffer(d,ByteBuffer.wrap(new byte[]{-1,-1,-1,-1}));
                vkCmdBindVertexBuffers(command,1,stack.longs(tint),stack.longs(0));
                if(quads){
                    if(count%4!=0||indices!=count/4*6)throw new IllegalArgumentException("quad count");
                    ByteBuffer ix=ByteBuffer.allocate(indices*4).order(ByteOrder.LITTLE_ENDIAN);
                    for(int i=0;i<count;i+=4){
                        int k=i<count/2?i:i-4;
                        ix.putInt(k).putInt(k+1).putInt(k+2).putInt(k+2).putInt(k+3).putInt(k);
                    }
                    ib=WebGPUDriver.uploadBuffer(d,ix.flip());
                    vkCmdBindIndexBuffer(command,ib,0,1);
                    int split=indices/12*6;
                    vkCmdDrawIndexed(command,split,1,0,0,1);
                    ByteBuffer args=ByteBuffer.allocate(40).order(ByteOrder.LITTLE_ENDIAN);
                    args.putInt(split/2).putInt(1).putInt(split).putInt(4).putInt(0);
                    args.putInt(split/2).putInt(1).putInt(split+split/2).putInt(4).putInt(0);
                    indirect=WebGPUDriver.uploadBuffer(d,args.flip());
                    vkCmdDrawIndexedIndirect(command,indirect,0,2,20);
                }else vkCmdDraw(command,count,1,0,0);
                graphics.finish(command,image);
                check(vkEndCommandBuffer(command),"end");
                var timelineInfo=VkSemaphoreTypeCreateInfo.calloc(stack).sType$Default().semaphoreType(1).initialValue(0);
                check(vkCreateSemaphore(d,semaphore.pNext(timelineInfo),null,handle),"timeline");
                long tick=handle.get(0);
                var wait=VkSemaphoreWaitInfo.calloc(stack).sType$Default().semaphoreCount(1).pSemaphores(stack.longs(tick)).pValues(stack.longs(1));
                if(vkWaitSemaphores(d,wait,0)!=2)throw new IllegalStateException("premature signal");
                var signals=VkSemaphoreSubmitInfo.calloc(2,stack);
                signals.sType$Default().semaphore(done).stageMask(0x10000);
                signals.position(1).sType$Default().semaphore(tick).value(1).stageMask(0x10000);
                signals.position(0);
                var submits=VkSubmitInfo2.calloc(1,stack).sType$Default()
                    .pCommandBufferInfos(VkCommandBufferSubmitInfo.calloc(1,stack).sType$Default().commandBuffer(command))
                    .pWaitSemaphoreInfos(VkSemaphoreSubmitInfo.calloc(1,stack).sType$Default().semaphore(ready).stageMask(0x400))
                    .pSignalSemaphoreInfos(signals);
                check(KHRSynchronization2.vkQueueSubmit2KHR(queue,submits,0),"submit");
                check(vkWaitSemaphores(d,wait,1000000000L),"GPU completion");
                vkDestroySemaphore(d,tick,null);
                check(vkQueueWaitIdle(queue),"queue");
                int hits=WebGPUDriver.coverage(d,image);
                if(hits<768*.60||hits>768*.75)throw new IllegalStateException("WebGPU readback "+hits);
                WebGPUDriver.confirmDrawParameters(d);
                try{GameAdapter.features(physical);}catch(Throwable e){Boot.report("features",Boot.cause(e),-1);}
                var present=VkPresentInfoKHR.calloc(stack).sType$Default().swapchainCount(1)
                    .pSwapchains(stack.longs(chain)).pImageIndices(index).pWaitSemaphores(stack.longs(done));
                check(vkQueuePresentKHR(queue,present),"present");
                check(vkDeviceWaitIdle(d),"idle");
                vkFreeCommandBuffers(d,pool,out);vkDestroyCommandPool(d,pool,null);
                vkDestroyPipeline(d,pipeline,null);graphics.release();vmaDestroyBuffer(allocator,vb,allocation);vmaDestroyAllocator(allocator);
                vkDestroyBuffer(d,tint,null);vkDestroyBuffer(d,ib,null);vkDestroyBuffer(d,indirect,null);
                vkDestroySemaphore(d,ready,null);vkDestroySemaphore(d,done,null);
                vkDestroySwapchainKHR(d,chain,null);vkDestroyDevice(d,null);
                KHRSurface.vkDestroySurfaceKHR(instance,surface,null);vkDestroyInstance(instance,null);
                try{GameAdapter.checkBackend();}catch(Throwable e){Boot.report("backend",Boot.cause(e),-1);}
                return hits;
            }finally{out.free();}
        }finally{
            if(win!=0)SDL_DestroyWindow(win);
            if(loaded)SDL_Vulkan_UnloadLibrary();
            SDLInit.SDL_Quit();
        }
    }
}
