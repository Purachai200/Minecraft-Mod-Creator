package com.obsolete.event;

import com.obsolete.entity.ExoframeEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ExoframeDamageEvents {

    /**
     * Intercepts incoming damage targeting ANY riding pilot (Player, Pillager Raider, or Village Defender).
     * Redirects projectiles (TaCZ, SBW, arrows) and combat hits to the Exoframe chassis so the pilot
     * never dies before the Exoframe itself is destroyed.
     */
    @SubscribeEvent
    public static void onPilotAttacked(LivingAttackEvent event) {
        LivingEntity pilot = event.getEntity();
        if (pilot.getVehicle() instanceof ExoframeEntity exoframe && exoframe.isAlive() && !exoframe.isDying()) {
            DamageSource source = event.getSource();
            if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
                return;
            }
            // Ignore friendly fire from the Exoframe itself or allied units
            if (source.getEntity() == exoframe || (source.getEntity() != null && exoframe.isAlliedTo(source.getEntity()))) {
                event.setCanceled(true);
                return;
            }

            boolean isProjectile = source.getDirectEntity() instanceof Projectile
                    || source.is(DamageTypeTags.IS_PROJECTILE)
                    || source.getMsgId().contains("bullet")
                    || source.getMsgId().contains("tacz")
                    || source.getMsgId().contains("gun");

            // Cancel damage on the seated pilot and redirect full impact to the Exoframe chassis
            event.setCanceled(true);
            exoframe.hurt(source, event.getAmount());

            if (isProjectile) {
                pilot.level().playSound(null, pilot.blockPosition(),
                        SoundEvents.NETHERITE_BLOCK_HIT, SoundSource.PLAYERS, 1.1F, 1.2F);
            }
        }
    }

    /**
     * Suppresses fall damage on any riding pilot while seated inside an Exoframe.
     */
    @SubscribeEvent
    public static void onPilotFall(LivingFallEvent event) {
        LivingEntity pilot = event.getEntity();
        if (pilot.getVehicle() instanceof ExoframeEntity) {
            event.setCanceled(true);
            event.setDistance(0.0F);
            pilot.resetFallDistance();
            pilot.fallDistance = 0.0F;
        }
    }
}
