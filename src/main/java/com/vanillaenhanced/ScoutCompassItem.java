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
    private static final int SCAN_RADIUS = 32;

    public ScoutCompassItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level instanceof ServerLevel server) {
            // The bounding box narrows the query; the distance check makes it spherical.
            var nearest = server.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(SCAN_RADIUS),
                    mob -> mob instanceof Enemy && mob.isAlive()
                            && player.distanceToSqr(mob) <= SCAN_RADIUS * SCAN_RADIUS)
                    .stream().min(Comparator.comparingDouble(player::distanceToSqr));

            if (nearest.isEmpty()) {
                player.sendOverlayMessage(Component.translatable("message.vanillaenhanced.no_hostiles"));
            } else {
                player.sendOverlayMessage(describeTarget(player, nearest.get()));
            }
        }
        return InteractionResult.SUCCESS;
    }

    private static Component describeTarget(Player player, Mob mob) {
        double dx = mob.getX() - player.getX();
        double dy = mob.getY() - player.getY();
        double dz = mob.getZ() - player.getZ();
        int distance = (int) Math.round(Math.sqrt(player.distanceToSqr(mob)));
        Component direction = Component.translatable("direction.vanillaenhanced." + ScoutCompassDirections.horizontal(dx, dz));
        String vertical = ScoutCompassDirections.vertical(dy);
        if (vertical == null) {
            return Component.translatable("message.vanillaenhanced.found", mob.getDisplayName(), distance, direction);
        }
        return Component.translatable("message.vanillaenhanced.found_vertical", mob.getDisplayName(), distance,
                direction, Component.translatable("direction.vanillaenhanced." + vertical));
    }
}
