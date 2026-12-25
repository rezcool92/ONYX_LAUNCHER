package net.zerix.client.ui;
import java.util.*;
/** ZERIX-authored feature catalogue inspired by common PvP-client feature groups. */
public final class ModuleCatalog {
    private static final String[][] DATA = {
      {"PvP","Animations","Switch first-person item and combat animations."},
      {"PvP","Armor Status","Show equipped armor and durability."},
      {"PvP","Combo Counter","Count consecutive successful hits."},
      {"PvP","Hit Color","Customize entity damage tint."},
      {"PvP","Hitboxes","Visualize entity hitboxes for debugging."},
      {"PvP","Reach Display","Display measured interaction distance."},
      {"PvP","Particles","Customize combat particle effects."},
      {"PvP","Perspective","Toggle alternate third-person camera view."},
      {"PvP","Crosshair","Customize crosshair shape, size and color."},
      {"PvP","Block Overlay","Highlight the block under the crosshair."},
      {"PvP","Keystrokes","Show WASD and mouse buttons."},
      {"PvP","CPS","Display left and right clicks per second."},
      {"PvP","Toggle Sprint","Toggle sprint behavior."},
      {"PvP","Toggle Sneak","Toggle sneak behavior."},
      {"HUD","FPS","Display current frames per second."},
      {"HUD","Ping","Display server latency."},
      {"HUD","Coordinates","Display XYZ coordinates."},
      {"HUD","Direction","Display facing direction."},
      {"HUD","Potion Status","Display active potion effects."},
      {"HUD","Saturation","Display saturation information."},
      {"HUD","Memory","Display Java memory usage."},
      {"HUD","Clock","Display local clock."},
      {"HUD","Scoreboard","Customize scoreboard presentation."},
      {"HUD","Boss Bar","Customize boss bar visibility."},
      {"HUD","Tab","Customize player list display."},
      {"HUD","Server Address","Display current server address."},
      {"HUD","Pack Display","Display active resource pack."},
      {"HUD","Player Counter","Display nearby player count."},
      {"HUD","Level Head","Display player level above names where available."},
      {"HUD","Item Counter","Count selected inventory items."},
      {"HUD","Protection","Display armor protection information."},
      {"HUD","Stopwatch","Show an elapsed-time stopwatch."},
      {"HUD","Timers","Display supported game timers."},
      {"Visual","Fullbright","Increase world brightness."},
      {"Visual","Motion Blur","Apply a motion blur effect where renderer support exists."},
      {"Visual","Inventory Blur","Blur the world behind inventory screens."},
      {"Visual","Time Changer","Change client-side world time."},
      {"Visual","Weather Changer","Change client-side weather visuals."},
      {"Visual","FOV Changer","Customize field of view."},
      {"Visual","Zoom","Zoom camera while a key is held."},
      {"Visual","Clear Glass","Adjust glass transparency visuals."},
      {"Visual","Enchant Glint","Customize enchantment glint."},
      {"Visual","Item Physics","Customize dropped-item rendering."},
      {"Visual","Color Saturation","Adjust visual color saturation."},
      {"Visual","Nick Hider","Hide selected identity details locally."},
      {"World","Minimap","Show a configurable local minimap."},
      {"World","Waypoints","Create and manage world markers."},
      {"World","Chunk Borders","Show chunk boundaries."},
      {"World","Light Overlay","Visualize block light levels."},
      {"World","Block Info","Show information about targeted blocks."},
      {"World","Block Counter","Count selected block types."},
      {"World","Height Overlay","Show height-related world overlays."},
      {"World","Item Info","Show item details and enchantments."},
      {"World","Item Tracker","Track selected item entities."},
      {"World","Chunk Tools","Configure chunk visualization helpers."},
      {"World","MLG Cobweb","Show a landing helper indicator."},
      {"Utility","Auto Text","Store user-triggered text snippets."},
      {"Utility","Auto GG","Offer a configurable post-match message shortcut."},
      {"Utility","Quick Play","Store shortcuts to supported destinations."},
      {"Utility","Name History","View locally available name history data."},
      {"Utility","Uptime","Display session elapsed time."},
      {"Utility","Toggle Chat","Toggle chat visibility."},
      {"Utility","Replay","Configure replay capture when supported."},
      {"Utility","Schematica","Schematic display integration (adapter required)."},
      {"Utility","World Edit CUI","World-edit selection visualization (adapter required)."},
      {"Performance","FPS Boost","Expose performance-related rendering options."},
      {"Performance","Smooth Lighting","Control smooth lighting where supported."},
      {"Performance","VBOs","Control vertex buffer rendering where supported."},
      {"Performance","Entity Optimization","Expose entity rendering optimizations."},
      {"Performance","Lazy Chunk Loading","Configure chunk loading behavior where supported."},
      {"Performance","Occlusion Culling","Expose visibility culling options where supported."},
      {"Performance","Minimal Portal","Reduce portal visual effects."},
      {"Profiles","Profiles","Save and switch named settings profiles."},
      {"Controls","Keybinds","Configure ZERIX menu and module key bindings."},
      {"Controls","GUI Editor","Move and scale supported HUD elements."}
    };
    private ModuleCatalog(){}
    public static List<ModuleDefinition> all(){
      List<ModuleDefinition> out=new ArrayList<ModuleDefinition>();
      for(String[] d:DATA)out.add(new ModuleDefinition(d[0],d[1],d[2]));
      return Collections.unmodifiableList(out);
    }
    public static List<String> categories(){
      LinkedHashSet<String> s=new LinkedHashSet<String>();
      for(String[] d:DATA)s.add(d[0]);
      return new ArrayList<String>(s);
    }
}
