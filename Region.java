package kazu;

import java.io.*;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.chunk.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

// Input is a bounded sequence of decompressed Anvil records. Only surface data
// leaves the parser. The original save is never mounted as a writable directory.
public final class Region {
    private static native void send(int cx,int cz,int[] height,int[] rgb);
    private static native void finish(int read,int skipped,String reason);

    // Edits are private to this page. Raw NBT and files remain unchanged.
    private static final Map<Integer,ListTag> original=new HashMap<>();
    private static final Map<Integer,LevelChunkSection> patches=new HashMap<>();
    private static final Set<Long> modified=new HashSet<>();
    private static final String AIR="minecraft:air",STONE="minecraft:stone";
    private record Change(int x,int y,int z,BlockState old,int surface,boolean changed){}
    private static final ArrayDeque<Change> history=new ArrayDeque<>();
    private static final Map<Integer,Integer> surfaces=new HashMap<>();
    private static native int request();
    private static native void result(int x,int z,int y,int rgb,int depth,String label);
    static int chunkKey(int x,int z){return (z>>4)*32+(x>>4);}
    static int sectionKey(int x,int y,int z){return (y>>4)*1024+chunkKey(x,z);}
    static String originalBlock(int x,int y,int z){
        ListTag list=original.get(chunkKey(x,z));
        for(int s=0;s<list.size();s++){
            CompoundTag e=list.getCompoundOrEmpty(s);
            if(e.getByteOr("Y",(byte)0)!=(y>>4))continue;
            var states=e.getCompoundOrEmpty("block_states");
            var palette=states.getListOrEmpty("palette");
            if(palette.isEmpty())return AIR;
            int idx=0;
            if(palette.size()>1){
                int bits=Math.max(4,32-Integer.numberOfLeadingZeros(palette.size()-1)),per=64/bits;
                int at=(y&15)*256+(z&15)*16+(x&15);
                long[] words=states.getLongArray("data").orElseThrow();
                idx=(int)(words[at/per]>>>((at%per)*bits))&((1<<bits)-1);
            }
            CompoundTag block=palette.getCompoundOrEmpty(idx);
            return block.getStringOr("id",block.getStringOr("Name",palette.getStringOr(idx,"")));
        }
        return AIR;
    }
    static long position(int x,int y,int z){return ((long)y<<18)|(z<<9)|x;}
    static String block(int x,int y,int z){
        if(!modified.contains(position(x,y,z)))return originalBlock(x,y,z);
        var s=patches.get(sectionKey(x,y,z)).getBlockState(x&15,y&15,z&15);
        return s.isAir()?AIR:BuiltInRegistries.BLOCK.getKey(s.getBlock()).toString();
    }
    static void put(int x,int y,int z,BlockState value,boolean changed){
        int k=sectionKey(x,y,z);
        var section=patches.get(k);
        if(section==null){
            var data=new PalettedContainer<BlockState>(Blocks.AIR.defaultBlockState(),Strategy.createForBlockStates(Block.BLOCK_STATE_REGISTRY));
            section=new LevelChunkSection(data,null);
            patches.put(k,section);
        }
        int X=x&15,Y=y&15,Z=z&15;
        long p=position(x,y,z);
        if(!modified.contains(p))section.setBlockState(X,Y,Z,state(originalBlock(x,y,z)));
        section.setBlockState(X,Y,Z,value);
        if(section.getBlockState(X,Y,Z)!=value)throw new IllegalStateException();
        if(changed)modified.add(p);else modified.remove(p);
    }
    static BlockState state(String id){
        return BuiltInRegistries.BLOCK.getOptional(Identifier.parse(id)).orElseThrow().defaultBlockState();
    }
    static void act(int packed){
        int op=packed>>18,x=packed&511,z=(packed>>9)&511,level;
        String label;
        if(op==3){
            if(history.isEmpty())throw new IllegalStateException();
            Change h=history.peek();
            x=h.x();z=h.z();level=h.surface();
            put(x,h.y(),z,h.old(),h.changed());history.pop();
            label="元に戻しました";
        }else{
            if(op!=1&&op!=2)throw new IllegalArgumentException();
            if(history.size()>=4096)throw new IllegalStateException();
            int before=surfaces.get(z*512+x);
            int y=op==1?before+1:before;
            if(y>2047||y< -2048)throw new IllegalStateException();
            level=y;
            if(op==2){
                do{level--;}while(level>=-2048&&color(block(x,level,z))==0);
            }
            BlockState old=state(block(x,y,z));boolean changed=modified.contains(position(x,y,z));
            put(x,y,z,state(op==1?STONE:AIR),true);
            history.push(new Change(x,y,z,old,before,changed));
            label=(op==1?"石を設置":"地表を削除")+" · Y "+y;
        }
        surfaces.put(z*512+x,level);
        int rgb=level< -2048?0:color(block(x,level,z));
        result(x,z,level,rgb,history.size(),label);
    }
    static void guest(){
        if(request()!=-1)return;
        try{SharedConstants.tryDetectVersion();Bootstrap.bootStrap();result(-2,-2,0,0,0,"地表をタップして編集");}
        catch(Throwable e){result(-1,-1,0,0,0,"ブロック初期化失敗 · "+e.getClass().getSimpleName());return;}
        while(true){
            int action=request();
            if(action==0)return;
            try{act(action);}
            catch(Exception ex){result(-1,-1,0,0,history.size(),"この位置は変更できません");}
        }
    }

