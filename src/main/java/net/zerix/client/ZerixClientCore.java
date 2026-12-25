package net.zerix.client;
import net.zerix.client.config.ClientConfig; import net.zerix.client.config.ConfigStore; import net.zerix.client.hud.HudLayout;
/** Platform-independent core. Requires a separate Minecraft 1.8.9 adapter; not a self-loading mod. */
public final class ZerixClientCore {
    public static final String NAME="ZERIX CLIENT", MINECRAFT_VERSION="1.8.9";
    public static final int MENU_KEY_CODE=54; // LWJGL KEY_RSHIFT
    private final ConfigStore store; private final HudLayout hud=HudLayout.defaults(); private ClientConfig config;
    public ZerixClientCore(ConfigStore store){if(store==null)throw new IllegalArgumentException("store");this.store=store;config=store.load();if(config==null)config=ClientConfig.defaults();}
    public ClientConfig getConfig(){return config;} public HudLayout getHudLayout(){return hud;}
    public void setConfig(ClientConfig config){if(config==null)throw new IllegalArgumentException("config");this.config=config;save();}
    public void save(){store.save(config);}
}
