package net.zerix.client.hud;
import java.util.ArrayList; import java.util.Collections; import java.util.List;
public final class HudLayout {
    private final List<HudElement> elements;
    private HudLayout(List<HudElement> elements){this.elements=elements;}
    public static HudLayout defaults(){List<HudElement> e=new ArrayList<HudElement>();e.add(new HudElement("keystrokes",12,12,true));e.add(new HudElement("cps",12,116,true));e.add(new HudElement("fps",12,138,true));e.add(new HudElement("ping",12,160,true));e.add(new HudElement("coordinates",12,182,true));return new HudLayout(e);}
    public List<HudElement> getElements(){return Collections.unmodifiableList(elements);}
    public HudElement find(String id){for(HudElement e:elements)if(e.getId().equals(id))return e;return null;}
}
