package shaders;

import com.badlogic.gdx.graphics.GL20;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;

/** Writes the calls of GL20 down. Each uniform has a place, in the order of the questions. */
public class Calls implements GL20 {
  public final StringBuilder log = new StringBuilder();
  private final ArrayList<String> names = new ArrayList<>();
  private int made;

  private int place(String name) {
    if (!names.contains(name)) names.add(name);
    return names.indexOf(name);
  }

  private static String hundredths(float[] values) {
    StringBuilder text = new StringBuilder();
    for (float value : values) text.append(' ').append(Math.round(value * 100));
    return text.toString();
  }

  public void glActiveTexture(int a) { log.append("ActiveTexture").append(' ').append(a).append('\n'); }
  public void glBindTexture(int a, int b) { log.append("BindTexture").append(' ').append(a).append(' ').append(b).append('\n'); }
  public void glBlendFunc(int a, int b) { log.append("BlendFunc").append(' ').append(a).append(' ').append(b).append('\n'); }
  public void glClear(int a) { log.append("Clear").append(' ').append(a).append('\n'); }
  public void glClearColor(float a, float b, float c, float d) { log.append("ClearColor").append(' ').append(Math.round(a * 100)).append(' ').append(Math.round(b * 100)).append(' ').append(Math.round(c * 100)).append(' ').append(Math.round(d * 100)).append('\n'); }
  public void glClearDepthf(float a) { log.append("ClearDepthf").append(' ').append(Math.round(a * 100)).append('\n'); }
  public void glClearStencil(int a) { log.append("ClearStencil").append(' ').append(a).append('\n'); }
  public void glColorMask(boolean a, boolean b, boolean c, boolean d) { log.append("ColorMask").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(' ').append(d).append('\n'); }
  public void glCompressedTexImage2D(int a, int b, int c, int d, int e, int f, int g, Buffer h) { log.append("CompressedTexImage2D").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(' ').append(d).append(' ').append(e).append(' ').append(f).append(' ').append(g).append(" buffer").append('\n'); }
  public void glCompressedTexSubImage2D(int a, int b, int c, int d, int e, int f, int g, int h, Buffer i) { log.append("CompressedTexSubImage2D").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(' ').append(d).append(' ').append(e).append(' ').append(f).append(' ').append(g).append(' ').append(h).append(" buffer").append('\n'); }
  public void glCopyTexImage2D(int a, int b, int c, int d, int e, int f, int g, int h) { log.append("CopyTexImage2D").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(' ').append(d).append(' ').append(e).append(' ').append(f).append(' ').append(g).append(' ').append(h).append('\n'); }
  public void glCopyTexSubImage2D(int a, int b, int c, int d, int e, int f, int g, int h) { log.append("CopyTexSubImage2D").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(' ').append(d).append(' ').append(e).append(' ').append(f).append(' ').append(g).append(' ').append(h).append('\n'); }
  public void glCullFace(int a) { log.append("CullFace").append(' ').append(a).append('\n'); }
  public void glDeleteTextures(int a, IntBuffer b) { log.append("DeleteTextures").append(' ').append(a).append(" buffer").append('\n'); }
  public void glDeleteTexture(int a) { log.append("DeleteTexture").append(' ').append(a).append('\n'); }
  public void glDepthFunc(int a) { log.append("DepthFunc").append(' ').append(a).append('\n'); }
  public void glDepthMask(boolean a) { log.append("DepthMask").append(' ').append(a).append('\n'); }
  public void glDepthRangef(float a, float b) { log.append("DepthRangef").append(' ').append(Math.round(a * 100)).append(' ').append(Math.round(b * 100)).append('\n'); }
  public void glDisable(int a) { log.append("Disable").append(' ').append(a).append('\n'); }
  public void glDrawArrays(int a, int b, int c) { log.append("DrawArrays").append(' ').append(a).append(' ').append(b).append(' ').append(c).append('\n'); }
  public void glDrawElements(int a, int b, int c, Buffer d) { log.append("DrawElements").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(" buffer").append('\n'); }
  public void glEnable(int a) { log.append("Enable").append(' ').append(a).append('\n'); }
  public void glFinish() { log.append("Finish").append('\n'); }
  public void glFlush() { log.append("Flush").append('\n'); }
  public void glFrontFace(int a) { log.append("FrontFace").append(' ').append(a).append('\n'); }
  public void glGenTextures(int a, IntBuffer b) { log.append("GenTextures").append(' ').append(a).append(" buffer").append('\n'); }
  public int glGenTexture() { log.append("GenTexture").append('\n'); return ++made; }
  public int glGetError() { log.append("GetError").append('\n'); return 0; }
  public void glGetIntegerv(int a, IntBuffer b) { b.put(0, 8); }
  public String glGetString(int a) { log.append("GetString").append(' ').append(a).append('\n'); return ""; }
  public void glHint(int a, int b) { log.append("Hint").append(' ').append(a).append(' ').append(b).append('\n'); }
  public void glLineWidth(float a) { log.append("LineWidth").append(' ').append(Math.round(a * 100)).append('\n'); }
  public void glPixelStorei(int a, int b) { log.append("PixelStorei").append(' ').append(a).append(' ').append(b).append('\n'); }
  public void glPolygonOffset(float a, float b) { log.append("PolygonOffset").append(' ').append(Math.round(a * 100)).append(' ').append(Math.round(b * 100)).append('\n'); }
  public void glReadPixels(int a, int b, int c, int d, int e, int f, Buffer g) { log.append("ReadPixels").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(' ').append(d).append(' ').append(e).append(' ').append(f).append(" buffer").append('\n'); }
  public void glScissor(int a, int b, int c, int d) { log.append("Scissor").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(' ').append(d).append('\n'); }
  public void glStencilFunc(int a, int b, int c) { log.append("StencilFunc").append(' ').append(a).append(' ').append(b).append(' ').append(c).append('\n'); }
  public void glStencilMask(int a) { log.append("StencilMask").append(' ').append(a).append('\n'); }
  public void glStencilOp(int a, int b, int c) { log.append("StencilOp").append(' ').append(a).append(' ').append(b).append(' ').append(c).append('\n'); }
  public void glTexImage2D(int a, int b, int c, int d, int e, int f, int g, int h, Buffer i) { log.append("TexImage2D").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(' ').append(d).append(' ').append(e).append(' ').append(f).append(' ').append(g).append(' ').append(h).append(" buffer").append('\n'); }
  public void glTexParameterf(int a, int b, float c) { log.append("TexParameterf").append(' ').append(a).append(' ').append(b).append(' ').append(Math.round(c * 100)).append('\n'); }
  public void glTexSubImage2D(int a, int b, int c, int d, int e, int f, int g, int h, Buffer i) { log.append("TexSubImage2D").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(' ').append(d).append(' ').append(e).append(' ').append(f).append(' ').append(g).append(' ').append(h).append(" buffer").append('\n'); }
  public void glViewport(int a, int b, int c, int d) { log.append("Viewport").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(' ').append(d).append('\n'); }
  public void glAttachShader(int a, int b) { log.append("AttachShader").append(' ').append(a).append(' ').append(b).append('\n'); }
  public void glBindAttribLocation(int a, int b, String c) { log.append("BindAttribLocation").append(' ').append(a).append(' ').append(b).append(' ').append(c).append('\n'); }
  public void glBindBuffer(int a, int b) { log.append("BindBuffer").append(' ').append(a).append(' ').append(b).append('\n'); }
  public void glBindFramebuffer(int a, int b) { log.append("BindFramebuffer").append(' ').append(a).append(' ').append(b).append('\n'); }
  public void glBindRenderbuffer(int a, int b) { log.append("BindRenderbuffer").append(' ').append(a).append(' ').append(b).append('\n'); }
  public void glBlendColor(float a, float b, float c, float d) { log.append("BlendColor").append(' ').append(Math.round(a * 100)).append(' ').append(Math.round(b * 100)).append(' ').append(Math.round(c * 100)).append(' ').append(Math.round(d * 100)).append('\n'); }
  public void glBlendEquation(int a) { log.append("BlendEquation").append(' ').append(a).append('\n'); }
  public void glBlendEquationSeparate(int a, int b) { log.append("BlendEquationSeparate").append(' ').append(a).append(' ').append(b).append('\n'); }
  public void glBlendFuncSeparate(int a, int b, int c, int d) { log.append("BlendFuncSeparate").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(' ').append(d).append('\n'); }
  public void glBufferData(int a, int b, Buffer c, int d) { log.append("BufferData").append(' ').append(a).append(' ').append(b).append(" buffer").append(' ').append(d).append('\n'); }
  public void glBufferSubData(int a, int b, int c, Buffer d) { log.append("BufferSubData").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(" buffer").append('\n'); }
  public int glCheckFramebufferStatus(int a) { log.append("CheckFramebufferStatus").append(' ').append(a).append('\n'); return 0; }
  public void glCompileShader(int a) { log.append("CompileShader").append(' ').append(a).append('\n'); }
  public int glCreateProgram() { log.append("CreateProgram").append('\n'); return ++made; }
  public int glCreateShader(int a) { log.append("CreateShader").append(' ').append(a).append('\n'); return ++made; }
  public void glDeleteBuffer(int a) { log.append("DeleteBuffer").append(' ').append(a).append('\n'); }
  public void glDeleteBuffers(int a, IntBuffer b) { log.append("DeleteBuffers").append(' ').append(a).append(" buffer").append('\n'); }
  public void glDeleteFramebuffer(int a) { log.append("DeleteFramebuffer").append(' ').append(a).append('\n'); }
  public void glDeleteFramebuffers(int a, IntBuffer b) { log.append("DeleteFramebuffers").append(' ').append(a).append(" buffer").append('\n'); }
  public void glDeleteProgram(int a) { log.append("DeleteProgram").append(' ').append(a).append('\n'); }
  public void glDeleteRenderbuffer(int a) { log.append("DeleteRenderbuffer").append(' ').append(a).append('\n'); }
  public void glDeleteRenderbuffers(int a, IntBuffer b) { log.append("DeleteRenderbuffers").append(' ').append(a).append(" buffer").append('\n'); }
  public void glDeleteShader(int a) { log.append("DeleteShader").append(' ').append(a).append('\n'); }
  public void glDetachShader(int a, int b) { log.append("DetachShader").append(' ').append(a).append(' ').append(b).append('\n'); }
  public void glDisableVertexAttribArray(int a) { log.append("DisableVertexAttribArray").append(' ').append(a).append('\n'); }
  public void glDrawElements(int a, int b, int c, int d) { log.append("DrawElements").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(' ').append(d).append('\n'); }
  public void glEnableVertexAttribArray(int a) { log.append("EnableVertexAttribArray").append(' ').append(a).append('\n'); }
  public void glFramebufferRenderbuffer(int a, int b, int c, int d) { log.append("FramebufferRenderbuffer").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(' ').append(d).append('\n'); }
  public void glFramebufferTexture2D(int a, int b, int c, int d, int e) { log.append("FramebufferTexture2D").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(' ').append(d).append(' ').append(e).append('\n'); }
  public int glGenBuffer() { log.append("GenBuffer").append('\n'); return ++made; }
  public void glGenBuffers(int a, IntBuffer b) { log.append("GenBuffers").append(' ').append(a).append(" buffer").append('\n'); }
  public void glGenerateMipmap(int a) { log.append("GenerateMipmap").append(' ').append(a).append('\n'); }
  public int glGenFramebuffer() { log.append("GenFramebuffer").append('\n'); return 0; }
  public void glGenFramebuffers(int a, IntBuffer b) { log.append("GenFramebuffers").append(' ').append(a).append(" buffer").append('\n'); }
  public int glGenRenderbuffer() { log.append("GenRenderbuffer").append('\n'); return 0; }
  public void glGenRenderbuffers(int a, IntBuffer b) { log.append("GenRenderbuffers").append(' ').append(a).append(" buffer").append('\n'); }
  public String glGetActiveAttrib(int a, int b, IntBuffer c, IntBuffer d) { log.append("GetActiveAttrib").append(' ').append(a).append(' ').append(b).append(" buffer").append(" buffer").append('\n'); return ""; }
  public String glGetActiveUniform(int a, int b, IntBuffer c, IntBuffer d) { log.append("GetActiveUniform").append(' ').append(a).append(' ').append(b).append(" buffer").append(" buffer").append('\n'); return ""; }
  public void glGetAttachedShaders(int a, int b, Buffer c, IntBuffer d) { log.append("GetAttachedShaders").append(' ').append(a).append(' ').append(b).append(" buffer").append(" buffer").append('\n'); }
  public int glGetAttribLocation(int a, String b) { return b.length(); }
  public void glGetBooleanv(int a, Buffer b) { log.append("GetBooleanv").append(' ').append(a).append(" buffer").append('\n'); }
  public void glGetBufferParameteriv(int a, int b, IntBuffer c) { log.append("GetBufferParameteriv").append(' ').append(a).append(' ').append(b).append(" buffer").append('\n'); }
  public void glGetFloatv(int a, FloatBuffer b) { log.append("GetFloatv").append(' ').append(a).append(" buffer").append('\n'); }
  public void glGetFramebufferAttachmentParameteriv(int a, int b, int c, IntBuffer d) { log.append("GetFramebufferAttachmentParameteriv").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(" buffer").append('\n'); }
  public void glGetProgramiv(int a, int b, IntBuffer c) { c.put(0, b == GL20.GL_COMPILE_STATUS || b == GL20.GL_LINK_STATUS ? 1 : 0); }
  public String glGetProgramInfoLog(int a) { log.append("GetProgramInfoLog").append(' ').append(a).append('\n'); return ""; }
  public void glGetRenderbufferParameteriv(int a, int b, IntBuffer c) { log.append("GetRenderbufferParameteriv").append(' ').append(a).append(' ').append(b).append(" buffer").append('\n'); }
  public void glGetShaderiv(int a, int b, IntBuffer c) { c.put(0, b == GL20.GL_COMPILE_STATUS || b == GL20.GL_LINK_STATUS ? 1 : 0); }
  public String glGetShaderInfoLog(int a) { log.append("GetShaderInfoLog").append(' ').append(a).append('\n'); return ""; }
  public void glGetShaderPrecisionFormat(int a, int b, IntBuffer c, IntBuffer d) { log.append("GetShaderPrecisionFormat").append(' ').append(a).append(' ').append(b).append(" buffer").append(" buffer").append('\n'); }
  public void glGetTexParameterfv(int a, int b, FloatBuffer c) { log.append("GetTexParameterfv").append(' ').append(a).append(' ').append(b).append(" buffer").append('\n'); }
  public void glGetTexParameteriv(int a, int b, IntBuffer c) { log.append("GetTexParameteriv").append(' ').append(a).append(' ').append(b).append(" buffer").append('\n'); }
  public void glGetUniformfv(int a, int b, FloatBuffer c) { log.append("GetUniformfv").append(' ').append(a).append(' ').append(b).append(" buffer").append('\n'); }
  public void glGetUniformiv(int a, int b, IntBuffer c) { log.append("GetUniformiv").append(' ').append(a).append(' ').append(b).append(" buffer").append('\n'); }
  public int glGetUniformLocation(int a, String b) { return place(b); }
  public void glGetVertexAttribfv(int a, int b, FloatBuffer c) { log.append("GetVertexAttribfv").append(' ').append(a).append(' ').append(b).append(" buffer").append('\n'); }
  public void glGetVertexAttribiv(int a, int b, IntBuffer c) { log.append("GetVertexAttribiv").append(' ').append(a).append(' ').append(b).append(" buffer").append('\n'); }
  public void glGetVertexAttribPointerv(int a, int b, Buffer c) { log.append("GetVertexAttribPointerv").append(' ').append(a).append(' ').append(b).append(" buffer").append('\n'); }
  public boolean glIsBuffer(int a) { log.append("IsBuffer").append(' ').append(a).append('\n'); return false; }
  public boolean glIsEnabled(int a) { log.append("IsEnabled").append(' ').append(a).append('\n'); return false; }
  public boolean glIsFramebuffer(int a) { log.append("IsFramebuffer").append(' ').append(a).append('\n'); return false; }
  public boolean glIsProgram(int a) { log.append("IsProgram").append(' ').append(a).append('\n'); return false; }
  public boolean glIsRenderbuffer(int a) { log.append("IsRenderbuffer").append(' ').append(a).append('\n'); return false; }
  public boolean glIsShader(int a) { log.append("IsShader").append(' ').append(a).append('\n'); return false; }
  public boolean glIsTexture(int a) { log.append("IsTexture").append(' ').append(a).append('\n'); return false; }
  public void glLinkProgram(int a) { log.append("LinkProgram").append(' ').append(a).append('\n'); }
  public void glReleaseShaderCompiler() { log.append("ReleaseShaderCompiler").append('\n'); }
  public void glRenderbufferStorage(int a, int b, int c, int d) { log.append("RenderbufferStorage").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(' ').append(d).append('\n'); }
  public void glSampleCoverage(float a, boolean b) { log.append("SampleCoverage").append(' ').append(Math.round(a * 100)).append(' ').append(b).append('\n'); }
  public void glShaderBinary(int a, IntBuffer b, int c, Buffer d, int e) { log.append("ShaderBinary").append(' ').append(a).append(" buffer").append(' ').append(c).append(" buffer").append(' ').append(e).append('\n'); }
  public void glShaderSource(int a, String b) {  }
  public void glStencilFuncSeparate(int a, int b, int c, int d) { log.append("StencilFuncSeparate").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(' ').append(d).append('\n'); }
  public void glStencilMaskSeparate(int a, int b) { log.append("StencilMaskSeparate").append(' ').append(a).append(' ').append(b).append('\n'); }
  public void glStencilOpSeparate(int a, int b, int c, int d) { log.append("StencilOpSeparate").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(' ').append(d).append('\n'); }
  public void glTexParameterfv(int a, int b, FloatBuffer c) { log.append("TexParameterfv").append(' ').append(a).append(' ').append(b).append(" buffer").append('\n'); }
  public void glTexParameteri(int a, int b, int c) { log.append("TexParameteri").append(' ').append(a).append(' ').append(b).append(' ').append(c).append('\n'); }
  public void glTexParameteriv(int a, int b, IntBuffer c) { log.append("TexParameteriv").append(' ').append(a).append(' ').append(b).append(" buffer").append('\n'); }
  public void glUniform1f(int a, float b) { log.append("Uniform1f").append(' ').append(a).append(' ').append(Math.round(b * 100)).append('\n'); }
  public void glUniform1fv(int a, int b, FloatBuffer c) { log.append("Uniform1fv").append(' ').append(a).append(' ').append(b).append(" buffer").append('\n'); }
  public void glUniform1fv(int a, int b, float[] c, int d) { log.append("Uniform1fv").append(' ').append(a).append(' ').append(b).append(hundredths(c)).append(' ').append(d).append('\n'); }
  public void glUniform1i(int a, int b) { log.append("Uniform1i").append(' ').append(a).append(' ').append(b).append('\n'); }
  public void glUniform1iv(int a, int b, IntBuffer c) { log.append("Uniform1iv").append(' ').append(a).append(' ').append(b).append(" buffer").append('\n'); }
  public void glUniform1iv(int a, int b, int[] c, int d) { log.append("Uniform1iv").append(' ').append(a).append(' ').append(b).append(' ').append(c.length).append(' ').append(d).append('\n'); }
  public void glUniform2f(int a, float b, float c) { log.append("Uniform2f").append(' ').append(a).append(' ').append(Math.round(b * 100)).append(' ').append(Math.round(c * 100)).append('\n'); }
  public void glUniform2fv(int a, int b, FloatBuffer c) { log.append("Uniform2fv").append(' ').append(a).append(' ').append(b).append(" buffer").append('\n'); }
  public void glUniform2fv(int a, int b, float[] c, int d) { log.append("Uniform2fv").append(' ').append(a).append(' ').append(b).append(hundredths(c)).append(' ').append(d).append('\n'); }
  public void glUniform2i(int a, int b, int c) { log.append("Uniform2i").append(' ').append(a).append(' ').append(b).append(' ').append(c).append('\n'); }
  public void glUniform2iv(int a, int b, IntBuffer c) { log.append("Uniform2iv").append(' ').append(a).append(' ').append(b).append(" buffer").append('\n'); }
  public void glUniform2iv(int a, int b, int[] c, int d) { log.append("Uniform2iv").append(' ').append(a).append(' ').append(b).append(' ').append(c.length).append(' ').append(d).append('\n'); }
  public void glUniform3f(int a, float b, float c, float d) { log.append("Uniform3f").append(' ').append(a).append(' ').append(Math.round(b * 100)).append(' ').append(Math.round(c * 100)).append(' ').append(Math.round(d * 100)).append('\n'); }
  public void glUniform3fv(int a, int b, FloatBuffer c) { log.append("Uniform3fv").append(' ').append(a).append(' ').append(b).append(" buffer").append('\n'); }
  public void glUniform3fv(int a, int b, float[] c, int d) { log.append("Uniform3fv").append(' ').append(a).append(' ').append(b).append(hundredths(c)).append(' ').append(d).append('\n'); }
  public void glUniform3i(int a, int b, int c, int d) { log.append("Uniform3i").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(' ').append(d).append('\n'); }
  public void glUniform3iv(int a, int b, IntBuffer c) { log.append("Uniform3iv").append(' ').append(a).append(' ').append(b).append(" buffer").append('\n'); }
  public void glUniform3iv(int a, int b, int[] c, int d) { log.append("Uniform3iv").append(' ').append(a).append(' ').append(b).append(' ').append(c.length).append(' ').append(d).append('\n'); }
  public void glUniform4f(int a, float b, float c, float d, float e) { log.append("Uniform4f").append(' ').append(a).append(' ').append(Math.round(b * 100)).append(' ').append(Math.round(c * 100)).append(' ').append(Math.round(d * 100)).append(' ').append(Math.round(e * 100)).append('\n'); }
  public void glUniform4fv(int a, int b, FloatBuffer c) { log.append("Uniform4fv").append(' ').append(a).append(' ').append(b).append(" buffer").append('\n'); }
  public void glUniform4fv(int a, int b, float[] c, int d) { log.append("Uniform4fv").append(' ').append(a).append(' ').append(b).append(hundredths(c)).append(' ').append(d).append('\n'); }
  public void glUniform4i(int a, int b, int c, int d, int e) { log.append("Uniform4i").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(' ').append(d).append(' ').append(e).append('\n'); }
  public void glUniform4iv(int a, int b, IntBuffer c) { log.append("Uniform4iv").append(' ').append(a).append(' ').append(b).append(" buffer").append('\n'); }
  public void glUniform4iv(int a, int b, int[] c, int d) { log.append("Uniform4iv").append(' ').append(a).append(' ').append(b).append(' ').append(c.length).append(' ').append(d).append('\n'); }
  public void glUniformMatrix2fv(int a, int b, boolean c, FloatBuffer d) { log.append("UniformMatrix2fv").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(" buffer").append('\n'); }
  public void glUniformMatrix2fv(int a, int b, boolean c, float[] d, int e) { log.append("UniformMatrix2fv").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(hundredths(d)).append(' ').append(e).append('\n'); }
  public void glUniformMatrix3fv(int a, int b, boolean c, FloatBuffer d) { log.append("UniformMatrix3fv").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(" buffer").append('\n'); }
  public void glUniformMatrix3fv(int a, int b, boolean c, float[] d, int e) { log.append("UniformMatrix3fv").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(hundredths(d)).append(' ').append(e).append('\n'); }
  public void glUniformMatrix4fv(int a, int b, boolean c, FloatBuffer d) { log.append("UniformMatrix4fv").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(" buffer").append('\n'); }
  public void glUniformMatrix4fv(int a, int b, boolean c, float[] d, int e) { log.append("UniformMatrix4fv").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(hundredths(d)).append(' ').append(e).append('\n'); }
  public void glUseProgram(int a) { log.append("UseProgram").append(' ').append(a).append('\n'); }
  public void glValidateProgram(int a) { log.append("ValidateProgram").append(' ').append(a).append('\n'); }
  public void glVertexAttrib1f(int a, float b) { log.append("VertexAttrib1f").append(' ').append(a).append(' ').append(Math.round(b * 100)).append('\n'); }
  public void glVertexAttrib1fv(int a, FloatBuffer b) { log.append("VertexAttrib1fv").append(' ').append(a).append(" buffer").append('\n'); }
  public void glVertexAttrib2f(int a, float b, float c) { log.append("VertexAttrib2f").append(' ').append(a).append(' ').append(Math.round(b * 100)).append(' ').append(Math.round(c * 100)).append('\n'); }
  public void glVertexAttrib2fv(int a, FloatBuffer b) { log.append("VertexAttrib2fv").append(' ').append(a).append(" buffer").append('\n'); }
  public void glVertexAttrib3f(int a, float b, float c, float d) { log.append("VertexAttrib3f").append(' ').append(a).append(' ').append(Math.round(b * 100)).append(' ').append(Math.round(c * 100)).append(' ').append(Math.round(d * 100)).append('\n'); }
  public void glVertexAttrib3fv(int a, FloatBuffer b) { log.append("VertexAttrib3fv").append(' ').append(a).append(" buffer").append('\n'); }
  public void glVertexAttrib4f(int a, float b, float c, float d, float e) { log.append("VertexAttrib4f").append(' ').append(a).append(' ').append(Math.round(b * 100)).append(' ').append(Math.round(c * 100)).append(' ').append(Math.round(d * 100)).append(' ').append(Math.round(e * 100)).append('\n'); }
  public void glVertexAttrib4fv(int a, FloatBuffer b) { log.append("VertexAttrib4fv").append(' ').append(a).append(" buffer").append('\n'); }
  public void glVertexAttribPointer(int a, int b, int c, boolean d, int e, Buffer f) { log.append("VertexAttribPointer").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(' ').append(d).append(' ').append(e).append(" buffer").append('\n'); }
  public void glVertexAttribPointer(int a, int b, int c, boolean d, int e, int f) { log.append("VertexAttribPointer").append(' ').append(a).append(' ').append(b).append(' ').append(c).append(' ').append(d).append(' ').append(e).append(' ').append(f).append('\n'); }
}