    static int color(String id) {
        if (id.isEmpty() || id.endsWith(":air") || id.endsWith("_air") || id.endsWith(":structure_void"))return 0;
        if (id.endsWith("water") || id.endsWith("kelp") || id.contains("seagrass"))return 0x4996bb;
        if (id.contains("lava") || id.contains("magma"))return 0xe97c37;
        if (id.contains("snow") || id.contains("quartz"))return 0xf2fafb;
        if (id.contains("ice"))return 0xa8d9ee;
        if (id.contains("leaves") || id.endsWith("sapling"))return 0x3b8353;
        if (id.contains("grass") || id.contains("moss") || id.contains("fern"))return 0x87b65f;
        if (id.contains("sand") || id.endsWith("end_stone"))return 0xe2c486;
        if (id.contains("brick") || id.contains("terracotta"))return 0xb35f46;
        if (id.contains("planks") || id.contains("wood") || id.contains("log"))return 0xaa7950;
        if (id.contains("deepslate"))return 0x555a69;
        if (id.contains("dirt") || id.contains("mud"))return 0x9f775d;
        return 0x919da4;
    }
    static void chunk(DataInput input,int cx,int cz) throws IOException {
        CompoundTag tag=NbtIo.read(input,new NbtAccounter(12582912L,96));
        ListTag sections=tag.getListOrEmpty("sections");
        if(sections.isEmpty() || sections.size()>128)throw new IOException("sections");
        int[] height=new int[256],rgb=new int[256];
        Arrays.fill(height,-4096);
        for(int s=0;s<sections.size();s++){
            CompoundTag section=sections.getCompoundOrEmpty(s);
            int base=section.getByteOr("Y",(byte)0)*16;
            CompoundTag states=section.getCompoundOrEmpty("block_states");
            ListTag palette=states.getListOrEmpty("palette");
            if(palette.isEmpty())continue;
            if(palette.size()>4096)throw new IOException("palette");
            int[] colors=new int[palette.size()];
            for(int i=0;i<colors.length;i++){
                CompoundTag e=palette.getCompoundOrEmpty(i);
                colors[i]=color(e.getStringOr("id",e.getStringOr("Name",palette.getStringOr(i,""))));
            }
            if(colors.length==1 && colors[0]==0)continue;
            long[] words=states.getLongArray("data").orElse(null);
            int bits=Math.max(4,32-Integer.numberOfLeadingZeros(colors.length-1)),per=64/bits,mask=(1<<bits)-1;
            if(colors.length>1&&(words==null||words.length<(4096+per-1)/per))throw new IOException("data");
            for(int col=0;col<256;col++){
                for(int y=15;y>=0 && base+y>height[col];y--){
                    int pos=256*y+col;
                    int idx=colors.length==1?0:(int)(words[pos/per]>>>((pos%per)*bits))&mask;
                    if(idx>=colors.length)throw new IOException("index");
                    if(colors[idx]!=0){
                        height[col]=base+y;rgb[col]=colors[idx];break;
                    }
                }
            }
        }
        original.put(cz*32+cx,sections);
        for(int i=0;i<256;i++)if(rgb[i]!=0)surfaces.put((cz*16+(i>>4))*512+cx*16+(i&15),height[i]);
        send(cx,cz,height,rgb);
    }
    public static void main(String[] args){
        int count=0,skipped=0;
        String reason="";
        try(DataInputStream in=new DataInputStream(new BufferedInputStream(new FileInputStream(args[0])))){
            int n=in.readUnsignedByte();
            if(n>25)throw new IOException("count");
            for(int k=0;k<n;k++){
                int x=in.readUnsignedByte(),z=in.readUnsignedByte(),len=in.readInt();
                if(len<=0||len>2097152||x>=32||z>=32)throw new IOException("length");
                byte[] raw=new byte[len];in.readFully(raw);
                try{
                    chunk(new DataInputStream(new ByteArrayInputStream(raw)),x,z);count++;
                }catch(Exception e){skipped++;reason=e.getClass().getSimpleName();}
            }
        }catch(Throwable t){reason=t.getClass().getSimpleName()+" "+t.getMessage();}
        finish(count,skipped,reason);
        if(count>0)guest();
    }
}
