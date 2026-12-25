package net.zerix.client.ui;
import java.io.*;
import java.util.*;
public final class ModulePreferences {
  private final File file; private final Properties values=new Properties();
  public ModulePreferences(){this(new File(System.getProperty("user.home"),".zerix/modules.properties"));}
  public ModulePreferences(File file){this.file=file;if(file.isFile())try(InputStream in=new FileInputStream(file)){values.load(in);}catch(IOException ignored){}}
  public boolean isEnabled(String name){return Boolean.parseBoolean(values.getProperty(name+".enabled","false"));}
  public void setEnabled(String name,boolean enabled){values.setProperty(name+".enabled",Boolean.toString(enabled));save();}
  public String get(String key,String fallback){return values.getProperty(key,fallback);}
  public void set(String key,String value){values.setProperty(key,value);save();}
  private void save(){File parent=file.getParentFile();if(parent!=null&&!parent.exists())parent.mkdirs();try(OutputStream out=new FileOutputStream(file)){values.store(out,"ZERIX module preferences");}catch(IOException e){throw new IllegalStateException("Could not save module preferences",e);}}
}
