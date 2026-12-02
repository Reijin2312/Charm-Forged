package svenhjol.charmony.client;

import net.minecraft.resources.ResourceLocation;
import svenhjol.charmony.base.CharmonyConfig;
import svenhjol.charmony.base.Log;
import svenhjol.charmony.iface.IClientMod;
import svenhjol.charmony.iface.ILog;

public abstract class ClientMod implements IClientMod {
   private final ILog log;
   private final ClientLoader loader;
   private final ClientRegistry registry;
   private final ClientEvents events;
   private final ClientNetwork network;
   private final CharmonyConfig config;

   public ClientMod() {
      String modId = this.modId();
      this.log = new Log(modId);
      this.config = new ClientConfig(this);
      this.registry = new ClientRegistry(this);
      this.events = new ClientEvents(this);
      this.network = new ClientNetwork(this);
      this.loader = new ClientLoader(this);
   }

   @Override
   public abstract String modId();

   @Override
   public ResourceLocation id(String id) {
      return !id.contains(":") ? new ResourceLocation(this.modId(), id) : new ResourceLocation(id);
   }

   @Override
   public ClientLoader loader() {
      return this.loader;
   }

   @Override
   public ILog log() {
      return this.log;
   }

   public ClientRegistry registry() {
      return this.registry;
   }

   public ClientEvents events() {
      return this.events;
   }

   public ClientNetwork network() {
      return this.network;
   }

   @Override
   public CharmonyConfig config() {
      return this.config;
   }
}
