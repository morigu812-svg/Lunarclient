package org.lwjgl.vulkan;
import java.nio.*;
import java.util.*;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.*;
import org.lwjgl.sdl.SDLVulkan;

// Single browser adapter and queue. Managed handles only, never OS pointers.
public final class WebGPUDriver implements SDLVulkan.Driver {
    static WebGPUDriver current;
    static final class Resource {
        String label;
        final String kind;
        final long parent;
        final Object data;
        Resource(String kind,long parent,Object data){this.kind=kind;this.parent=parent;this.data=data;}
    }
    static final Map<Long,Resource> resources=new LinkedHashMap<>();
    private static int sequence;
    static long add(String kind,long parent,Object data){
        if(parent!=0&&!resources.containsKey(parent))throw new IllegalStateException("missing owner");
        long id=Math.incrementExact(sequence);sequence=(int)id;
        resources.put(id,new Resource(kind,parent,data));return id;
    }
    static Resource validate(long id,String kind,long parent){
        Resource r=resources.get(id);
        if(r==null||!r.kind.equals(kind)||r.parent!=parent)throw new IllegalStateException("invalid "+kind);
        return r;
    }
    static int ref(long id,String kind,long parent){validate(id,kind,parent);return (int)id;}
    static void remove(long id){
        if(id==0)return;
        for(long child:new ArrayList<>(resources.keySet())){
            Resource r=resources.get(child);
            if(r!=null&&r.parent==id)remove(child);
        }
        Resource r=resources.remove(id);
        if(r!=null&&Set.of("image","pipeline","buffer","shader","surface","sampler").contains(r.kind))send("free",(int)id);
    }
    private static native int dispatch(String op,int[] args,int size,byte[] bytes,int length);
    static int send(String op,int... args){return dispatch(op,args,args.length,null,0);}
    static int upload(String op,long id,ByteBuffer data){
        byte[] bytes=new byte[data.remaining()];data.duplicate().get(bytes);
        return dispatch(op,new int[]{(int)id},1,bytes,bytes.length);
    }
    static int submit(long image,int[] words){return dispatch("submit",words,words.length,null,(int)image);}
    final BrowserLibrary lib=new BrowserLibrary("webgpu",VK12.class,KHRSwapchain.class,KHRSurface.class,KHRSynchronization2.class,EXTDebugUtils.class,EXTMultiDraw.class);
    static long instance,physical,device,queue,surface;
    static int width,height;
    static boolean compute;
    static boolean indirectFirst,drawParameters;
    public static void confirmDrawParameters(VkDevice d){checkDevice(d);drawParameters=true;}
    static void checkDevice(VkDevice d){validate(d.id,"VkDevice",physical);}
    public boolean open(String name){
        if(!name.isEmpty()||current!=null)return false;
        if(send("open")!=1)return false;
        indirectFirst=send("indirectFirst")==1;compute=send("compute")==1;current=this;return true;
    }
    public long instanceProcAddress(){return lib.getFunctionAddress("vkGetInstanceProcAddr");}
    public List<String> requiredInstanceExtensions(){return List.of("VK_KHR_surface");}
    public boolean canPresent(VkInstance i,VkPhysicalDevice p,int family){
        return current==this&&instance!=0&&instance==i.id&&physical==p.id&&family==0&&send("ready")==1;
    }
    public long createSurface(long window,VkInstance i,VkAllocationCallbacks a){
        if(i.id!=instance||instance==0||surface!=0||a!=null)return 0;
        IntBuffer w=IntBuffer.allocate(1),h=IntBuffer.allocate(1);
        if(!org.lwjgl.sdl.SDLVideo.SDL_GetWindowSizeInPixels(window,w,h))return 0;
        long id=add("surface",instance,window);
        if(send("surface",(int)id,w.get(0),h.get(0))!=1){remove(id);return 0;}
        width=w.get(0);height=h.get(0);return surface=id;
    }
    public void close(){
        if(current!=this)return;
        try{send("close");}finally{
            org.lwjgl.util.vma.Vma.releaseDevice(device);lib.free();resources.clear();current=null;drawParameters=false;instance=physical=device=queue=surface=0;
        }
    }
    public static void updateBuffer(VkDevice d,long id,ByteBuffer data){
        checkDevice(d);
        if((int)validate(id,"buffer",d.id).data!=data.remaining())throw new IllegalArgumentException("mapped length");
        if(upload("write",id,data)!=1)throw new IllegalStateException("mapped upload");
    }
    public static long uploadBuffer(VkDevice d,ByteBuffer data){
        checkDevice(d);
        if(!data.hasRemaining()||data.remaining()>64*1024*1024)throw new IllegalArgumentException("buffer size");
        long id=add("buffer",d.id,data.remaining());
        if(upload("buffer",id,data)!=1){remove(id);throw new IllegalStateException("GPU upload");}
        return id;
    }
    // Only this vertex format and pipeline layout are supported by the current adapter.
    public static long positionColor(VkDevice d,long shader){
        checkDevice(d);ref(shader,"shader",d.id);
        long id=add("pipeline",d.id,null);
        if(send("pipeline",(int)id,(int)shader)!=1){remove(id);throw new IllegalStateException("GPU pipeline");}
        return id;
    }
    public static void target(VkCommandBuffer command,long image){
        validate(image,"image",command.owner.id);
        VK12.recording(command).image=image;
    }
    public static int testImage(int width,int height){
        int found=0;
        for(var entry:resources.entrySet()){
            var r=entry.getValue();
            if(r.parent==device&&r.data instanceof VK12.Texture t&&t.w==width&&t.h==height&&t.memory!=0){
                if(found!=0)throw new IllegalStateException("ambiguous texture");
                found=entry.getKey().intValue();
            }
        }
        if(found==0)throw new IllegalStateException("no attached texture");
        return send("read",found);
    }
    public static int coverage(VkDevice d,long image){
        checkDevice(d);return send("read",ref(image,"image",d.id));
    }
}
