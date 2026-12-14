package kazu;
import org.lwjgl.vulkan.VkPhysicalDevice;
import com.mojang.renderpearl.backend.vulkan.VulkanPhysicalDevice;
import com.mojang.renderpearl.backend.vulkan.VulkanUtils;

final class GameAdapter {
    static void features(VkPhysicalDevice p)throws Exception{
        var extensions=VulkanUtils.enumerateExtensions(p);
        var missing=new java.util.TreeSet<String>();
        for(var set:com.mojang.renderpearl.backend.vulkan.VulkanFeatureSets.requiredFeatureSets()){
            missing.addAll(set.unsupportedExtensions(extensions));
            for(var feature:set.unsupportedFeatures(p))missing.add(feature.name());
        }
        Boot.report("features",missing.isEmpty()?"必須項目の照合に成功":"未対応 · "+String.join("、",missing),missing.isEmpty()?1:-1);
    }
    static void checkBackend()throws Exception{
        var failure=new com.mojang.renderpearl.backend.vulkan.VulkanBackend().checkBackendAvailable();
        if(failure!=null){Boot.report("backend",Boot.cause(failure),-1);return;}
        Boot.report("backend","本体の事前検査を通過",1);
        var backend=new com.mojang.renderpearl.backend.vulkan.VulkanBackend();
        try{
            backend.loadLibrary();
            try{
                var options=new com.mojang.renderpearl.api.device.GpuDebugOptions(0,false,false,false,false,false);
                var gpu=backend.createDevice("KazuClient",1,options);
                try{
                    if(gpu.getDeviceInfo()==null)throw new IllegalStateException("missing device info");
                    try{
                        TextureProbe.run(gpu);
                        Boot.report("texture","64 × 32 · 2 回の書き込みと読み戻しに成功",1);
                    }catch(Throwable t){Boot.report("texture",Boot.cause(t),-1);}
                }finally{gpu.close();}
                Boot.report("device","RenderPearl · 生成と解放に成功",1);
            }finally{backend.unloadLibrary();}
        }catch(Throwable e){Boot.report("device",Boot.cause(e),-1);}
    }
    static void verify(VkPhysicalDevice physical)throws Exception{
        var extensions=VulkanUtils.enumerateExtensions(physical);
        if(!extensions.contains("VK_KHR_swapchain"))throw new IllegalStateException("swapchain unavailable");
        var adapter=new VulkanPhysicalDevice(physical);
        try {
            if(!adapter.hasDeviceExtension("VK_KHR_swapchain")||adapter.graphicsQueueFamilyAndIndex()==null)
                throw new IllegalStateException("graphics queue unavailable");
            Boot.report("adapter","RenderPearl · "+adapter.deviceName(),1);
        } finally {adapter.close();}
    }
}
