package kazu;
import java.nio.*;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.*;
import static org.lwjgl.vulkan.VK12.*;
import com.mojang.renderpearl.backend.vulkan.VulkanUtils;
import org.joml.Vector4f;

// Exercise the same public command interfaces as the client, including a separate color target.
final class GraphicsCheck {
    final VkDevice d;
    final MemoryStack s;
    final long image,memory,view,pass,frame,layout,pipeline;
    final int width=768,height=100;
    private static void check(int result,String label){
        if(result!=0)throw new IllegalStateException(label+" ("+result+")");
    }
    GraphicsCheck(VkDevice d,MemoryStack s,long shader){
        this.d=d;this.s=s;
        LongBuffer out=s.callocLong(1);
        var texture=VkImageCreateInfo.calloc(s).sType$Default().format(37).imageType(1).samples(1)
            .mipLevels(1).arrayLayers(1).usage(23);
        texture.extent().set(width,height,1);
        check(vkCreateImage(d,texture,null,out),"image");image=out.get(0);
        var sizes=VkMemoryRequirements.calloc(s);vkGetImageMemoryRequirements(d,image,sizes);
        var alloc=VkMemoryAllocateInfo.calloc(s).sType$Default().memoryTypeIndex(0).allocationSize(sizes.size())
            .pNext(VkMemoryDedicatedAllocateInfo.calloc(s).sType$Default().image(image));
        check(vkAllocateMemory(d,alloc,null,out),"memory");memory=out.get(0);
        check(vkBindImageMemory(d,image,memory,0),"bind image");
        var vi=VkImageViewCreateInfo.calloc(s).sType$Default().image(image).format(37).viewType(1);
        vi.subresourceRange().aspectMask(1).levelCount(1).layerCount(1);
        check(vkCreateImageView(d,vi,null,out),"view");view=out.get(0);
        var attachments=VkAttachmentDescription2.calloc(1,s);
        attachments.get(0).sType$Default().format(37).samples(1).loadOp(1).storeOp(0).finalLayout(6);
        var color=VkAttachmentReference2.calloc(1,s);
        color.get(0).sType$Default().layout(2).attachment(0).aspectMask(1);
        var steps=VkSubpassDescription2.calloc(1,s);
        steps.get(0).sType$Default().colorAttachmentCount(1).pColorAttachments(color);
        check(vkCreateRenderPass2(d,VkRenderPassCreateInfo2.calloc(s).sType$Default()
            .pAttachments(attachments).pSubpasses(steps),null,out),"pass");
        pass=out.get(0);
        var fb=VkFramebufferCreateInfo.calloc(s).sType$Default().width(width).height(height).layers(1).renderPass(pass).pAttachments(s.longs(view));
        check(vkCreateFramebuffer(d,fb,null,out),"framebuffer");frame=out.get(0);
        check(vkCreatePipelineLayout(d,VkPipelineLayoutCreateInfo.calloc(s).sType$Default(),null,out),"layout");layout=out.get(0);
        var stages=VkPipelineShaderStageCreateInfo.calloc(2,s);
        stages.put(VkPipelineShaderStageCreateInfo.calloc(s).sType$Default().stage(1).module(shader).pName(s.UTF8("vs")));
        stages.put(VkPipelineShaderStageCreateInfo.calloc(s).sType$Default().stage(16).module(shader).pName(s.UTF8("fs"))).flip();
        var attributes=VkVertexInputAttributeDescription.calloc(3,s);
        attributes.put(VkVertexInputAttributeDescription.calloc(s).binding(0).location(0).offset(0).format(106));
        attributes.put(VkVertexInputAttributeDescription.calloc(s).binding(0).location(1).offset(12).format(37));
        attributes.put(VkVertexInputAttributeDescription.calloc(s).binding(1).location(2).offset(0).format(37)).flip();
        var bindings=VkVertexInputBindingDescription.calloc(2,s);
        bindings.put(VkVertexInputBindingDescription.calloc(s).binding(0).stride(16).inputRate(0));
        bindings.put(VkVertexInputBindingDescription.calloc(s).binding(1).stride(4).inputRate(1)).flip();
        var divs=VkVertexInputBindingDivisorDescriptionEXT.calloc(1,s);
        divs.put(VkVertexInputBindingDivisorDescriptionEXT.calloc(s).binding(1).divisor(2)).flip();
        var divisor=VkPipelineVertexInputDivisorStateCreateInfoEXT.calloc(s).sType$Default().pVertexBindingDivisors(divs);
        var colors=VkPipelineColorBlendAttachmentState.calloc(1,s);
        colors.get(0).colorWriteMask(15);
        var info=VkGraphicsPipelineCreateInfo.calloc(1,s).sType$Default().layout(layout).renderPass(pass).pStages(stages)
            .pColorBlendState(VkPipelineColorBlendStateCreateInfo.calloc(s).sType$Default().pAttachments(colors))
            .pVertexInputState(VkPipelineVertexInputStateCreateInfo.calloc(s).sType$Default()
                .pNext(divisor).pVertexBindingDescriptions(bindings).pVertexAttributeDescriptions(attributes))
            .pInputAssemblyState(VkPipelineInputAssemblyStateCreateInfo.calloc(s).sType$Default().topology(3))
            .pViewportState(VkPipelineViewportStateCreateInfo.calloc(s).sType$Default().viewportCount(1).scissorCount(1))
            .pMultisampleState(VkPipelineMultisampleStateCreateInfo.calloc(s).sType$Default().rasterizationSamples(1))
            .pRasterizationState(VkPipelineRasterizationStateCreateInfo.calloc(s).sType$Default().polygonMode(0).lineWidth(1));
        check(vkCreateGraphicsPipelines(d,0,info,null,out),"graphics pipeline");pipeline=out.get(0);
    }
    void begin(VkCommandBuffer c){
        var values=VkClearValue.calloc(1,s);
        VulkanUtils.putRGBA(values.get(0).color(),new Vector4f(.05f,.09f,.16f,1f));
        var area=VkRect2D.calloc(s);area.extent().set(width,height);
        vkCmdBeginRenderPass2(c,VkRenderPassBeginInfo.calloc(s).sType$Default().framebuffer(frame).renderPass(pass)
            .renderArea(area).pClearValues(values),VkSubpassBeginInfo.calloc(s).sType$Default().contents(0));
    }
    void finish(VkCommandBuffer c,long destination){
        vkCmdEndRenderPass2(c,VkSubpassEndInfoKHR.calloc(s).sType$Default());
        var barriers=VkImageMemoryBarrier2.calloc(1,s).sType$Default().image(destination).oldLayout(0).newLayout(7);
        barriers.subresourceRange().aspectMask(1).layerCount(1).levelCount(1);
        KHRSynchronization2.vkCmdPipelineBarrier2KHR(c,VkDependencyInfo.calloc(s).sType$Default().pImageMemoryBarriers(barriers));
        var layers=VkImageSubresourceLayers.calloc(s).aspectMask(1).layerCount(1).mipLevel(0).baseArrayLayer(0);
        var copy=VkImageCopy.calloc(1,s).srcSubresource(layers).dstSubresource(layers);
        copy.extent().set(width,height,1);
        vkCmdCopyImage(c,image,6,destination,7,copy);
    }
    void release(){
        vkDestroyPipelineLayout(d,layout,null);vkDestroyFramebuffer(d,frame,null);vkDestroyRenderPass(d,pass,null);
        vkDestroyImageView(d,view,null);vkDestroyImage(d,image,null);vkFreeMemory(d,memory,null);
    }
}
