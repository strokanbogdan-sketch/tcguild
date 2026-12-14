package com.tcguild;

import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;

public final class Taint {
    private Taint() {}

    /** Заражённый (taint) биом Thaumcraft: определяем по имени в реестре / имени класса биома. */
    public static boolean isTainted(Biome biome) {
        if (biome == null) return false;
        ResourceLocation name = biome.getRegistryName();
        if (name != null && name.getResourceDomain().equals("thaumcraft")
                && name.getResourcePath().toLowerCase().contains("taint")) {
            return true;
        }
        return biome.getClass().getSimpleName().toLowerCase().contains("taint");
    }
}
