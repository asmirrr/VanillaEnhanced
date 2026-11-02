package com.vanillaenhanced;

import java.util.List;
import java.util.ArrayList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

/** A server-owned selection menu. Its decorative items can never be taken. */
public final class WandMenu extends ChestMenu {
    private final ServerPlayer owner;
    private final SimpleContainer choices;
    public WandMenu(int id, Inventory inventory, ServerPlayer owner) {
        this(id, inventory, owner, new SimpleContainer(27));
    }
    private WandMenu(int id, Inventory inventory, ServerPlayer owner, SimpleContainer choices) {
        super(MenuType.GENERIC_9x3, id, inventory, choices, 3);
        this.owner = owner; this.choices = choices; refresh();
    }
    private ItemStack icon(net.minecraft.world.item.Item item, String title, String detail) {
        ItemStack stack = new ItemStack(item);
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(title));
        stack.set(DataComponents.LORE, new ItemLore(List.of(Component.literal(detail))));
        return stack;
    }
    private void refresh() {
        var choice = WandStructures.selection(owner);
        choices.setItem(2, icon(Items.OAK_PLANKS, (choice.shape() == WandStructures.Shape.HUT ? "✓ " : "") + "Hut", "7 x 7, 5 blocks tall"));
        choices.setItem(4, icon(Items.OAK_LOG, (choice.shape() == WandStructures.Shape.SHACK ? "✓ " : "") + "Shack", "5 x 5, 4 blocks tall"));
        choices.setItem(6, icon(Items.COBBLESTONE, (choice.shape() == WandStructures.Shape.TOWER ? "✓ " : "") + "Tower", "7 x 7, 9 blocks tall"));
        choices.setItem(11, icon(Items.OAK_SAPLING, (choice.style() == WandStructures.Style.OAK ? "✓ " : "") + "Oak style", "Oak planks, oak logs, cobblestone and glass"));
        choices.setItem(15, icon(Items.SPRUCE_SAPLING, (choice.style() == WandStructures.Style.SPRUCE ? "✓ " : "") + "Spruce style", "Spruce planks, spruce logs, cobblestone and glass"));
        choices.setItem(22, icon(Items.BOOK, "How to build", "Close menu and right-click a flat patch of ground."));
        broadcastChanges();
    }
    @Override public void clicked(int slot, int button, ContainerInput action, Player player) {
        if (player != owner || action != ContainerInput.PICKUP || (button != 0 && button != 1)) return;
        var selection = WandStructures.selection(owner);
        switch (slot) {
            case 2 -> selection = selection.withShape(WandStructures.Shape.HUT);
            case 4 -> selection = selection.withShape(WandStructures.Shape.SHACK);
            case 6 -> selection = selection.withShape(WandStructures.Shape.TOWER);
            case 10 -> selection = selection.withStyle(WandStructures.Style.OAK);
            case 13 -> selection = selection.withStyle(WandStructures.Style.SPRUCE);
            case 16 -> selection = selection.withStyle(WandStructures.Style.BIRCH);
            default -> { return; }
        }
        WandStructures.select(owner, selection); refresh();
    }
    @Override public ItemStack quickMoveStack(Player player, int slot) { return ItemStack.EMPTY; }
}
