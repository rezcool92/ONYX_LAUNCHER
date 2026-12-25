package net.zerix.client.hud;
public final class HudElement {
    private final String id; private int x,y; private boolean visible;
    public HudElement(String id,int x,int y,boolean visible){if(id==null||id.trim().isEmpty())throw new IllegalArgumentException("id");this.id=id;this.x=x;this.y=y;this.visible=visible;}
    public String getId(){return id;} public int getX(){return x;} public int getY(){return y;} public boolean isVisible(){return visible;}
    public void moveTo(int x,int y){this.x=x;this.y=y;} public void setVisible(boolean visible){this.visible=visible;}
}
