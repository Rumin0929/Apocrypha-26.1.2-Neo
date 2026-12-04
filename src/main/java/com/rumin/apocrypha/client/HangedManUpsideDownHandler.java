package com.rumin.apocrypha.client;

import com.rumin.apocrypha.Apocrypha;
import com.rumin.apocrypha.effect.ApocryphaModEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

@EventBusSubscriber(modid = Apocrypha.MOD_ID, value = Dist.CLIENT)
public class HangedManUpsideDownHandler {

    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre<?> event) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        Entity entity = level.getEntity(event.getRenderState().id);
        if (entity instanceof Player player && player.hasEffect(ApocryphaModEffects.HANGED_MAN)) {
            event.getRenderState().isUpsideDown = true;
        }
    }
}
