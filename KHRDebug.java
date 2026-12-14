package org.lwjgl.opengl;
import java.util.*;
import org.lwjgl.system.MemoryUtil;
public final class KHRDebug {
    private static GLDebugMessageCallbackI cb;
    private static long user;
    private static boolean busy;
    private record Rule(int source,int type,int severity,int[] ids,boolean enabled) {
        boolean matches(int s,int t,int id,int sev){
            if(source!=0x1100&&source!=s||type!=0x1100&&type!=t||severity!=0x1100&&severity!=sev)return false;
            if(ids==null||ids.length==0)return true;
            for(int n:ids)if(n==id)return true;
            return false;
        }
    }
    private record Group(int source,int id,String name,int start){}
    private static final Deque<Group> groups=new ArrayDeque<>();
    private static final List<Rule> controls=new ArrayList<>();
    private static final Map<Long,String> labels=new HashMap<>();
    public static void glDebugMessageCallback(GLDebugMessageCallbackI listener,long userdata){cb=listener;user=userdata;}
    public static void glDebugMessageControl(int s,int t,int severity,int[] ids,boolean enable){
        controls.add(new Rule(s,t,severity,ids==null?null:ids.clone(),enable));
    }
    public static void glObjectLabel(int kind,int id,CharSequence text){
        long key=((long)kind<<32)|(id&0xffffffffL);
        if(text==null||text.isEmpty())labels.remove(key);else labels.put(key,text.toString());
    }
    static String label(int kind,int id){return labels.getOrDefault(((long)kind<<32)|(id&0xffffffffL),"#"+id);}
    public static void glPushDebugGroup(int source,int id,CharSequence text){
        if(groups.size()>=64)throw new IllegalStateException("debug groups");
        var group=new Group(source,id,text.toString(),controls.size());
        groups.push(group);emit(source,0x8269,id,0x826b,group.name);
    }
    public static void glPopDebugGroup(){
        Group g=groups.pop();controls.subList(g.start,controls.size()).clear();emit(g.source,0x826a,g.id,0x826b,g.name);
    }
    static void emit(int s,int t,int id,int sev,String message){
        if(cb==null||busy)return;
        for(int n=controls.size()-1;n>=0;n--){var r=controls.get(n);if(r.matches(s,t,id,sev)){if(!r.enabled)return;break;}}
        var b=MemoryUtil.memUTF8(message);
        int n=b.remaining();long p=MemoryUtil.nmemAlloc(n);busy=true;
        try{MemoryUtil.memByteBuffer(p,n).put(b);cb.invoke(s,t,id,sev,n-1,p,user);}
        finally{busy=false;MemoryUtil.nmemFree(p);}
    }
    static void reset(){groups.clear();controls.clear();labels.clear();cb=null;user=0;}
}
