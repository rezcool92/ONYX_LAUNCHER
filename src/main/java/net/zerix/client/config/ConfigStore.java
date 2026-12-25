package net.zerix.client.config;
/** Persistence boundary implemented by the Minecraft/launcher adapter. */
public interface ConfigStore { ClientConfig load(); void save(ClientConfig config); }
