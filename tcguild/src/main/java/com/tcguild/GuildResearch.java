package com.tcguild;

import net.minecraft.util.ResourceLocation;
import thaumcraft.api.ThaumcraftApi;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.api.research.ResearchCategories;

public class GuildResearch {
    public static void register() {
        ResearchCategories.registerCategory("GUILD", "UNLOCKAUROMANCY",
                new AspectList().add(Aspect.ORDER, 1).add(Aspect.LIFE, 1).add(Aspect.LIGHT, 1),
                new ResourceLocation(TCGuild.MODID, "textures/research/cat_guild.png"),
                new ResourceLocation(TCGuild.MODID, "textures/research/guild_back.png"));
        ThaumcraftApi.registerResearchLocation(new ResourceLocation(TCGuild.MODID, "research/guild"));
    }
}
