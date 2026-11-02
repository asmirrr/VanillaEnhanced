package com.vanillaenhanced;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.core.Direction;

/** Right-click air (or sneak-right-click) to choose; right-click ground to build. */
public final class BuildingWandItem extends Item {
    public BuildingWandItem(Properties properties) { super(properties); }
    private void open(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(new SimpleMenuProvider(
                (id, inventory, p) -> new WandMenu(id, inventory, serverPlayer),
                Component.literal("Building Wand")));
        }
    }
    @Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
        open(player);
        return InteractionResult.SUCCESS;
    }
    @Override public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        if (player.isShiftKeyDown()) { open(player); return InteractionResult.SUCCESS; }
        if (context.getClickedFace() != Direction.UP) {
            if (player instanceof ServerPlayer server) server.sendOverlayMessage(Component.literal("Aim at the top of a flat patch of ground."));
            return InteractionResult.SUCCESS;
        }
        if (player instanceof ServerPlayer server) WandStructures.build(server, context.getClickedPos().above(), context.getItemInHand());
        return InteractionResult.SUCCESS;
    }
}
