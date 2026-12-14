package org.lwjgl.system;
import java.util.*;
import java.lang.reflect.*;
// Browser-only method handles. These are resolved by the managed runtime, never by OS JNI.
public final class BrowserLibrary implements SharedLibrary,FunctionProviderLocal {
    private static final Map<Long,Method> table=new HashMap<>();
    private static long serial=1;
    private final Map<String,List<Long>> entries=new HashMap<>();
    private final String label;
    private final Class<?>[] classes;
    public BrowserLibrary(String name,Class<?>... classes){label=name;this.classes=classes;}
    public String getName(){return label;}
    public String getPath(){return "browser://"+label;}
    public long getFunctionAddress(long device,CharSequence name){return getFunctionAddress(name);}
    public long getFunctionAddress(CharSequence name){
        if(name==null)return 0;
        String key=name.toString();
        synchronized(table){
            if(!entries.containsKey(key)){
                List<Long> ids=new ArrayList<>();
                for(Class<?> type:classes)for(Method method:type.getDeclaredMethods()){
                    int flags=method.getModifiers();
                    if(method.getName().equals(key)&&Modifier.isPublic(flags)&&Modifier.isStatic(flags)){
                        long id=serial++;ids.add(id);table.put(id,method);
                    }
                }
                entries.put(key,ids);
            }
            var ids=entries.get(key);return ids.isEmpty()?0:ids.get(0);
        }
    }
    public static Object invoke(long id,Object... args) throws ReflectiveOperationException {
        Method m;
        synchronized(table){m=table.get(id);}
        if(m==null)throw new NoSuchMethodException("unbound browser method");
        return m.invoke(null,args);
    }
    public void free(){
        synchronized(table){for(var ids:entries.values())for(long id:ids)table.remove(id);entries.clear();}
    }
}
