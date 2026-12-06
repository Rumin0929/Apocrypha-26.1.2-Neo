package com.rumin.apocrypha.util;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class LookedAtMobFinder {

    public static Mob findMob(ServerPlayer serverPlayer) {
        ServerLevel serverLevel = serverPlayer.level();
        List<Mob> nearbyMobs = serverLevel.getEntitiesOfClass(Mob.class, serverPlayer.getBoundingBox().inflate(12));

        Vec3 lookDirection = serverPlayer.getLookAngle();
        Vec3 eyePosition = serverPlayer.getEyePosition();

        Mob targetMob = null;
        double bestDotProduct = 0.9;

        for (Mob mob : nearbyMobs) {
            Vec3 directionToMob = mob.getBoundingBox().getCenter()
                    .subtract(eyePosition)
                    .normalize();

            double dotProduct = lookDirection.dot(directionToMob);
            if (dotProduct > bestDotProduct) {
                targetMob = mob;
                bestDotProduct = dotProduct;
            }
        }

        return targetMob;
    }
}

