package com.rumin.apocrypha.effect;

import com.rumin.apocrypha.Apocrypha;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.Objects;

@EventBusSubscriber(modid = Apocrypha.MOD_ID)
public class TemperanceEffect extends MobEffect {
    public TemperanceEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    private static final String PREFIX="temperance_effect_";

    public static long getHungerTime(ServerPlayer serverPlayer){
        for (String tag:serverPlayer.entityTags()){
            if (tag.startsWith(PREFIX)){
                try {
                    return Long.parseLong(tag.substring(PREFIX.length()));
                }catch (NumberFormatException e){
                    return 0;
                }
            }
        }
        return 0;
    }


    @SubscribeEvent
    public static void addCumulateDamage(ServerTickEvent.Post event){
        MinecraftServer server=event.getServer();
        for (ServerPlayer serverPlayer:server.getPlayerList().getPlayers()){
            if (!serverPlayer.hasEffect(ApocryphaModEffects.TEMPERANCE))continue;
            long hungerTime=TemperanceEffect.getHungerTime(serverPlayer);
            serverPlayer.entityTags().removeIf(tag->tag.startsWith(PREFIX));
            serverPlayer.addTag(PREFIX+(hungerTime+1));
            Objects.requireNonNull(serverPlayer.getAttribute(Attributes.ATTACK_DAMAGE))
                    .addOrUpdateTransientModifier(new AttributeModifier(
                            Identifier.fromNamespaceAndPath(Apocrypha.MOD_ID,"temperance_effect"),
                            Math.min((hungerTime+1)*0.001,12),AttributeModifier.Operation.ADD_VALUE
                    ));
        }
    }

    public static void clear(ServerPlayer serverPlayer){
        serverPlayer.entityTags().removeIf(tag->tag.startsWith(PREFIX));
        Objects.requireNonNull(serverPlayer.getAttribute(Attributes.ATTACK_DAMAGE))
                .removeModifier(Identifier.fromNamespaceAndPath(Apocrypha.MOD_ID,"temperance_effect"));
    }

    @SubscribeEvent
    public static void noEat(LivingEntityUseItemEvent.Finish event){
        if (!(event.getEntity() instanceof ServerPlayer serverPlayer))return;
        if (!event.getItem().has(DataComponents.FOOD))return;
        serverPlayer.removeEffect(ApocryphaModEffects.TEMPERANCE);
    }

    @SubscribeEvent
    public static void loseEffect(MobEffectEvent.Expired event){
        if (!(event.getEntity() instanceof ServerPlayer serverPlayer))return;
        MobEffectInstance instance =event.getEffectInstance();
        if (instance==null)return;
        if (instance.getEffect().value()!=ApocryphaModEffects.TEMPERANCE.get())return;
        TemperanceEffect.clear(serverPlayer);
    }

    @SubscribeEvent
    public static void removeEffect(MobEffectEvent.Remove event){
        if (!(event.getEntity() instanceof ServerPlayer serverPlayer))return;
        MobEffectInstance instance =event.getEffectInstance();
        if (instance==null)return;
        if (instance.getEffect().value()!=ApocryphaModEffects.TEMPERANCE.get())return;
        TemperanceEffect.clear(serverPlayer);
    }
}
