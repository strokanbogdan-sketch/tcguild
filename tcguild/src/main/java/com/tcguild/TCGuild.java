package com.tcguild;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@Mod(modid = TCGuild.MODID, name = "Thaumcraft: White Mages Guild", version = "0.1.0",
        dependencies = "required-after:thaumcraft;required-after:baubles",
        acceptedMinecraftVersions = "[1.12.2]")
public class TCGuild {
    public static final String MODID = "tcguild";

    public static final CreativeTabs TAB = new CreativeTabs("tcguild") {
        @Override
        @SideOnly(Side.CLIENT)
        public ItemStack getTabIconItem() {
            return new ItemStack(GuildItems.SEAL);
        }
    };

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        GuildResearch.register();
        GuildRecipes.register();
    }
}
