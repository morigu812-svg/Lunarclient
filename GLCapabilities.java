package org.lwjgl.opengl;
public final class GLCapabilities {
    public final boolean GL_ARB_base_instance=false,GL_ARB_buffer_storage=false,GL_ARB_clip_control=false,
        GL_ARB_debug_output=false,GL_ARB_direct_state_access=false,GL_ARB_draw_indirect=false,
        GL_ARB_multi_draw_indirect=false,GL_ARB_shader_draw_parameters=false,GL_ARB_vertex_attrib_binding=false,
        GL_EXT_debug_label=false,GL_KHR_debug=false;
    public final boolean GL_EXT_texture_filter_anisotropic;
    GLCapabilities(boolean anisotropic){GL_EXT_texture_filter_anisotropic=anisotropic;}
}
