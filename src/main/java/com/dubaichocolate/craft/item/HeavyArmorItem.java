package com.dubaichocolate.craft.item;

import com.dubaichocolate.craft.DubaiChocolateMod;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Armadura Pesada: peto de mucha defensa y dureza que, mientras se lleva
 * puesto, aplica Lentitud I para quitar movilidad.
 */
public class HeavyArmorItem extends ArmorItem {
    public HeavyArmorItem(Holder<ArmorMaterial> material, Properties properties) {
        super(material, ArmorItem.Type.CHESTPLATE, properties);
    }

    @EventBusSubscriber(modid = DubaiChocolateMod.MOD_ID)
    public static final class Effect {
        @SubscribeEvent
        public static void onPlayerTick(PlayerTickEvent.Post event) {
            if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide) {
                return;
            }
            ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
            if (!(chest.getItem() instanceof HeavyArmorItem)) {
                return;
            }
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0,
                    true, false, false));
        }

        private Effect() {
        }
    }
}
