package me.archfan;

import javax.annotation.Nonnull;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;

public class HotbarRefill extends JavaPlugin {
  public HotbarRefill(@Nonnull JavaPluginInit init) {
    super(init);
  }

  @Override
  protected void setup() {
    getEntityStoreRegistry().registerSystem(new PlaceBlockListenerSystem());
  }
}
