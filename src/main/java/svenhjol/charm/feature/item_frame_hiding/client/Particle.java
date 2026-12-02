package svenhjol.charm.feature.item_frame_hiding.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import svenhjol.charm.charmony.client.particle.CharmParticle;

@SuppressWarnings("ConstantConditions")
public class Particle implements ParticleProvider<SimpleParticleType> {
    private final SpriteSet sprite;

    public Particle(SpriteSet sprite) {
        this.sprite = sprite;
    }

    @Override
    public net.minecraft.client.particle.Particle createParticle(SimpleParticleType type, ClientLevel level,
            double x, double y, double z, double r, double g, double b, RandomSource random) {
        var particle = new CharmParticle(level, x, y, z,
            0.5d - random.nextDouble(), 0.5d - random.nextDouble(), 0.5d - random.nextDouble(), this.sprite);
        particle.setLifetime(10 + random.nextInt(10));
        particle.setColor((float)r, (float)g, (float)b);
        particle.setAlpha((random.nextFloat() * 0.2F) + 0.8F);
        return particle;
    }
}
