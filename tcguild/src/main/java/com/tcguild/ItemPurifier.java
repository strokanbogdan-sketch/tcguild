package com.tcguild;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.annotation.Nullable;

import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Biomes;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.network.play.server.SPacketChunkData;
import net.minecraft.server.management.PlayerChunkMapEntry;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import thaumcraft.api.aura.AuraHelper;
import thaumcraft.api.items.IRechargable;
import thaumcraft.api.items.RechargeHelper;

/**
 * Скипетр Очищения. Заряжается видимостью (как все заряжаемые предметы Thaumcraft, например на
 * зарядном пьедестале), тратит заряд и вытягивает флюкс из ауры, постепенно очищая
 * заражённые биомы вокруг игрока.
 */
public class ItemPurifier extends Item implements IRechargable {
    private final int radius;
    private final int maxColumns;
    private final int costPerColumn;
    private final int maxCharge;
    private final int cooldown;
    private final boolean greater;

    public ItemPurifier(boolean greater) {
        this.greater = greater;
        this.radius = greater ? 4 : 2;
        this.maxColumns = greater ? 25 : 9;
        this.costPerColumn = greater ? 3 : 2;
        this.maxCharge = greater ? 600 : 150;
        this.cooldown = greater ? 30 : 40;
        setMaxStackSize(1);
        setCreativeTab(TCGuild.TAB);
    }

    @Override
    public int getMaxCharge(ItemStack stack, EntityLivingBase player) {
        return maxCharge;
    }

    @Override
    public EnumChargeDisplay showInHud(ItemStack stack, EntityLivingBase player) {
        return EnumChargeDisplay.NORMAL;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (world.isRemote) return new ActionResult<>(EnumActionResult.SUCCESS, stack);
        if (player.getCooldownTracker().hasCooldown(this)) return new ActionResult<>(EnumActionResult.PASS, stack);

        BlockPos center = player.getPosition();
        List<BlockPos> columns = new ArrayList<>();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                BlockPos p = new BlockPos(center.getX() + dx, center.getY(), center.getZ() + dz);
                if (Taint.isTainted(world.getBiome(p))) columns.add(p);
            }
        }
        if (columns.isEmpty()) {
            player.sendStatusMessage(new TextComponentTranslation("tcguild.purify.nothing"), true);
            return new ActionResult<>(EnumActionResult.FAIL, stack);
        }

        // ближайшие столбцы очищаются первыми; за одно применение не больше maxColumns
        Collections.sort(columns, (a, b) -> Double.compare(a.distanceSq(center), b.distanceSq(center)));
        int n = Math.min(columns.size(), maxColumns);

        if (!player.isCreative()) {
            int charge = Math.max(0, RechargeHelper.getCharge(stack));
            n = Math.min(n, charge / costPerColumn);
            if (n <= 0) {
                player.sendStatusMessage(new TextComponentTranslation("tcguild.purify.nocharge"), true);
                return new ActionResult<>(EnumActionResult.FAIL, stack);
            }
            RechargeHelper.consumeCharge(stack, player, n * costPerColumn);
        }

        Biome replacement = findReplacement(world, center);
        Set<Chunk> changed = new HashSet<>();
        for (int i = 0; i < n; i++) {
            BlockPos p = columns.get(i);
            Chunk chunk = world.getChunkFromBlockCoords(p);
            chunk.getBiomeArray()[(p.getZ() & 15) << 4 | (p.getX() & 15)] = (byte) Biome.getIdForBiome(replacement);
            chunk.markDirty();
            changed.add(chunk);
            if (i % 2 == 0) {
                ((WorldServer) world).spawnParticle(EnumParticleTypes.VILLAGER_HAPPY,
                        p.getX() + 0.5, center.getY() + 1.0, p.getZ() + 0.5, 3, 0.3, 0.5, 0.3, 0.0);
            }
        }

        // очищение вытягивает флюкс из ауры чанка
        AuraHelper.drainFlux(world, center, n * 0.5f, false);

        // отправляем игрокам обновлённые чанки, чтобы цвет биома обновился
        WorldServer ws = (WorldServer) world;
        for (Chunk c : changed) {
            PlayerChunkMapEntry entry = ws.getPlayerChunkMap().getEntry(c.x, c.z);
            if (entry != null) entry.sendPacket(new SPacketChunkData(c, 65535));
        }

        world.playSound(null, center, SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 0.4f, 1.6f);
        player.getCooldownTracker().setCooldown(this, cooldown);
        player.sendStatusMessage(new TextComponentTranslation("tcguild.purify.done", n), true);
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    private static Biome findReplacement(World world, BlockPos c) {
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {-1, -1}, {1, -1}, {-1, 1}};
        for (int step : new int[]{12, 20, 28, 40}) {
            for (int[] d : dirs) {
                Biome b = world.getBiome(c.add(d[0] * step, 0, d[1] * step));
                if (!Taint.isTainted(b)) return b;
            }
        }
        return Biomes.PLAINS;
    }

    // ---- полоска заряда ----
    @Override
    public boolean showDurabilityBar(ItemStack stack) {
        return RechargeHelper.getCharge(stack) < maxCharge;
    }

    @Override
    public double getDurabilityForDisplay(ItemStack stack) {
        return 1.0 - Math.max(0, RechargeHelper.getCharge(stack)) / (double) maxCharge;
    }

    @Override
    public int getRGBDurabilityForDisplay(ItemStack stack) {
        return 0x7FD6FF;
    }

    @Override
    public boolean hasEffect(ItemStack stack) {
        return greater;
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (!isInCreativeTab(tab)) return;
        items.add(new ItemStack(this));
        ItemStack full = new ItemStack(this);
        full.setTagInfo(RechargeHelper.NBT_TAG, new NBTTagInt(maxCharge));
        items.add(full);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add("\u00a79" + I18n.format("tcguild.tooltip.purifier.area", radius * 2 + 1, radius * 2 + 1));
        tooltip.add("\u00a79" + I18n.format("tcguild.tooltip.purifier.cost", costPerColumn));
        tooltip.add("\u00a77" + I18n.format("tcguild.tooltip.purifier.charge",
                Math.max(0, RechargeHelper.getCharge(stack)), maxCharge));
        tooltip.add("\u00a78\u00a7o" + I18n.format(greater ? "tcguild.tooltip.lore.scepter2" : "tcguild.tooltip.lore.scepter1"));
    }
}
