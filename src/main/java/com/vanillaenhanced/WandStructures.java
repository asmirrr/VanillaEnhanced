package com.vanillaenhanced;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Plans every block first, then validates the complete site and inventory. */
public final class WandStructures {
    public enum Shape { HUT, SHACK, TOWER }
    public enum Style { OAK, SPRUCE, BIRCH }
    public record Selection(Shape shape, Style style) {
        Selection withShape(Shape value) { return new Selection(value, style); }
        Selection withStyle(Style value) { return new Selection(shape, value); }
    }
    private static final Map<UUID, Selection> selections = new java.util.HashMap<>();
    public static Selection selection(ServerPlayer player) { return selections.getOrDefault(player.getUUID(), new Selection(Shape.HUT, Style.OAK)); }
    public static void select(ServerPlayer player, Selection choice) { selections.put(player.getUUID(), choice); }

    private static Map<BlockPos, BlockState> plan(BlockPos origin, Selection selection) {
        int size = selection.shape == Shape.SHACK ? 5 : 7;
        int height = selection.shape == Shape.SHACK ? 4 : selection.shape == Shape.HUT ? 5 : 9;
        Block plank = switch (selection.style) { case OAK -> Blocks.OAK_PLANKS; case SPRUCE -> Blocks.SPRUCE_PLANKS; case BIRCH -> Blocks.BIRCH_PLANKS; };
        Block log = switch (selection.style) { case OAK -> Blocks.OAK_LOG; case SPRUCE -> Blocks.SPRUCE_LOG; case BIRCH -> Blocks.BIRCH_LOG; };
        Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
        int half = size / 2;
        for (int x = -half; x <= half; x++) for (int z = -half; z <= half; z++) for (int y = 0; y < height; y++) {
            boolean edgeX = Math.abs(x) == half, edgeZ = Math.abs(z) == half;
            boolean wall = edgeX || edgeZ, corner = edgeX && edgeZ;
            Block block = null;
            boolean ladderColumn = selection.shape == Shape.TOWER && x == 0 && z == -half + 1;
            if (ladderColumn && y == height - 1) continue; // Roof access.
            if (ladderColumn && y > 0) continue; // Added after walls for support.
            if (y == 0) block = plank;
            else if (selection.shape == Shape.TOWER && y == 4 && !wall) block = plank;
            else if (y == height - 1) block = selection.shape == Shape.TOWER ? Blocks.COBBLESTONE : plank;
            else if (wall) {
                // A two-block entrance on the south side and windows on each wall.
                if (z == half && x == 0 && y <= 2) continue;
                boolean window = y == 2 && !corner && ((edgeX && z == 0) || (edgeZ && x == 0)) && !(selection.shape == Shape.TOWER && z == -half && x == 0);
                if (window) block = Blocks.GLASS;
                else if (corner) block = log;
                else block = selection.shape == Shape.TOWER ? Blocks.COBBLESTONE : plank;
            }
            if (block != null) blocks.put(origin.offset(x, y, z), block.defaultBlockState());
        }
        if (selection.shape == Shape.TOWER) {
            // Placed after their supporting north wall; the ladder reaches the roof hatch.
            for (int y = 1; y < height - 1; y++)
                blocks.put(origin.offset(0, y, -half + 1), Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH));
        }
        return blocks;
    }
    /** The menu and survival check share the actual plan, so the bill stays accurate. */
    public static Map<Item, Integer> requirements(Selection selection) {
        Map<Item, Integer> needed = new LinkedHashMap<>();
        for (BlockState block : plan(BlockPos.ZERO, selection).values())
            needed.merge(block.getBlock().asItem(), 1, Integer::sum);
        return needed;
    }
    private static Rotation rotationFor(Direction facing) {
        // The original entrance is south: rotate it towards the player.
        return switch (facing) {
            case NORTH -> Rotation.NONE;
            case SOUTH -> Rotation.CLOCKWISE_180;
            case EAST -> Rotation.CLOCKWISE_90;
            case WEST -> Rotation.COUNTERCLOCKWISE_90;
            default -> Rotation.NONE;
        };
    }
    public static void build(ServerPlayer player, BlockPos anchor, ItemStack wand) {
        ServerLevel level = (ServerLevel) player.level();
        Selection choice = selection(player);
        int size = choice.shape == Shape.SHACK ? 5 : 7, height = choice.shape == Shape.SHACK ? 4 : choice.shape == Shape.HUT ? 5 : 9;
        int half = size / 2;
        // The clicked ground is immediately in front of the footprint, rather
        // than its center, so even large buildings are reachable in survival.
        BlockPos origin = anchor.relative(player.getDirection(), half + 1);
        if (origin.getY() < level.getMinY() || origin.getY() + height - 1 >= level.getMaxY()) { fail(player, "The building would be outside the world's height."); return; }
        AABB area = new AABB(origin.getX() - half, origin.getY(), origin.getZ() - half, origin.getX() + half + 1, origin.getY() + height, origin.getZ() + half + 1);
        if (!level.getEntities((Entity)null, area, entity -> !entity.isSpectator()).isEmpty()) { fail(player, "Move players, mobs, and items out of the building area."); return; }
        for (int x = -half; x <= half; x++) for (int z = -half; z <= half; z++) {
            BlockPos ground = origin.offset(x, -1, z);
            if (!level.hasChunkAt(ground) || !level.getWorldBorder().isWithinBounds(ground) || !level.getBlockState(ground).isFaceSturdy(level, ground, Direction.UP)) { fail(player, "A loaded, flat, solid foundation is required under the entire building."); return; }
            for (int y = 0; y < height; y++) {
                BlockPos pos = origin.offset(x, y, z);
                if (!level.getWorldBorder().isWithinBounds(pos) || !level.getBlockState(pos).isAir() || !level.mayInteract(player, pos) || !player.mayUseItemAt(pos, Direction.UP, wand)) { fail(player, "Clear the whole building area and check build permissions."); return; }
            }
        }
        Rotation rotation = rotationFor(player.getDirection());
        Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
        for (var entry : plan(BlockPos.ZERO, choice).entrySet())
            blocks.put(origin.offset(entry.getKey().rotate(rotation)), entry.getValue().rotate(rotation));
        Map<Item, Integer> needed = requirements(choice);
        var inventory = player.getInventory();
        if (!player.isCreative()) {
            for (var entry : needed.entrySet()) {
                int count = 0;
                for (int i = 0; i < inventory.getContainerSize(); i++) {
                    ItemStack stack = inventory.getItem(i);
                    if (stack.is(entry.getKey())) count += stack.getCount();
                }
                if (count < entry.getValue()) { fail(player, "Need " + entry.getValue() + " " + entry.getKey().getName(new ItemStack(entry.getKey())).getString() + " (you have " + count + ")."); return; }
            }
            // Every requirement is satisfied before any item is consumed.
            for (var entry : needed.entrySet()) {
                int remaining = entry.getValue();
                for (int i = 0; i < inventory.getContainerSize() && remaining > 0; i++) {
                    ItemStack stack = inventory.getItem(i);
                    if (stack.is(entry.getKey())) { int used = Math.min(stack.getCount(), remaining); stack.shrink(used); remaining -= used; }
                }
            }
            inventory.setChanged();
        }
        for (var entry : blocks.entrySet()) level.setBlock(entry.getKey(), entry.getValue(), 3);
        player.sendOverlayMessage(Component.literal("Built " + choice.style.name().toLowerCase(java.util.Locale.ROOT) + " " + choice.shape.name().toLowerCase(java.util.Locale.ROOT) + "!"));
    }
    private static void fail(ServerPlayer player, String message) { player.sendOverlayMessage(Component.literal(message)); }
    private WandStructures() {}
}
