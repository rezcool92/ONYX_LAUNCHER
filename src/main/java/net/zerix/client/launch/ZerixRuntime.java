package net.zerix.client.launch;

import java.io.*;
import java.lang.reflect.*;
import java.util.*;

/** In-game ZERIX UI/runtime for Minecraft 1.8.9. Uses reflection to avoid bundling game classes. */
public final class ZerixRuntime {
    private static File gameDirectory, configFile;
    private static boolean loaded, menuOpen, previousRightShift, previousLeftMouse, previousRightMouse;
    private static boolean keystrokes=true, cps=true, fps=true, coordinates=true, fullbright=false, crosshair=false;
    private static boolean originalGammaCaptured;
    private static float originalGamma=1.0F;
    private static long lastRightClick;
    private static final Deque<Long> leftClicks=new ArrayDeque<Long>(), rightClicks=new ArrayDeque<Long>();
    private static int page=0;
    private static final String[] PAGES={"HOME","HUD","VISUAL","SETTINGS"};
    private static final int RED=0xFFE53945, GREEN=0xFF39D98A, WHITE=0xFFF2F4F7;
    private static final int PANEL=0xF0181B22, PANEL2=0xF0252932, MUTED=0xFF9AA3AF;

    private ZerixRuntime() {}
    public static void setGameDirectory(File directory) { gameDirectory=directory; configFile=directory==null?null:new File(directory,"config/zerix.properties"); }

    public static void onTick(Object minecraft) {
        loadConfig();
        boolean shift=keyDown(54);
        if(shift && !previousRightShift) menuOpen=!menuOpen;
        previousRightShift=shift;
        long now=System.currentTimeMillis();
        boolean left=mouseDown(0), right=mouseDown(1);
        if(left && !previousLeftMouse) {
            leftClicks.addLast(Long.valueOf(now));
            if(menuOpen) handleMenuClick(minecraft);
        }
        if(right && !previousRightMouse) rightClicks.addLast(Long.valueOf(now));
        previousLeftMouse=left; previousRightMouse=right;
        trim(leftClicks,now); trim(rightClicks,now);
        applyFullbright(minecraft);
    }

    public static void onRender(Object guiIngame) {
        try {
            Object mc=readField(guiIngame,"mc","field_73839_d");
            if(mc==null) return;
            Object font=readField(mc,"fontRendererObj","field_71466_p");
            if(font==null) return;
            int[] size=scaledSize(mc);
            int sw=size[0], sh=size[1], y=8;
            if(fps){text(font,"FPS  "+fps(),8,y,GREEN);y+=12;}
            if(cps){text(font,"CPS  "+leftClicks.size()+" / "+rightClicks.size(),8,y,WHITE);y+=12;}
            if(coordinates){
                Object player=readField(mc,"thePlayer","field_71439_g");
                if(player!=null){
                    double x=num(readField(player,"posX","field_70165_t"));
                    double yy=num(readField(player,"posY","field_70163_u"));
                    double z=num(readField(player,"posZ","field_70161_v"));
                    text(font,String.format(Locale.US,"XYZ  %.1f  %.1f  %.1f",x,yy,z),8,y,WHITE);
                }
            }
            if(keystrokes) drawKeystrokes(font,8,sh-65);
            if(crosshair) drawCrosshair(sw/2,sh/2);
            if(menuOpen) drawMenu(mc,font,sw,sh);
        } catch(Throwable ignored) { }
    }

