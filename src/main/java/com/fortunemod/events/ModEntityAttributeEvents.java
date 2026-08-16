package com.fortunemod.events;

import com.fortunemod.FortuneMod;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;

@EventBusSubscriber(modid = FortuneMod.MODID)
public class ModEntityAttributeEvents {

    @SubscribeEvent
    public static void onEntityAttributeModification(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, FortuneMod.FORTUNE_MINING);
        event.add(EntityType.PLAYER, FortuneMod.FORTUNE_FARMING);
        event.add(EntityType.PLAYER, FortuneMod.FORTUNE_WOODCUTTING);
    }
}