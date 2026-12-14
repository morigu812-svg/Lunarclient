package org.lwjgl.vulkan;

import java.nio.*;
import java.util.*;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import static org.lwjgl.vulkan.VK12.*;
import static org.lwjgl.vulkan.WebGPUDriver.*;

// No browser GPU required. Deliberately keep device dispatch disabled.
public final class CommandCheck {
    static void expect(boolean ok){if(!ok)throw new AssertionError();}
    static void invalid(Runnable action){
        try{action.run();throw new AssertionError("operation should fail");}
        catch(IllegalStateException|IllegalArgumentException expected){}
    }
    public static void main(String[] args){
        try(var s=MemoryStack.stackPush()){
            instance=add("VkInstance",0,null);physical=add("VkPhysicalDevice",instance,null);
            device=add("VkDevice",physical,null);
            var inst=new VkInstance(instance,null);
            var p=new VkPhysicalDevice(physical,inst);
            var d=new VkDevice(device,p,null);
            surface=add("surface",instance,null);width=768;height=100;
            var count=s.ints(0);
            try(var formats=VkSurfaceFormatKHR.calloc(1)){
                expect(KHRSurface.vkGetPhysicalDeviceSurfaceFormatsKHR(p,surface,count,formats)==5);
                expect(KHRSurface.vkGetPhysicalDeviceSurfaceFormatsKHR(p,surface,count,null)==0&&count.get(0)==1);
                expect(KHRSurface.vkGetPhysicalDeviceSurfaceFormatsKHR(p,surface,count,formats)==0&&formats.get(0).format()==37);
            }
            LongBuffer h=s.callocLong(1);
            expect(vkCreateCommandPool(d,VkCommandPoolCreateInfo.calloc(s).sType$Default(),null,h)==0);
            long pool=h.get(0);
            PointerBuffer ptr=s.callocPointer(1);
            expect(vkAllocateCommandBuffers(d,VkCommandBufferAllocateInfo.calloc(s).sType$Default().level(0).commandPool(pool).commandBufferCount(1),ptr)==0);
            var c=new VkCommandBuffer(ptr.get(0),d);
            invalid(()->vkCmdDraw(c,1,1,0,0));
            var begin=VkCommandBufferBeginInfo.calloc(s).sType$Default();
            expect(vkBeginCommandBuffer(c,begin)==0&&vkBeginCommandBuffer(c,begin)<0);
            long b=add("buffer",device,40);
            invalid(()->vkCmdDrawIndexedIndirect(c,b,4,2,20));
            invalid(()->vkCmdBindIndexBuffer(c,b,3,1));
            vkCmdDrawIndexedIndirect(c,b,0,2,20);
            expect(commands(c).used==5);
            expect(vkEndCommandBuffer(c)==0);
            invalid(()->vkCmdDraw(c,1,1,0,0));
            expect(vkResetCommandPool(d,pool,1)==0&&commands(c).used==0);
            vkDestroyCommandPool(d,pool,null);
            invalid(()->vkBeginCommandBuffer(c,begin));
            var semaphore=VkSemaphoreCreateInfo.calloc(s).sType$Default().pNext(VkSemaphoreTypeCreateInfo.calloc(s).sType$Default().semaphoreType(1).initialValue(3));
            expect(vkCreateSemaphore(d,semaphore,null,h)==0);
            var wait=VkSemaphoreWaitInfo.calloc(s).sType$Default().semaphoreCount(1).pSemaphores(h);
            expect(vkWaitSemaphores(d,wait.pValues(s.longs(2)),0)==0);
            expect(vkWaitSemaphores(d,wait.pValues(s.longs(4)),0)==2);
            vkDestroySemaphore(d,h.get(0),null);
            expect(vkCreateShaderModule(d,VkShaderModuleCreateInfo.calloc(s).sType$Default().pCode(ByteBuffer.allocate(20)),null,h)<0);
            System.out.println("PASS surface queries, command lifetime, buffer bounds, timeline polling and SPIR-V rejection");
        }
    }
}
