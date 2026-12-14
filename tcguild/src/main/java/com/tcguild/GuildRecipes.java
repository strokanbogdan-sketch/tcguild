package com.tcguild;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import thaumcraft.api.ThaumcraftApi;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.api.crafting.CrucibleRecipe;
import thaumcraft.api.crafting.InfusionRecipe;
import thaumcraft.api.crafting.ShapedArcaneRecipe;
import thaumcraft.api.items.ItemsTC;

/**
 * Логика крафтов:
 *  Печать Гильдии  - серебро (чистота) + янтарь (сохранение)       - арканный верстак
 *  Очищенная ткань - зачарованная ткань + Victus/Ordo/Praemunio     - тигель
 *  Послушник (10%) - очищенная ткань + серебро                      - арканный верстак
 *  Адепт (20%)     - броня Послушника + талумий + ткань             - инфузия
 *  Архимаг (50%)   - броня Адепта + 2 печати + пустотный металл     - инфузия (сложная)
 *  Скипетр         - серебро + янтарь + печать + талумий            - арканный верстак
 *  Великий скипетр - малый скипетр + печати + ртуть + пустота       - инфузия
 */
public class GuildRecipes {
    private static final ResourceLocation GROUP = new ResourceLocation("");

    private static ResourceLocation rl(String name) {
        return new ResourceLocation(TCGuild.MODID, name);
    }

    public static void register() {
        Item cloth = GuildItems.CLOTH;
        Item seal = GuildItems.SEAL;

        // --- Печать Гильдии ---
        ThaumcraftApi.addArcaneCraftingRecipe(rl("guild_seal"), new ShapedArcaneRecipe(GROUP,
                "GUILD_FOUNDATIONS", 15, new AspectList().add(Aspect.ORDER, 1), new ItemStack(seal),
                " S ", "SAS", " S ",
                'S', "ingotSilver", 'A', ItemsTC.amber));

        // --- Очищенная ткань (x2 за варку) ---
        ThaumcraftApi.addCrucibleRecipe(rl("cleansed_cloth"), new CrucibleRecipe("GUILD_FOUNDATIONS",
                new ItemStack(cloth, 2), new ItemStack(ItemsTC.fabric),
                new AspectList().add(Aspect.LIFE, 10).add(Aspect.ORDER, 10).add(Aspect.PROTECT, 5)));

        // --- Броня Послушника (арканный верстак) ---
        String[][] patterns = {
                {"CSC", "C C"},            // шлем
                {"C C", "CSC", "CCC"},     // нагрудник
                {"CSC", "C C", "C C"},     // поножи
                {"C C", "S S"}             // ботинки
        };
        int[] vis = {10, 20, 15, 8};
        String[] names = {"helm", "chest", "legs", "boots"};
        for (int i = 0; i < 4; i++) {
            ThaumcraftApi.addArcaneCraftingRecipe(rl("guild_novice_" + names[i]), new ShapedArcaneRecipe(GROUP,
                    "GUILD_NOVICE", vis[i], new AspectList().add(Aspect.ORDER, i == 1 ? 2 : 1),
                    new ItemStack(GuildItems.NOVICE[i]), concat(patterns[i], 'C', cloth, 'S', "ingotSilver")));
        }

        // --- Адепт: инфузия поверх брони Послушника ---
        float[] scale = {0.8f, 1.4f, 1.0f, 0.8f};
        for (int i = 0; i < 4; i++) {
            AspectList asp = new AspectList()
                    .add(Aspect.LIFE, Math.round(15 * scale[i]))
                    .add(Aspect.ORDER, Math.round(15 * scale[i]))
                    .add(Aspect.PROTECT, Math.round(10 * scale[i]));
            ThaumcraftApi.addInfusionCraftingRecipe(rl("guild_adept_" + names[i]), new InfusionRecipe(
                    "GUILD_ADEPT", new ItemStack(GuildItems.ADEPT[i]), 3, asp, GuildItems.NOVICE[i],
                    "ingotThaumium", cloth, "ingotThaumium", cloth));
        }

        // --- Архимаг: инфузия поверх брони Адепта ---
        for (int i = 0; i < 4; i++) {
            AspectList asp = new AspectList()
                    .add(Aspect.LIFE, Math.round(30 * scale[i]))
                    .add(Aspect.ORDER, Math.round(30 * scale[i]))
                    .add(Aspect.PROTECT, Math.round(20 * scale[i]))
                    .add(Aspect.LIGHT, Math.round(15 * scale[i]));
            ThaumcraftApi.addInfusionCraftingRecipe(rl("guild_archmage_" + names[i]), new InfusionRecipe(
                    "GUILD_ARCHMAGE", new ItemStack(GuildItems.ARCHMAGE[i]), 6, asp, GuildItems.ADEPT[i],
                    seal, "ingotVoid", cloth, "ingotVoid", seal));
        }

        // --- Скипетр Очищения ---
        ThaumcraftApi.addArcaneCraftingRecipe(rl("scepter_cleansing"), new ShapedArcaneRecipe(GROUP,
                "GUILD_PURIFICATION", 30, new AspectList().add(Aspect.ORDER, 2).add(Aspect.WATER, 1),
                new ItemStack(GuildItems.SCEPTER),
                "SAS", " G ", " T ",
                'S', "ingotSilver", 'A', ItemsTC.amber, 'G', seal, 'T', "ingotThaumium"));

        // --- Великий Скипетр Очищения ---
        ThaumcraftApi.addInfusionCraftingRecipe(rl("scepter_cleansing_greater"), new InfusionRecipe(
                "GUILD_PURIFICATION_GREATER", new ItemStack(GuildItems.SCEPTER_GREATER), 4,
                new AspectList().add(Aspect.LIFE, 30).add(Aspect.ORDER, 30).add(Aspect.WATER, 20).add(Aspect.LIGHT, 20),
                GuildItems.SCEPTER,
                "ingotVoid", seal, ItemsTC.quicksilver, cloth, seal));
    }

    /** Склеивает шаблон и пары символ-ингредиент в один массив для конструктора рецепта. */
    private static Object[] concat(String[] pattern, Object... pairs) {
        Object[] out = new Object[pattern.length + pairs.length];
        System.arraycopy(pattern, 0, out, 0, pattern.length);
        System.arraycopy(pairs, 0, out, pattern.length, pairs.length);
        return out;
    }
}
