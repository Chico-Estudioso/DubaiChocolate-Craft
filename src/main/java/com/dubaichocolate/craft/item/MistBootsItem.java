package com.dubaichocolate.craft.item;

import com.dubaichocolate.craft.DubaiChocolateMod;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Botas de Niebla: al llevarlas puestas, si el jugador mantiene agachado en el
 * aire mientras cae, dan un salto extra y caída lenta durante unos segundos.
 * Tiene enfriamiento; no funciona en agua, ni volando, ni montado.
 */
public class MistBootsItem extends ArmorItem {
    public static final int COOLDOWN_TICKS = 60;
    public static final int SLOW_FALL_TICKS = 80;
    private static final double EXTRA_JUMP = 0.55;

    public MistBootsItem(Holder<ArmorMaterial> material, Properties properties) {
        super(material, ArmorItem.Type.BOOTS, properties);
    }

    @EventBusSubscriber(modid = DubaiChocolateMod.MOD_ID)
    public static final class Effect {
        @SubscribeEvent
        public static void onPlayerTick(PlayerTickEvent.Post event) {
            if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide) {
                return;
            }
            if (player.onGround() || player.isInWater() || player.isPassenger()
                    || player.getAbilities().flying || player.isSpectator()) {
                return;
            }
            if (!player.isShiftKeyDown() || player.getDeltaMovement().y >= 0.0) {
                return;
            }
            ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
            if (!(boots.getItem() instanceof MistBootsItem)) {
                return;
            }
            if (player.getCooldowns().isOnCooldown(boots.getItem())) {
                return;
            }
            player.setDeltaMovement(player.getDeltaMovement().x, EXTRA_JUMP, player.getDeltaMovement().z);
            player.hurtMarked = true;
            player.fallDistance = 0.0F;
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, SLOW_FALL_TICKS, 0, false, true));
            player.getCooldowns().addCooldown(boots.getItem(), COOLDOWN_TICKS);
            player.level().playSound(null, player.blockPosition(), SoundEvents.BREEZE_JUMP,
                    SoundSource.PLAYERS, 0.8F, 1.2F);
        }

        private Effect() {
        }
    }
}
