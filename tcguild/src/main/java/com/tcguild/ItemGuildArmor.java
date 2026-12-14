package com.tcguild;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ItemGuildArmor extends ItemArmor {
    public final GuildTier tier;
    private final EntityEquipmentSlot guildSlot;

    public ItemGuildArmor(GuildTier tier, EntityEquipmentSlot slot) {
        super(tier.material, 0, slot);
        this.tier = tier;
        this.guildSlot = slot;
        setCreativeTab(TCGuild.TAB);
    }

    /** Вклад этой детали в поглощение искажения (0..1). */
    public float getAbsorb() {
        return tier.absorb * GuildTier.pieceWeight(guildSlot);
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EntityEquipmentSlot slot, String type) {
        int layer = slot == EntityEquipmentSlot.LEGS ? 2 : 1;
        return TCGuild.MODID + ":textures/models/armor/guild_" + tier.id + "_layer_" + layer + ".png";
    }

    @Override
    public boolean hasEffect(ItemStack stack) {
        return tier == GuildTier.ARCHMAGE || super.hasEffect(stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add("\u00a79" + I18n.format("tcguild.tooltip.absorb_piece", Math.round(getAbsorb() * 1000f) / 10f));
        tooltip.add("\u00a77" + I18n.format("tcguild.tooltip.absorb_set", Math.round(tier.absorb * 100f)));
        tooltip.add("\u00a78\u00a7o" + I18n.format("tcguild.tooltip.lore." + tier.id));
    }
}
