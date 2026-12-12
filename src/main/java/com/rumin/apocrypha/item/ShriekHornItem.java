package com.rumin.apocrypha.item;

import com.rumin.apocrypha.util.CurrentExperiencePoints;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class ShriekHornItem extends Item {
    public ShriekHornItem(Properties properties) {
        super(properties);
    }

    private static final int CHARGE_TICKS = 5;
    private static final int EXPERIENCE_COST = 9;

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (CurrentExperiencePoints.get(player) < EXPERIENCE_COST) {
            return InteractionResult.FAIL;
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return CHARGE_TICKS;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BOW;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (!(user instanceof ServerPlayer serverPlayer)) return stack;
        if (level.isClientSide()) return stack;
        if (CurrentExperiencePoints.get(serverPlayer) < EXPERIENCE_COST) return stack;

        Holder<DamageType> type = level.registryAccess()
                .lookupOrThrow(Registries.DAMAGE_TYPE)
                .getOrThrow(ResourceKey.create(
                        Registries.DAMAGE_TYPE,
                        Identifier.fromNamespaceAndPath("minecraft", "sonic_boom")
                ));
        List<Mob> mobs = level.getEntitiesOfClass(Mob.class, serverPlayer.getBoundingBox().inflate(5));
        for (Mob mob : mobs) {
            mob.hurtServer((ServerLevel) level, new DamageSource(type, serverPlayer), 3);
            double knockbackVertical = 0.3 * (1 - mob.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
            double knockbackHorizonal = 4 * (1 - mob.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
            Vec3 direction = mob.getBoundingBox().getCenter().subtract(serverPlayer.getBoundingBox().getCenter());
            if (direction.lengthSqr() < 1.0E-4) continue;
            direction = direction.normalize();
            mob.push(direction.x * knockbackHorizonal, direction.y * knockbackVertical, direction.z * knockbackHorizonal);
        }
        sendParticles((ServerLevel) level,serverPlayer);
        level.playSound(null,serverPlayer.getX(),serverPlayer.getY(),serverPlayer.getZ(), SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.PLAYERS,1.0F,1.0F);

        serverPlayer.giveExperiencePoints(-EXPERIENCE_COST);
        stack.hurtAndBreak(1,serverPlayer,serverPlayer.getUsedItemHand());
        return stack;
    }

    private static void sendParticles(ServerLevel serverLevel,ServerPlayer serverPlayer){
        serverLevel.sendParticles(ParticleTypes.SCULK_SOUL,
                serverPlayer.getX(),serverPlayer.getY()+0.7,serverPlayer.getZ(),
                35,1.5,0.4,1.5,0.03);
    }

}
