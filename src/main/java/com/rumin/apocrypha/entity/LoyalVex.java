package com.rumin.apocrypha.entity;

import com.rumin.apocrypha.Apocrypha;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import javax.annotation.Nullable;
import java.util.Random;

@EventBusSubscriber(modid = Apocrypha.MOD_ID)
public class LoyalVex extends Vex {
    public LoyalVex(EntityType<? extends Vex> type, Level level) {
        super(type, level);
    }

    private static final int TARGET_CHECK_INTERVAL = 10;
    private static final int HOVER_ORIGIN_INTERVAL = 20;

    private @Nullable EntityReference<Player> summoner;

    public void setSummoner(Player player) {
        this.summoner = EntityReference.of(player);
    }

    private @Nullable Player getSummoner() {
        return EntityReference.getPlayer(this.summoner, this.level());
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) return;

        Player owner = this.getSummoner();
        if (owner == null) return;

        if (this.tickCount % HOVER_ORIGIN_INTERVAL == 0) {
            if (owner.getLastHurtByMob()!=null&&this.getTarget()==owner.getLastHurtByMob()){
                this.setBoundOrigin(owner.getLastHurtByMob().blockPosition());
            }else {
                this.setBoundOrigin(owner.blockPosition());
            }
        }


        if (this.tickCount % TARGET_CHECK_INTERVAL != 0) return;

        if (this.getTarget() != null && !this.getTarget().isAlive()) {
            this.setTarget(null);
        }
        LivingEntity ownerTarget = owner.getLastHurtMob();
        if (ownerTarget != null && ownerTarget.isAlive() && ownerTarget != owner) {
            this.setTarget(ownerTarget);
        }
        ownerTarget = owner.getLastHurtByMob();
        if (ownerTarget != null && ownerTarget.isAlive() && ownerTarget != owner) {
            this.setTarget(ownerTarget);
        }
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return target != this.getSummoner() && super.canAttack(target);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.summoner = EntityReference.read(input, "apocrypha_summoner");
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        EntityReference.store(this.summoner, output, "apocrypha_summoner");
    }

    @SubscribeEvent
    public static void onDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof LoyalVex loyalVex)) return;
        if (event.getSource().is(DamageTypes.STARVE)) return;
        if (loyalVex.getRandom().nextFloat() <= 0.6F) {
            event.setCanceled(true);
        }
    }
}
