package net.zerix.client.config;

import java.io.*;
import java.util.Properties;

/** Persists ZERIX settings in a simple properties file. */
public final class PropertiesConfigStore implements ConfigStore {
    private final File file;
    public PropertiesConfigStore(File file) { if (file == null) throw new IllegalArgumentException("file"); this.file = file; }
    @Override public ClientConfig load() {
        if (!file.isFile()) return ClientConfig.defaults();
        Properties p = new Properties();
        try (InputStream in = new FileInputStream(file)) { p.load(in); }
        catch (IOException e) { return ClientConfig.defaults(); }
        ClientConfig d = ClientConfig.defaults();
        return new ClientConfig(bool(p,"keystrokes",d.isKeystrokesEnabled()), bool(p,"cps",d.isCpsEnabled()),
            bool(p,"fps",d.isFpsEnabled()), bool(p,"ping",d.isPingEnabled()),
            bool(p,"coordinates",d.isCoordinatesEnabled()), bool(p,"crosshair",d.isCustomCrosshairEnabled()),
            bool(p,"fullbright",d.isFullbrightEnabled()), integer(p,"red",d.getRed()), integer(p,"green",d.getGreen()));
    }
    @Override public void save(ClientConfig c) {
        Properties p = new Properties();
        p.setProperty("keystrokes", Boolean.toString(c.isKeystrokesEnabled()));
        p.setProperty("cps", Boolean.toString(c.isCpsEnabled()));
        p.setProperty("fps", Boolean.toString(c.isFpsEnabled()));
        p.setProperty("ping", Boolean.toString(c.isPingEnabled()));
        p.setProperty("coordinates", Boolean.toString(c.isCoordinatesEnabled()));
        p.setProperty("crosshair", Boolean.toString(c.isCustomCrosshairEnabled()));
        p.setProperty("fullbright", Boolean.toString(c.isFullbrightEnabled()));
        p.setProperty("red", Integer.toString(c.getRed()));
        p.setProperty("green", Integer.toString(c.getGreen()));
        File parent=file.getParentFile(); if(parent!=null && !parent.exists()) parent.mkdirs();
        try (OutputStream out = new FileOutputStream(file)) { p.store(out, "ZERIX CLIENT settings"); }
        catch (IOException e) { throw new IllegalStateException("Could not save ZERIX settings", e); }
    }
    private static boolean bool(Properties p,String k,boolean d){return Boolean.parseBoolean(p.getProperty(k,Boolean.toString(d)));}
    private static int integer(Properties p,String k,int d){try{return Integer.parseInt(p.getProperty(k,Integer.toString(d)));}catch(NumberFormatException e){return d;}}
}
