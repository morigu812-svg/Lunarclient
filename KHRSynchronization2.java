package org.lwjgl.vulkan;
import java.nio.*;
import java.util.*;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.*;
import static org.lwjgl.vulkan.WebGPUDriver.*;
import static org.lwjgl.vulkan.VK12.*;
// Single WebGPU queue. Publish signals only after the submitted work completes.
public final class KHRSynchronization2 {
    public static void vkCmdWriteTimestamp2KHR(VkCommandBuffer cmd,long stage,long pool,int index){
        Objects.checkIndex(index,queries(pool).length);
        var c=recording(cmd);
        if(c.pass!=null)throw new UnsupportedOperationException("timestamp inside pass");
        c.timestamps.add(new int[]{(int)pool,index});c.append(19,(int)pool,index);
    }
    public static void vkCmdPipelineBarrier2KHR(VkCommandBuffer cmd,VkDependencyInfo info){
        if(info.structureType==0)throw new IllegalArgumentException("dependency");
        if(recording(cmd).pass!=null)throw new UnsupportedOperationException("in-pass barrier");
        if(info.pImageMemoryBarriers!=null)for(var b:info.pImageMemoryBarriers){
            if(b.srcQueueFamilyIndex!=b.dstQueueFamilyIndex||!whole(b.subresourceRange))
                throw new UnsupportedOperationException("queue ownership or partial subresource");
            describe(b.image);
        }
        recording(cmd).append(17);
    }
    private static boolean sync(VkSemaphoreSubmitInfo.Buffer entries,boolean signal,Map<Semaphore,Long> values){
        if(entries==null)return true;
        for(int j=entries.position();j<entries.limit();j++){
            var info=entries.values[j];if(!info.initialized)return false;
            var s=sem(info.semaphore);long before=values.getOrDefault(s,s.value);
            if(s.timeline){
                int cmp=Long.compareUnsigned(before,info.value);
                if(signal?cmp>=0:cmp<0)return false;
                if(signal)values.put(s,info.value);
            }else{
                if(before!=(signal?0:1))return false;
                values.put(s,signal?1L:0L);
            }
        }
        return true;
    }
    public static int vkQueueSubmit2KHR(VkQueue q,VkSubmitInfo2.Buffer batch,long fence){
        validate(q.id,"VkQueue",device);if(fence!=0)return -8;
        var values=new HashMap<Semaphore,Long>();
        List<Commands> list=new ArrayList<>();
        for(int i=batch.position();i<batch.limit();i++){
            var info=batch.values[i];
            if(!info.initialized||!sync(info.pWaitSemaphoreInfos,false,values))return -8;
            var cmds=info.pCommandBufferInfos;
            if(cmds!=null)for(int j=cmds.position();j<cmds.limit();j++){
                if(!cmds.values[j].initialized)return -3;
                Commands c=commands(cmds.values[j].commandBuffer);
                if(!c.ended||c.once&&list.contains(c))return -3;
                if(c.image!=0&&validate(c.image,"image",device).data instanceof KHRSwapchain.Chain chain){
                boolean acquired=false;
                for(int k=0;k<chain.images.length;k++)if(chain.images[k]==c.image)acquired=chain.busy[k];
                if(!acquired)return -1000001004;}
                list.add(c);
            }
            if(!sync(info.pSignalSemaphoreInfos,true,values))return -8;
        }
        for(Commands c:list){
            if(submit(c.image,Arrays.copyOf(c.words,c.used))!=1)return -4;
            for(var t:c.timestamps){
                int low=send("queryLow",t[0],t[1]),high=send("queryHigh",t[0],t[1]);
                queries(t[0])[t[1]]=((long)high<<32)|Integer.toUnsignedLong(low);
            }
            if(c.marker!=0)((NVDeviceDiagnosticCheckpoints.State)resources.get(q.id).data).marker=c.marker;
            if(c.once)c.clear();
        }
        values.forEach((s,v)->s.complete(v));return 0;
    }
}