    private static void drawMenu(Object mc,Object font,int sw,int sh) throws Exception {
        int w=Math.min(500,sw-24), h=Math.min(300,sh-24), x=(sw-w)/2, y=(sh-h)/2;
        rect(x,y,x+w,y+h,PANEL);
        rect(x,y,x+w,y+42,0xFF11141A);
        rect(x,y,x+3,y+h,RED);
        text(font,"Z",x+16,y+12,RED);
        text(font,"ZERIX",x+34,y+10,WHITE);
        text(font,"CLIENT  /  1.8.9",x+91,y+14,MUTED);
        text(font,"RIGHT SHIFT  ·  CLOSE",x+w-148,y+15,GREEN);
        rect(x+12,y+52,x+118,y+h-12,PANEL2);
        for(int i=0;i<PAGES.length;i++){
            int iy=y+62+i*43;
            boolean selected=page==i;
            if(selected) rect(x+16,iy-5,x+114,iy+31,0xFF34303A);
            icon(x+25,iy+2,i,selected?RED:GREEN);
            text(font,PAGES[i],x+49,iy+8,selected?WHITE:MUTED);
        }
        int rx=x+135, ry=y+58;
        text(font,page==0?"WELCOME TO ZERIX":PAGES[page],rx,ry,RED);
        text(font,"Custom interface  •  Red / Green",rx,ry+16,MUTED);
        String[][] rows;
        if(page==1) rows=new String[][]{{"Keystrokes",String.valueOf(keystrokes)},{"CPS Counter",String.valueOf(cps)},{"FPS Counter",String.valueOf(fps)},{"Coordinates",String.valueOf(coordinates)}};
        else if(page==2) rows=new String[][]{{"Fullbright",String.valueOf(fullbright)},{"Custom Crosshair",String.valueOf(crosshair)}};
        else if(page==3) rows=new String[][]{{"Theme","ZERIX RED / GREEN"},{"Menu Key","RIGHT SHIFT"},{"Config","SAVED LOCALLY"}};
        else rows=new String[][]{{"HUD Widgets","Configure live overlays"},{"Visuals","Fullbright and crosshair"},{"Settings","Persistent client settings"}};
        for(int i=0;i<rows.length;i++){
            int yy=ry+42+i*39;
            rect(rx,yy, x+w-16, yy+31,PANEL2);
            icon(rx+9,yy+8,i+page, GREEN);
            text(font,rows[i][0],rx+31,yy+5,WHITE);
            String value=rows[i][1];
            if("true".equals(value)) value="ON";
            if("false".equals(value)) value="OFF";
            text(font,value, x+w-104,yy+6,("ON".equals(value)||value.startsWith("SAVED"))?GREEN:MUTED);
        }
        text(font,"ZERIX  •  IN-GAME CONTROL CENTER",rx,y+h-25,MUTED);
    }

    private static void handleMenuClick(Object mc) {
        int[] s=scaledSize(mc); int sw=s[0], sh=s[1], w=Math.min(500,sw-24), h=Math.min(300,sh-24), x=(sw-w)/2, y=(sh-h)/2;
        int mx=mouseX(mc,sw), my=mouseY(mc,sh);
        if(mx<x || mx>x+w || my<y || my>y+h) return;
        for(int i=0;i<PAGES.length;i++) {
            int iy=y+62+i*43;
            if(mx>=x+12 && mx<=x+122 && my>=iy-7 && my<=iy+34){page=i;return;}
        }
        int ry=y+58+42;
        int row=(my-ry)/39;
        if(my<ry || row<0) return;
        if(page==1) {
            if(row==0)keystrokes=!keystrokes; else if(row==1)cps=!cps; else if(row==2)fps=!fps; else if(row==3)coordinates=!coordinates; else return;
            saveConfig();
        } else if(page==2) {
            if(row==0)fullbright=!fullbright; else if(row==1)crosshair=!crosshair; else return;
            saveConfig();
        }
    }

