package net.zerix.client.config;

/** Immutable client settings with ZERIX red/green defaults. */
public final class ClientConfig {
    private final boolean keystrokes, cps, fps, ping, coordinates, customCrosshair, fullbright;
    private final int red, green;
    public ClientConfig(boolean keystrokes, boolean cps, boolean fps, boolean ping, boolean coordinates,
                        boolean customCrosshair, boolean fullbright, int red, int green) {
        this.keystrokes=keystrokes; this.cps=cps; this.fps=fps; this.ping=ping;
        this.coordinates=coordinates; this.customCrosshair=customCrosshair; this.fullbright=fullbright;
        this.red=clamp(red); this.green=clamp(green);
    }
    public static ClientConfig defaults() { return new ClientConfig(true,true,true,true,true,false,false,220,42); }
    private static int clamp(int n) { return Math.max(0,Math.min(255,n)); }
    public boolean isKeystrokesEnabled(){return keystrokes;} public boolean isCpsEnabled(){return cps;}
    public boolean isFpsEnabled(){return fps;} public boolean isPingEnabled(){return ping;}
    public boolean isCoordinatesEnabled(){return coordinates;} public boolean isCustomCrosshairEnabled(){return customCrosshair;}
    public boolean isFullbrightEnabled(){return fullbright;} public int getRed(){return red;} public int getGreen(){return green;}
}
