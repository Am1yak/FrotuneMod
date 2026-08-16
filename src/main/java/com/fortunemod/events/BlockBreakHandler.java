package com.fortunemod.events;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.bus.api.SubscribeEvent;

import java.util.List;
import java.util.Random;

public class BlockBreakHandler {
    private static final Random RAND = new Random();

    // CHANGED for 1.21+: the shared "common" tag convention moved from the "forge" namespace to
    // "c" (this is a cross-loader convention shared with Fabric now). So forge:ores -> c:ores,
    // forge:logs -> c:logs, forge:crops -> c:crops. The vanilla minecraft:* tags are unchanged.
    // If a specific mod's ore/log/crop blocks aren't in these tags, you'll still need mod-specific
    // tags, same as before.
    private static final TagKey<Block> COMMON_ORES = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "ores"));
    private static final TagKey<Block> MINECRAFT_ORES = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("minecraft", "ores"));

    private static final TagKey<Block> COMMON_LOGS = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "logs"));
    private static final TagKey<Block> MINECRAFT_LOGS = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("minecraft", "logs"));

    private static final TagKey<Block> COMMON_CROPS = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "crops"));
    private static final TagKey<Block> MINECRAFT_CROPS = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("minecraft", "crops"));

    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof Level level && level.isClientSide()) return; // run only on server

        Player player = event.getPlayer();
        if (player == null) return;

        Level level = (Level) event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        Block block = state.getBlock();

        // Determine which attribute to check based on tags
        int extraDrops = 0;

        if (matchesAnyTag(block, COMMON_ORES, MINECRAFT_ORES)) {
            extraDrops = calcExtras(player.getAttribute(com.fortunemod.FortuneMod.FORTUNE_MINING));
        } else if (matchesAnyTag(block, COMMON_LOGS, MINECRAFT_LOGS)) {
            extraDrops = calcExtras(player.getAttribute(com.fortunemod.FortuneMod.FORTUNE_WOODCUTTING));
        } else if (matchesAnyTag(block, COMMON_CROPS, MINECRAFT_CROPS)) {
            extraDrops = calcExtras(player.getAttribute(com.fortunemod.FortuneMod.FORTUNE_FARMING));
        } else {
            return; // not a tracked block type
        }

        if (extraDrops <= 0) return; // nothing to do

        // Unchanged: Block.getDrops(BlockState, ServerLevel, BlockPos, BlockEntity, Entity, ItemStack)
        // has the same signature in 1.21.1 as it did in 1.20.1.
        List<ItemStack> drops = Block.getDrops(state, (ServerLevel) level, pos, null, player, player.getMainHandItem());

        for (int i = 0; i < extraDrops; i++) {
            for (ItemStack stack : drops) {
                ItemStack s = stack.copy();
                Block.popResource(level, pos, s);
            }
        }
    }

    private boolean matchesAnyTag(Block block, TagKey<Block> a, TagKey<Block> b) {
        return block.defaultBlockState().is(a) || block.defaultBlockState().is(b);
    }

    // Calculate extras using integer attributes only (guaranteed drops + a chance roll for one more).
    private int calcExtras(AttributeInstance instance) {
        if (instance == null) return 0;
        long val = (long) instance.getValue();
        int guaranteed = (int) (val / 100L);
        int chance = (int) (val % 100L);
        int extra = guaranteed;
        if (chance > 0 && RAND.nextInt(100) < chance) extra++;
        return extra;
    }
}