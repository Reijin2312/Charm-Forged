package svenhjol.charm.feature.mob_textures.client;

import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.dolphin.Dolphin;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.animal.squid.Squid;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import svenhjol.charm.Charm;
import svenhjol.charm.feature.mob_textures.MobTextures;

public final class Renderer {
    public static final ContextKey<Identifier> TEXTURE = new ContextKey<>(Charm.id("mob_texture"));

    private Renderer() {}

    static Identifier texture(MobTextures feature, LivingEntity entity) {
        var handlers = feature.handlers;
        return switch (entity) {
            case Chicken chicken when feature.chickens() -> handlers.chickenTexture(chicken);
            case Cow cow when feature.cows() && cow.getType() == EntityTypes.COW -> handlers.cowTexture(cow);
            case Dolphin dolphin when feature.dolphins() -> handlers.dolphinTexture(dolphin);
            case Pig pig when feature.pigs() -> handlers.pigTexture(pig);
            case Sheep sheep when feature.sheep() -> handlers.sheepTexture(sheep);
            case SnowGolem golem when feature.snowGolems() -> handlers.snowGolemTexture(golem);
            case Squid squid when feature.squids() && squid.getType() == EntityTypes.SQUID -> handlers.squidTexture(squid);
            case Turtle turtle when feature.turtles() -> handlers.turtleTexture(turtle);
            case WanderingTrader trader when feature.wanderingTraders() -> handlers.wanderingTraderTexture(trader);
            default -> null;
        };
    }
}
