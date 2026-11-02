package com.vanillaenhanced;

import java.util.Comparator;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public final class ScoutCompassItem extends Item {
    public ScoutCompassItem(Properties properties) { super(properties); }
    @Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level instanceof ServerLevel server) {
            // Filter the bounding-box query to a true 32-block sphere.
            var nearest = server.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(32),
                mob -> mob instanceof Enemy && mob.isAlive() && player.distanceToSqr(mob) <= 32 * 32)
                .stream().min(Comparator.comparingDouble(player::distanceToSqr));
            if (nearest.isEmpty()) player.sendOverlayMessage(Component.translatable("message.vanillaenhanced.no_hostiles"));
            else {
                var mob = nearest.get();
                double dx = mob.getX() - player.getX(), dz = mob.getZ() - player.getZ();
                String direction;
                if (dx * dx + dz * dz < 0.25) direction = "here";
                else {
                    String[] dirs = {"south", "south_west", "west", "north_west", "north", "north_east", "east", "south_east"};
                    int index = Math.floorMod((int)Math.round(Math.atan2(-dx, dz) / (Math.PI / 4)), 8);
                    direction = dirs[index];
                }
                int distance = (int)Math.round(Math.sqrt(player.distanceToSqr(mob)));
                player.sendOverlayMessage(Component.translatable("message.vanillaenhanced.found", mob.getDisplayName(), distance, Component.translatable("direction.vanillaenhanced." + direction)));
            }
        }
        return InteractionResult.SUCCESS;
    }
}
