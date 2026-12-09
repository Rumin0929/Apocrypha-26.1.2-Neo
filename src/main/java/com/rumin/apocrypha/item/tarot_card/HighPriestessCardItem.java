package com.rumin.apocrypha.item.tarot_card;

import com.rumin.apocrypha.util.functions.ContainerLootPreviewer;
import com.rumin.apocrypha.util.functions.LookedAtContainerFinder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class HighPriestessCardItem extends Item {
    public HighPriestessCardItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        InteractionResult result = super.use(level, player, hand);

        if (!level.isClientSide()) {
            if ((player instanceof ServerPlayer serverPlayer)) {
                RandomizableContainer targetContainer = LookedAtContainerFinder.findContainer(serverPlayer);
                SimpleContainer temporaryContainer = ContainerLootPreviewer.previewLoot(serverPlayer, targetContainer);
                if (temporaryContainer ==null){
                    serverPlayer.sendSystemMessage(Component.literal("这个箱子已经开过了").withStyle(ChatFormatting.GRAY));
                }else {
                    ContainerLootPreviewer.sendLoot(serverPlayer, temporaryContainer);
                }

            }
        }

        return result;
    }
}
