package com.tcguild;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Накопление «искажения» у игрока в заражённых биомах.
 * Броня Гильдии уменьшает прирост на 10/20/50% (полный комплект).
 */
@Mod.EventBusSubscriber(modid = TCGuild.MODID)
public class DistortionHandler {
    public static final String KEY = "tcguild_distortion";
    public static final float MAX = 100f;
    /** Прирост за секунду в заражённом биоме без защиты. */
    public static final float BASE_GAIN = 2.0f;
    /** Спад за секунду вне заражённого биома. */
    public static final float DECAY = 1.0f;

    public static float get(EntityPlayer player) {
        return player.getEntityData().getFloat(KEY);
    }

    public static float getAbsorption(EntityPlayer player) {
        float total = 0f;
        for (ItemStack stack : player.getArmorInventoryList()) {
            if (stack.getItem() instanceof ItemGuildArmor) {
                total += ((ItemGuildArmor) stack.getItem()).getAbsorb();
            }
        }
        return Math.min(total, 0.5f); // жёсткий потолок 50%
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.world.isRemote) return;
        EntityPlayer player = event.player;
        if (player.ticksExisted % 20 != 0) return;
        if (player.isCreative() || player.isSpectator()) return;

        boolean inTaint = Taint.isTainted(player.world.getBiome(player.getPosition()));
        float value = get(player);
        float absorb = getAbsorption(player);

        if (inTaint) {
            value = Math.min(MAX, value + BASE_GAIN * (1f - absorb));
        } else {
            value = Math.max(0f, value - DECAY);
        }
        player.getEntityData().setFloat(KEY, value);
        applyEffects(player, value);

        if (inTaint || value > 0f) {
            player.sendStatusMessage(new TextComponentTranslation("tcguild.distortion.status",
                    (int) value, Math.round(absorb * 100f)), true);
        }
    }

    private static void applyEffects(EntityPlayer p, float v) {
        if (v >= 30f) p.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 80, 0, true, false));
        if (v >= 55f) p.addPotionEffect(new PotionEffect(MobEffects.WEAKNESS, 80, 0, true, false));
        if (v >= 75f) {
            p.addPotionEffect(new PotionEffect(MobEffects.MINING_FATIGUE, 80, 0, true, false));
            p.addPotionEffect(new PotionEffect(MobEffects.HUNGER, 80, 0, true, false));
        }
    }
}
