package com.rumin.apocrypha.util;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.monster.zombie.Zombie;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class MobTransmutation {
    private MobTransmutation() {
    }

    private record Rule(Predicate<Mob> matcher, Consumer<Mob> action){
    }

    private static final List<Rule> STATE_RULES = List.of(
            new Rule(
                    mob -> mob instanceof Zombie zombie && zombie.isBaby(),
                    mob -> ((Zombie) mob).setBaby(false)
            ),
            new Rule(
                    mob -> mob instanceof Slime slime && slime.getSize() > 1,
                    mob -> ((Slime) mob).setSize(1, true)
            )
    );

    private static final Map<EntityType<?>,EntityType<?>> TYPE_RULES =new HashMap<>();

    static {
        TYPE_RULES.put(EntityType.HUSK,EntityType.ZOMBIE);
        TYPE_RULES.put(EntityType.DROWNED,EntityType.ZOMBIE);
        TYPE_RULES.put(EntityType.GIANT,EntityType.ZOMBIE);
        TYPE_RULES.put(EntityType.SKELETON,EntityType.ZOMBIE);
        TYPE_RULES.put(EntityType.STRAY,EntityType.SKELETON);
        TYPE_RULES.put(EntityType.BOGGED,EntityType.SKELETON);
        TYPE_RULES.put(EntityType.PARCHED,EntityType.SKELETON);
        TYPE_RULES.put(EntityType.WITHER_SKELETON,EntityType.SKELETON);
        TYPE_RULES.put(EntityType.EVOKER,EntityType.WITCH);
        TYPE_RULES.put(EntityType.ILLUSIONER,EntityType.WITCH);
        TYPE_RULES.put(EntityType.WITCH,EntityType.VILLAGER);
        TYPE_RULES.put(EntityType.ZOMBIE_VILLAGER,EntityType.VILLAGER);
        TYPE_RULES.put(EntityType.PILLAGER,EntityType.VILLAGER);
        TYPE_RULES.put(EntityType.VINDICATOR,EntityType.VILLAGER);
        TYPE_RULES.put(EntityType.CAVE_SPIDER,EntityType.SPIDER);
        TYPE_RULES.put(EntityType.ENDERMAN,EntityType.ENDERMITE);
        TYPE_RULES.put(EntityType.GUARDIAN,EntityType.COD);
        TYPE_RULES.put(EntityType.ZOGLIN,EntityType.HOGLIN);
        TYPE_RULES.put(EntityType.HOGLIN,EntityType.PIG);
        TYPE_RULES.put(EntityType.PIGLIN_BRUTE,EntityType.PIGLIN);
        TYPE_RULES.put(EntityType.ZOMBIFIED_PIGLIN,EntityType.PIGLIN);
        TYPE_RULES.put(EntityType.PIGLIN,EntityType.PIG);
        TYPE_RULES.put(EntityType.CREEPER,EntityType.PIG);
        TYPE_RULES.put(EntityType.PHANTOM,EntityType.BAT);
        TYPE_RULES.put(EntityType.ZOMBIE_NAUTILUS,EntityType.NAUTILUS);
        TYPE_RULES.put(EntityType.ZOMBIE_HORSE,EntityType.HORSE);
        TYPE_RULES.put(EntityType.SKELETON_HORSE,EntityType.HORSE);
        TYPE_RULES.put(EntityType.VEX,EntityType.ALLAY);
        TYPE_RULES.put(EntityType.GHAST,EntityType.CAT);
        TYPE_RULES.put(EntityType.GLOW_SQUID,EntityType.SQUID);
        TYPE_RULES.put(EntityType.MOOSHROOM,EntityType.COW);
        TYPE_RULES.put(EntityType.CAMEL_HUSK,EntityType.CAMEL);
        TYPE_RULES.put(EntityType.TRADER_LLAMA,EntityType.LLAMA);
        TYPE_RULES.put(EntityType.FROG,EntityType.TADPOLE);
    }

    public static void transmuteAround(ServerPlayer serverPlayer, double radius){
        ServerLevel serverLevel=(ServerLevel) serverPlayer.level();
        for (Mob mob:serverLevel.getEntitiesOfClass(
                Mob.class,
                serverPlayer.getBoundingBox().inflate(radius))){
            if (applyStateRules(mob)){
                continue;
            }
            applyTypeRules(mob);
        }
    }

    private static boolean applyStateRules(Mob mob){
        for (Rule rule:STATE_RULES){
            if (rule.matcher().test(mob)){
                rule.action().accept(mob);
                return true;
            }
        }

        return false;
    }

    @SuppressWarnings("unchecked")
    private static void applyTypeRules(Mob mob){
        EntityType<?> targetType =TYPE_RULES.get(mob.getType());
        if (targetType==null){
            return;
        }
        mob.convertTo(
                (EntityType<Mob>) targetType,
                ConversionParams.single(mob,true,true),
                EntitySpawnReason.CONVERSION,
                convertedMob ->{}
        );
    }
}
