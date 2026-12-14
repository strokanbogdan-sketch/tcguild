package com.tcguild;

import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraftforge.common.util.EnumHelper;

/** Ранги брони Гильдии. absorb = доля искажения, поглощаемая ПОЛНЫМ комплектом. */
public enum GuildTier {
    NOVICE("novice", 0.10f, 14, new int[]{1, 3, 2, 1}, 20, 0.0f),
    ADEPT("adept", 0.20f, 24, new int[]{2, 5, 4, 2}, 22, 0.0f),
    ARCHMAGE("archmage", 0.50f, 34, new int[]{3, 6, 5, 3}, 26, 1.0f);

    public final String id;
    public final float absorb;
    public final ArmorMaterial material;

    GuildTier(String id, float absorb, int durability, int[] reduction, int enchantability, float toughness) {
        this.id = id;
        this.absorb = absorb;
        // порядок reduction: ботинки, поножи, нагрудник, шлем
        this.material = EnumHelper.addArmorMaterial("TCGUILD_" + id.toUpperCase(), TCGuild.MODID + ":" + id,
                durability, reduction, enchantability, SoundEvents.ITEM_ARMOR_EQUIP_LEATHER, toughness);
    }

    /** Доля общего поглощения, которую даёт каждая деталь (сумма по 4 деталям = 1.0). */
    public static float pieceWeight(EntityEquipmentSlot slot) {
        switch (slot) {
            case CHEST: return 0.35f;
            case LEGS: return 0.25f;
            case HEAD: return 0.20f;
            default: return 0.20f; // FEET
        }
    }
}
