import org.lwjgl.opengl.*;
import org.lwjgl.sdl.*;
import org.lwjgl.system.*;
import org.lwjgl.openal.*;
import java.util.*;
public class Check {
 public static void main(String[] args)throws Exception {
  int[] cnt={0};
  List<String> records=new ArrayList<>();
  var callback=GLDebugMessageCallback.create((s,t,id,v,n,p,u)->records.add(GLDebugMessageCallback.getMessage(n,p)));
  KHRDebug.glDebugMessageCallback(callback,0);
  KHRDebug.glPushDebugGroup(0x824a,45,"テスト");
  KHRDebug.glDebugMessageControl(0x1100,0x1100,0x1100,null,false);
  KHRDebug.glPushDebugGroup(0x824a,99,"suppressed");
  KHRDebug.glPopDebugGroup();
  KHRDebug.glPopDebugGroup();
  if(!records.equals(List.of("テスト","テスト")))throw new AssertionError(records);
  callback.free();
  SDLLog.SDL_SetLogOutputFunction(SDL_LogOutputFunction.create((u,c,p,ptr)->{if(!MemoryUtil.memUTF8(ptr).contains("initialized"))throw new AssertionError();cnt[0]++;}),0);
  SDLLog.SDL_SetLogPriorities(5);
  SDLInit.SDL_Init(0x4000);
  SDLLog.SDL_SetLogPriorities(2);
  SDLInit.SDL_Init(0x4000);
  if(cnt[0]!=1)throw new AssertionError();
  var displays=SDLVideo.SDL_GetDisplays();
  if(displays.get(0)!=1)throw new AssertionError();
  SDLStdinc.SDL_free(displays);
  if(displays.hasRemaining())throw new AssertionError();
  try(var stack=MemoryStack.stackPush()){
   var buttons=SDL_MessageBoxButtonData.calloc(2,stack);
   ((SDL_MessageBoxButtonData)buttons.get(1)).buttonID(3).text(stack.UTF8("OK"));
   if(MemoryUtil.memGetInt(buttons.get(1).address()+4)!=3)throw new AssertionError();
   SDL_MessageBoxData.calloc(stack).title(stack.UTF8("Test")).flags(0).buttons(buttons).message(stack.UTF8("text"));
  }
  var f=SDL.getLibrary();
  long p=f.getFunctionAddress("SDL_GetPrimaryDisplay");
  if(p==0||!BrowserLibrary.invoke(p).equals(1)||f.getFunctionAddress("unknown")!=0)throw new AssertionError();
  f.free();
  try{BrowserLibrary.invoke(p);throw new AssertionError();}catch(NoSuchMethodException ok){}
  if(ALC.getFunctionProvider().getFunctionAddress("alcCloseDevice")==0)throw new AssertionError();
  System.out.println("PASS Java debug groups, filters, UTF8, SDL logs, display array release, dialog memory, dispatch and disposal");
 }
}
