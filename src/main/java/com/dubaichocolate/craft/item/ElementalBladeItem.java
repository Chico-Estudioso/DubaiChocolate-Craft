package com.dubaichocolate.craft.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;

/**
 * Hoja Elemental: espada de fuego. Al golpear a un enemigo lo prende fuego
 * durante unos segundos. Los enemigos del Nether no se ven afectados por el
 * fuego, así que contra ellos solo hace el daño de la espada.
 */
public class ElementalBladeItem extends SwordItem {
    public static final float BURN_SECONDS = 4.0F;

    public ElementalBladeItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean hurt = super.hurtEnemy(stack, target, attacker);
        if (hurt && !target.level().isClientSide) {
            target.igniteForSeconds(BURN_SECONDS);
            target.level().playSound(null, target.blockPosition(), SoundEvents.FIRECHARGE_USE,
                    SoundSource.PLAYERS, 0.7F, 1.3F);
        }
        return hurt;
    }
}
