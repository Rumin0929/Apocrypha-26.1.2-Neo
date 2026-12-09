package com.rumin.apocrypha.item.tarot_card;

import com.rumin.apocrypha.sounds.ModSoundEvents;
import com.rumin.apocrypha.util.functions.RainFireAndBrimstone;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

import java.util.List;

public class JudgementCardItem extends Item {
    public JudgementCardItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        InteractionResult result = super.use(level, player, hand);

        if (!level.isClientSide()) {
            ServerLevel serverLevel =(ServerLevel) level;
            List<BlockPos> blockPosList =RainFireAndBrimstone.selectTarget(serverLevel,player,12);
            for (BlockPos blockPos:blockPosList){
                RainFireAndBrimstone.destroyTarget(blockPos,serverLevel,player,60.0F);
            }
            level.playSound(null,player.getX(),player.getY(),player.getZ(), ModSoundEvents.FIRE_AND_BRIMSTONE, SoundSource.PLAYERS,1.0F,1.0F);
        }

        return result;
    }
}
