package kazu;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public final class Boot extends java.io.OutputStream {
    private final java.io.PrintStream original=System.err;
    private final StringBuilder line=new StringBuilder();
    @Override public void write(int value) {
        original.write(value);
        if(value=='\n'){
            String msg=line.toString();
            if(msg.contains("MissingRequiredOptionsException") && msg.contains("accessToken"))
                report("call","起動引数の確認で停止 · 正規ログインが必要です",-1);
            else if(msg.contains("NoClassDefFoundError:"))
                report("call",msg.substring(msg.indexOf("NoClassDefFoundError:")),-1);
            line.setLength(0);
        } else if(line.length()<240)line.append((char)value);
    }
    static native void report(String key, String text, int state);
    static native void geometry(float[] vertices, int count);
    static native void pcm(float[] data, int rate, int count);
    static String cause(Throwable problem) {
        for (int i=0; i<8 && problem.getCause()!=null; i++) problem=problem.getCause();
        return problem.getClass().getSimpleName()+" · "+problem.getMessage();
    }
    static void outputs(boolean game,boolean gl){
        int rate=24000;
        float[] samples=new float[rate/3];
        float[] bars=new float[96*6*2];
        for(int i=0;i<samples.length;i++){
            double t=i/(double)rate;
            double a=Math.sin(Math.PI*i/samples.length);
            samples[i]=(float)(0.11*a*a*(Math.sin(2*Math.PI*440*t)+0.6*Math.sin(2*Math.PI*660*t)));
        }
        for(int i=0;i<96;i++){
            float x=i/48f-1f, r=x+0.014f, h=0.018f;
            for(int j=i*samples.length/96;j<(i+1)*samples.length/96;j++)
                h=Math.max(h,Math.abs(samples[j])*5);
            float[] quad={x,-h,r,-h,x,h, x,h,r,-h,r,h};
            System.arraycopy(quad,0,bars,12*i,12);
        }
        if(!game){
            geometry(bars,bars.length/2);
            pcm(samples,rate,samples.length);
            return;
        }
        try { GameIO.render(bars,gl); }
        catch(Throwable e){ report("gpu",cause(e),-1); }
        try { GameIO.play(samples,rate); }
        catch(Throwable e){ report("audio",cause(e),-1); }
    }
    public static void main(String[] args) {
        int v=Runtime.version().feature();
        report("java",System.getProperty("java.version"),v==25?1:-1);
        if(v!=25)return;
        outputs(args.length>1,args.length>2);
        if(args.length==0)return;
        String name="net.minecraft.client.main.Main";
        ClassLoader loader=Boot.class.getClassLoader();
        String step="entry";
        try {
            Class<?> client=Class.forName(name,false,loader);
            Method main=client.getMethod("main",String[].class);
            if (!Modifier.isStatic(main.getModifiers())||main.getReturnType()!=void.class)
                throw new IllegalStateException("main(String[])");
            report(step,"main(String[]) を検出",1);
            step="init";
            Class.forName(name,true,loader);
            report(step,"初期化済み",1);
            step="call";
            report(step,"起動引数の処理を確認中…",0);
            // No credentials or worlds are passed. Stop at the required argument check.
            System.setErr(new java.io.PrintStream(new Boot(),true));
            main.invoke(null,(Object)new String[]{"--version","26.4"});
            report(step,"終了",0);
        } catch(Throwable error) {
            report(step,cause(error),-1);
        }
    }
}
