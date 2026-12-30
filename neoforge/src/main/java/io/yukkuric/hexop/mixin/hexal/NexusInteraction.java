package io.yukkuric.hexop.mixin.hexal;

import io.yukkuric.hexop.interop.hexal.NexusIntegration;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import ram.talia.hexal.common.blocks.BlockMediafiedStorage;

@Mixin(BlockMediafiedStorage.class)
abstract class NexusInteraction extends Block {
    protected NexusInteraction(Properties properties) {
        super(properties);
    }

    @Override
    protected @Nullable MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        return NexusIntegration.menuProvider(level, pos);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                                BlockHitResult hit) {
        var provider = getMenuProvider(state, level, pos);
        if (provider == null) return InteractionResult.PASS;
        if (!level.isClientSide()) player.openMenu(provider);
        return InteractionResult.SUCCESS;
    }
}