    private static void drawKeystrokes(Object font,int x,int y) throws Exception {
        keyBox(font,x+18,y,22,18,"W",17);
        keyBox(font,x,y+21,22,18,"A",30);
        keyBox(font,x+25,y+21,22,18,"S",31);
        keyBox(font,x+50,y+21,22,18,"D",32);
        mouseBox(font,x,y+43,35,17,"LMB",0);
        mouseBox(font,x+39,y+43,35,17,"RMB",1);
    }
    private static void keyBox(Object font,int x,int y,int w,int h,String label,int key) throws Exception {
        boolean down=keyDown(key); rect(x,y,x+w,y+h,down?RED:0x00000000); outline(x,y,x+w,y+h,0xFFFFFFFF);
        text(font,label,x+7,y+5,down?GREEN:WHITE);
    }
    private static void mouseBox(Object font,int x,int y,int w,int h,String label,int button) throws Exception {
        boolean down=mouseDown(button); rect(x,y,x+w,y+h,down?RED:0x00000000); outline(x,y,x+w,y+h,0xFFFFFFFF);
        text(font,label,x+5,y+5,down?GREEN:WHITE);
    }
    private static void icon(int x,int y,int type,int color) throws Exception {
        // Small original vector glyphs, drawn with Minecraft's GUI primitive.
        if(type%4==0){rect(x,y+3,x+14,y+5,color);rect(x,y+8,x+14,y+10,color);rect(x,y+13,x+14,y+15,color);}
        else if(type%4==1){rect(x,y+2,x+4,y+16,color);rect(x+5,y+2,x+9,y+16,color);rect(x+10,y+2,x+14,y+16,color);}
        else if(type%4==2){rect(x+2,y+2,x+12,y+4,color);rect(x+6,y+4,x+8,y+14,color);rect(x+2,y+14,x+12,y+16,color);}
        else {rect(x+2,y+2,x+14,y+4,color);rect(x+2,y+2,x+4,y+16,color);rect(x+12,y+2,x+14,y+16,color);rect(x+2,y+14,x+14,y+16,color);}
    }
    private static void drawCrosshair(int cx,int cy) throws Exception {rect(cx-7,cy,cx-2,cy+1,GREEN);rect(cx+2,cy,cx+7,cy+1,GREEN);rect(cx,cy-7,cx+1,cy-2,GREEN);rect(cx,cy+2,cx+1,cy+7,GREEN);}
    private static void outline(int x,int y,int r,int b,int c) throws Exception {rect(x,y,r,y+1,c);rect(x,b-1,r,b,c);rect(x,y,x+1,b,c);rect(r-1,y,r,b,c);}

