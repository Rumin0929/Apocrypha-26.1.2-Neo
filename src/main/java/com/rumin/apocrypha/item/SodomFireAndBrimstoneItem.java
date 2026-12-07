package com.rumin.apocrypha.item;

import com.rumin.apocrypha.sounds.ModSoundEvents;
import com.rumin.apocrypha.util.RainFireAndBrimstone;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;

import java.util.List;

public class SodomFireAndBrimstoneItem extends Item {
    public SodomFireAndBrimstoneItem(Properties properties) {
        super(properties);
    }

    private static final int CHARGE_TICK = 30;
    private static final int EXPERIENCE_COST = 16;

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (getCurrentExperiencePoints(player) < EXPERIENCE_COST) {
            return InteractionResult.FAIL;
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return CHARGE_TICK;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BOW;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!(entity instanceof Player player)) return stack;
        if (level.isClientSide())return stack;
        if (getCurrentExperiencePoints(player)<EXPERIENCE_COST)return stack;

        player.giveExperiencePoints(-EXPERIENCE_COST);
        level.playSound(null,player.getX(),player.getY(),player.getZ(), ModSoundEvents.FIRE_AND_BRIMSTONE, SoundSource.PLAYERS,1.0F,1.0F);
        ServerLevel serverLevel =(ServerLevel)level;
        List<BlockPos> blockPosList = RainFireAndBrimstone.selectTarget(serverLevel,player,12);
        for (BlockPos blockPos:blockPosList){
            RainFireAndBrimstone.destroyTarget(blockPos,serverLevel,player,11);
        }

        return stack;
    }

    private int getCurrentExperiencePoints(Player player) {
        int perLevel = player.getXpNeededForNextLevel();
        return player.experienceLevel * perLevel + Math.round(player.experienceProgress * perLevel);
    }
}
