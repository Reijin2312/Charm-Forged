package svenhjol.charm.charmony.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.SingleQuadParticle;

@SuppressWarnings("unused")
public class CharmParticle extends SingleQuadParticle {
    private final SpriteSet spriteProvider;

    /**
     * Copypasta
     * @see net.minecraft.client.particle.GlowParticle
     */
    public CharmParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, SpriteSet spriteProvider) {
        super(level, x, y, z, vx, vy, vz, spriteProvider.first());
        this.friction = 0.8f;
        this.speedUpWhenYMotionIsBlocked = true;
        this.spriteProvider = spriteProvider;
        this.quadSize *= 0.78f;
        this.hasPhysics = false;
        this.setSpriteFromAge(spriteProvider);
    }

    @Override
    public Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    /**
     * Copypasta
     * @see net.minecraft.client.particle.PortalParticle
     */
    @Override
    public int getLightCoords(float tint) {
        var i = super.getLightCoords(tint);
        var f = (float) age / (float) lifetime;
        f *= f;
        f *= f;
        var j = i & 255;
        var k = i >> 16 & 255;
        k += (int) (f * 15.0f * 16.0f);
        if (k > 240) {
            k = 240;
        }

        return j | k << 16;
    }

    @Override
    public void tick() {
        super.tick();
        setSpriteFromAge(spriteProvider);
    }
    @Override
    public void setAlpha(float alpha) {
        super.setAlpha(alpha);
    }
}
