package org.lwjgl.sdl;
import org.lwjgl.system.*;
public final class SDL {
    private static final BrowserLibrary library=new BrowserLibrary("sdl",SDLVideo.class,SDLInit.class,SDLEvents.class,SDLMouse.class,
        SDLKeyboard.class,SDLMessageBox.class,SDLClipboard.class,SDLLog.class,SDLTimer.class,SDLSurface.class,SDLHints.class,SDLMisc.class);
    public static SharedLibrary getLibrary(){return library;}
}
