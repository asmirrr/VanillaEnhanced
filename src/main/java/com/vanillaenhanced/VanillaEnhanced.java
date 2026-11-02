package com.vanillaenhanced;
import net.fabricmc.api.ModInitializer;
public final class VanillaEnhanced implements ModInitializer {
    public static final String ID = "vanillaenhanced";
    @Override public void onInitialize() { ModItems.register(); }
}
