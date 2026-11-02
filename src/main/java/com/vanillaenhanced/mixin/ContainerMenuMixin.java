package com.vanillaenhanced.mixin;

import com.vanillaenhanced.ModItems;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerMenu.class)
public abstract class ContainerMenuMixin {
    @Inject(method = "clicked", at = @At("HEAD"), cancellable = true)
    private void vanillaenhanced$trash(int slotId, int button, ContainerInput action, Player player, CallbackInfo ci) {
        AbstractContainerMenu menu = (AbstractContainerMenu)(Object)this;
        if (action != ContainerInput.QUICK_MOVE || slotId < 0 || slotId >= menu.slots.size() || !menu.getCarried().isEmpty()) return;
        if (!player.getMainHandItem().is(ModItems.TRASH_BAG) && !player.getOffhandItem().is(ModItems.TRASH_BAG)) return;
        Slot slot = menu.slots.get(slotId);
        // Only ordinary player inventory slots; never outputs, other inventories, or the bag itself.
        if (slot.container != player.getInventory() || !slot.hasItem() || !slot.mayPickup(player) || slot.getItem().is(ModItems.TRASH_BAG)) return;
        slot.remove(slot.getItem().getCount());
        slot.setChanged();
        ci.cancel();
    }
}
