package com.rumin.apocrypha.item.tarot_card;

import com.rumin.apocrypha.sounds.ModSoundEvents;
import com.rumin.apocrypha.util.RainFireAndBrimstone;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

import java.util.List;

public class JudgementCardItem extends Item {
    public JudgementCardItem(Properties properties) {
        super(properties);
    }

    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        InteractionResult result = super.use(level, player, hand);

        if (!level.isClientSide()) {
            ServerLevel serverLevel =(ServerLevel) level;
            int count = player.getRandom().nextInt(4, 7);
            List<Mob> mobs = level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(12));
            int size = mobs.size();
            if (size < count) {
                count = size;
            }
            int index = 0;
            for (Mob mob : mobs) {
                index++;
                if (index > size - count) {
                    count--;
                    BlockPos centerPosition = mob.blockPosition();
                    RainFireAndBrimstone.rain(centerPosition,serverLevel);
                    continue;
                }
                if (count == 0) continue;
                if (mob.getRandom().nextBoolean()) {
                    count--;
                    BlockPos centerPosition = mob.blockPosition();
                    RainFireAndBrimstone.rain(centerPosition,serverLevel);
                    continue;
                }
            }
            level.playSound(null,player.getX(),player.getY(),player.getZ(), ModSoundEvents.FIRE_AND_BRIMSTONE, SoundSource.PLAYERS,1.0F,1.0F);
        }

        return result;
    }
}
