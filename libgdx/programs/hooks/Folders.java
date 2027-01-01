package hooks;

import com.badlogic.gdx.Files;
import com.badlogic.gdx.files.FileHandle;

/** Files of a program that reads none. libGDX only asks whether there are any. */
class Folders implements Files {
  public FileHandle getFileHandle(String path, FileType type) { return null; }
  public FileHandle classpath(String path) { return null; }
  public FileHandle internal(String path) { return null; }
  public FileHandle external(String path) { return null; }
  public FileHandle absolute(String path) { return null; }
  public FileHandle local(String path) { return null; }
  public String getExternalStoragePath() { return ""; }
  public boolean isExternalStorageAvailable() { return false; }
  public String getLocalStoragePath() { return ""; }
  public boolean isLocalStorageAvailable() { return false; }
}
