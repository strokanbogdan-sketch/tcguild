package com.tcguild;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = TCGuild.MODID)
public class GuildItems {
    public static final List<Item> ALL = new ArrayList<>();

    /** Порядок слотов в массивах: 0 шлем, 1 нагрудник, 2 поножи, 3 ботинки. */
    public static final EntityEquipmentSlot[] SLOTS = {
            EntityEquipmentSlot.HEAD, EntityEquipmentSlot.CHEST, EntityEquipmentSlot.LEGS, EntityEquipmentSlot.FEET};
    private static final String[] SLOT_NAMES = {"helm", "chest", "legs", "boots"};

    public static final Item SEAL = reg(new Item().setCreativeTab(TCGuild.TAB), "guild_seal");
    public static final Item CLOTH = reg(new Item().setCreativeTab(TCGuild.TAB), "cleansed_cloth");

    public static final ItemGuildArmor[] NOVICE = armorSet(GuildTier.NOVICE);
    public static final ItemGuildArmor[] ADEPT = armorSet(GuildTier.ADEPT);
    public static final ItemGuildArmor[] ARCHMAGE = armorSet(GuildTier.ARCHMAGE);

    public static final Item SCEPTER = reg(new ItemPurifier(false), "scepter_cleansing");
    public static final Item SCEPTER_GREATER = reg(new ItemPurifier(true), "scepter_cleansing_greater");

    static {
        for (GuildTier t : GuildTier.values()) t.material.setRepairItem(new ItemStack(CLOTH));
    }

    private static ItemGuildArmor[] armorSet(GuildTier tier) {
        ItemGuildArmor[] set = new ItemGuildArmor[4];
        for (int i = 0; i < 4; i++) {
            set[i] = (ItemGuildArmor) reg(new ItemGuildArmor(tier, SLOTS[i]), "guild_" + tier.id + "_" + SLOT_NAMES[i]);
        }
        return set;
    }

    private static Item reg(Item item, String name) {
        item.setRegistryName(TCGuild.MODID, name);
        item.setUnlocalizedName(TCGuild.MODID + "." + name);
        ALL.add(item);
        return item;
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(ALL.toArray(new Item[0]));
    }
}
