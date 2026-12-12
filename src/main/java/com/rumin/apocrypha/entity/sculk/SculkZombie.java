package com.rumin.apocrypha.entity.sculk;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.Level;

public class SculkZombie extends Zombie{
    public SculkZombie(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
    }
}
