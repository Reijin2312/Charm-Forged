package svenhjol.charmony.common;

import net.minecraft.resources.ResourceLocation;
import svenhjol.charmony.base.CharmonyConfig;
import svenhjol.charmony.base.Log;
import svenhjol.charmony.iface.ICommonMod;
import svenhjol.charmony.iface.ILog;
import svenhjol.charmony.server.ServerNetwork;

public abstract class CommonMod implements ICommonMod {
   private final ILog log;
   private final CommonLoader loader;
   private final CommonRegistry registry;
   private final CommonEvents events;
   private final ServerNetwork network;
   private final CharmonyConfig config;

   protected CommonMod() {
      String modId = this.modId();
      this.log = new Log(modId);
      this.config = new CommonConfig(this);
      this.registry = new CommonRegistry(this);
      this.events = new CommonEvents(this);
      this.network = new ServerNetwork(this);
      this.loader = new CommonLoader(this);
   }

   @Override
   public abstract String modId();

   @Override
   public ResourceLocation id(String id) {
      return !id.contains(":") ? new ResourceLocation(this.modId(), id) : new ResourceLocation(id);
   }

   @Override
   public CommonLoader loader() {
      return this.loader;
   }

   @Override
   public ILog log() {
      return this.log;
   }

   public CommonRegistry registry() {
      return this.registry;
   }

   public CommonEvents events() {
      return this.events;
   }

   public ServerNetwork network() {
      return this.network;
   }

   @Override
   public CharmonyConfig config() {
      return this.config;
   }
}
