/*
package com.rumin.apocrypha.util;

import com.rumin.apocrypha.Apocrypha;
import com.rumin.apocrypha.sounds.ModSoundEvents;
import com.rumin.apocrypha.tag.ModItemTags;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@EventBusSubscriber(modid = Apocrypha.MOD_ID)
public class SpecialistForGoodItem {
    private static final Set<UUID> LISTENING = new HashSet<>();
    private static final SoundSource SOURCE = SoundSource.RECORDS;

    @SubscribeEvent
    public static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof ServerPlayer serverPlayer)) return;
        if (event.getHand() != InteractionHand.MAIN_HAND) return;

        BlockEntity blockEntity = event.getLevel().getBlockEntity(event.getPos());
        if (!(blockEntity instanceof RandomizableContainer container)) return;

        SimpleContainer temporaryContainer =ContainerLootPreviewer.previewLoot(serverPlayer,container);

        if (temporaryContainer == null) return;

        boolean hasGoodItem = false;
        for (int slot = 0; slot < temporaryContainer.getContainerSize(); slot++) {
            if (temporaryContainer.getItem(slot).is(ModItemTags.FOUR_LEVEL)) {
                hasGoodItem = true;
                break;
            }
        }
        if (!hasGoodItem) return;

        BlockPos blockPos = event.getPos();
        event.getLevel().playSound(null, blockPos.getX(), blockPos.getY(), blockPos.getZ(), ModSoundEvents.SPECIALIST, SOURCE, 1.0F, 1.0F);
        LISTENING.add(serverPlayer.getUUID());
    }

    @SubscribeEvent
    public static void onClose(PlayerContainerEvent.Close event) {
        if (!(event.getEntity() instanceof ServerPlayer serverPlayer)) return;
        if (!LISTENING.remove(serverPlayer.getUUID())) return;

        serverPlayer.connection.send(new ClientboundStopSoundPacket(ModSoundEvents.SPECIALIST.value().location(), SOURCE));
    }
}
*/
