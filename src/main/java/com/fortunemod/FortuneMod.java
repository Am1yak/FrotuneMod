package com.fortunemod;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(FortuneMod.MODID)
public class FortuneMod {
    public static final String MODID = "fortunemod";

    // Standardized registration method using BuiltInRegistries
    public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(BuiltInRegistries.ATTRIBUTE, MODID);

    // RegistryObject changed to DeferredHolder
    public static final DeferredHolder<Attribute, Attribute> FORTUNE_MINING = ATTRIBUTES.register("fortune.mining",
            () -> new RangedAttribute("attribute.name.fortune.mining", 0.0D, 0.0D, 1024.0D).setSyncable(true));

    public static final DeferredHolder<Attribute, Attribute> FORTUNE_FARMING = ATTRIBUTES.register("fortune.farming",
            () -> new RangedAttribute("attribute.name.fortune.farming", 0.0D, 0.0D, 1024.0D).setSyncable(true));

    public static final DeferredHolder<Attribute, Attribute> FORTUNE_WOODCUTTING = ATTRIBUTES.register("fortune.woodcutting",
            () -> new RangedAttribute("attribute.name.fortune.woodcutting", 0.0D, 0.0D, 1024.0D).setSyncable(true));
    public FortuneMod(IEventBus modEventBus) {
        ATTRIBUTES.register(modEventBus);
        NeoForge.EVENT_BUS.register(new com.fortunemod.events.BlockBreakHandler());
    }
}