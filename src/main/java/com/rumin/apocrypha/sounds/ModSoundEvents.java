package com.rumin.apocrypha.sounds;

import com.rumin.apocrypha.Apocrypha;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSoundEvents {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS=
            DeferredRegister.create(Registries.SOUND_EVENT, Apocrypha.MOD_ID);

    public static final DeferredHolder<SoundEvent,SoundEvent> SHIELD_BROKE=
            SOUND_EVENTS.register("shield_broke",
                    ()->SoundEvent.createVariableRangeEvent(
                            Identifier.fromNamespaceAndPath(Apocrypha.MOD_ID,"shield_broke")
                    ));




    public static void register(IEventBus bus){
        SOUND_EVENTS.register(bus);
    }
}
