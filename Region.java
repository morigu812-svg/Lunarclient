package kazu;

import java.io.*;
import java.util.*;
import net.minecraft.nbt.*;

// Input is a bounded sequence of decompressed Anvil records. Only surface data
// leaves the parser. The original save is never mounted as a writable directory.
public final class Region {
    private static native void send(int cx,int cz,int[] height,int[] rgb);
    private static native void finish(int read,int skipped,String reason);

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
    }
}