    private static void applyFullbright(Object mc) {
        Object settings=readField(mc,"gameSettings","field_71474_y");
        if(settings==null)return;
        try {
            Field f=findField(settings.getClass(),"gammaSetting","field_74333_Y");
            if(f==null)return; f.setAccessible(true);
            float current=((Number)f.get(settings)).floatValue();
            if(fullbright){if(!originalGammaCaptured){originalGamma=current;originalGammaCaptured=true;}f.setFloat(settings,1000.0F);}
            else if(originalGammaCaptured){f.setFloat(settings,originalGamma);originalGammaCaptured=false;}
        }catch(Throwable ignored){}
    }
    private static void loadConfig() {
        if(loaded)return; loaded=true;
        if(configFile==null)return;
        Properties p=new Properties();
        try(InputStream in=new FileInputStream(configFile)){p.load(in);
            keystrokes=bool(p,"keystrokes",keystrokes);cps=bool(p,"cps",cps);fps=bool(p,"fps",fps);
            coordinates=bool(p,"coordinates",coordinates);fullbright=bool(p,"fullbright",fullbright);crosshair=bool(p,"crosshair",crosshair);
        }catch(IOException ignored){}
    }
    private static void saveConfig() {
        if(configFile==null)return; Properties p=new Properties();
        p.setProperty("keystrokes",String.valueOf(keystrokes));p.setProperty("cps",String.valueOf(cps));
        p.setProperty("fps",String.valueOf(fps));p.setProperty("coordinates",String.valueOf(coordinates));
        p.setProperty("fullbright",String.valueOf(fullbright));p.setProperty("crosshair",String.valueOf(crosshair));
        File parent=configFile.getParentFile();if(parent!=null&&!parent.exists())parent.mkdirs();
        try(OutputStream out=new FileOutputStream(configFile)){p.store(out,"ZERIX settings");}catch(IOException ignored){}
    }
    private static boolean bool(Properties p,String k,boolean d){return Boolean.parseBoolean(p.getProperty(k,String.valueOf(d)));}
    private static void text(Object font,String value,int x,int y,int color)throws Exception {
        for(Method m:font.getClass().getMethods()){Class<?>[] p=m.getParameterTypes();
            if((m.getName().equals("drawString")||m.getName().equals("func_175065_a"))&&p.length>=4&&p[0]==String.class&&p[1]==int.class&&p[2]==int.class&&p[3]==int.class){
                if(p.length==5)m.invoke(font,value,Integer.valueOf(x),Integer.valueOf(y),Integer.valueOf(color),Boolean.FALSE);
                else m.invoke(font,value,Integer.valueOf(x),Integer.valueOf(y),Integer.valueOf(color));return;
            }}
    }
    private static void rect(int l,int t,int r,int b,int color)throws Exception {
        Class<?> gui=Class.forName("net.minecraft.client.gui.Gui");
        for(Method m:gui.getMethods()){Class<?>[] p=m.getParameterTypes();
            if((m.getName().equals("drawRect")||m.getName().equals("func_73734_a"))&&Modifier.isStatic(m.getModifiers())&&p.length==5){
                m.invoke(null,Integer.valueOf(l),Integer.valueOf(t),Integer.valueOf(r),Integer.valueOf(b),Integer.valueOf(color));return;
            }}
    }
    private static int[] scaledSize(Object mc) {
        try{Class<?> c=Class.forName("net.minecraft.client.gui.ScaledResolution");Object sr=c.getConstructor(mc.getClass()).newInstance(mc);
            return new int[]{invokeInt(sr,"getScaledWidth","func_78326_a"),invokeInt(sr,"getScaledHeight","func_78328_b")};}
        catch(Throwable e){return new int[]{854,480};}
    }
    private static int mouseX(Object mc,int sw){return (int)(mouseRawX()*sw/(double)Math.max(1,intField(mc,"displayWidth","field_71443_c")));}
    private static int mouseY(Object mc,int sh){int dh=Math.max(1,intField(mc,"displayHeight","field_71440_d"));return sh-1-(int)(mouseRawY()*sh/(double)dh);}
    private static int mouseRawX(){return mouseInt("getX");} private static int mouseRawY(){return mouseInt("getY");}
    private static int mouseInt(String name){try{return ((Number)Class.forName("org.lwjgl.input.Mouse").getMethod(name).invoke(null)).intValue();}catch(Throwable e){return 0;}}
    private static int invokeInt(Object o,String...names){for(String n:names)try{return ((Number)o.getClass().getMethod(n).invoke(o)).intValue();}catch(Throwable ignored){}return 0;}
    private static int fps(){try{return ((Number)Class.forName("net.minecraft.client.Minecraft").getMethod("getDebugFPS").invoke(null)).intValue();}catch(Throwable e){return 0;}}
    private static boolean keyDown(int key){try{return ((Boolean)Class.forName("org.lwjgl.input.Keyboard").getMethod("isKeyDown",Integer.TYPE).invoke(null,Integer.valueOf(key))).booleanValue();}catch(Throwable e){return false;}}
    private static boolean mouseDown(int button){try{return ((Boolean)Class.forName("org.lwjgl.input.Mouse").getMethod("isButtonDown",Integer.TYPE).invoke(null,Integer.valueOf(button))).booleanValue();}catch(Throwable e){return false;}}
    private static Object readField(Object o,String...names){if(o==null)return null;Field f=findField(o.getClass(),names);try{if(f==null)return null;f.setAccessible(true);return f.get(o);}catch(Throwable e){return null;}}
    private static Field findField(Class<?> c,String...names){for(Class<?> k=c;k!=null;k=k.getSuperclass())for(String n:names)try{return k.getDeclaredField(n);}catch(Throwable ignored){}return null;}
    private static int intField(Object o,String...names){Object v=readField(o,names);return v instanceof Number?((Number)v).intValue():0;}
    private static double num(Object v){return v instanceof Number?((Number)v).doubleValue():0.0D;}
    private static void trim(Deque<Long> q,long now){while(!q.isEmpty()&&now-q.peekFirst().longValue()>1000L)q.removeFirst();}
}
