package com.titancombat.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Monarch Vanguard-Class Titan featuring a 3-stage persistent Upgrade Core:
 *  - Stage 1 (Arc Rounds): +25% weapon damage, 2x XO-16 energy siphon (+4 shield/shot)
 *  - Stage 2 (Rearm & Rapid Reload): -35% reload time, +20% fire rate, +40% dash regen
 *  - Stage 3 (Superior Chassis): +100 permanent Max HP, +30% Max Shield, +40% total weapon damage
 * Subsequent Core activations at Stage 3 recharge full Overshield and trigger a 10s Overdrive burst.
 */
public class MonarchTitanEntity extends BaseTitanEntity {
    public static final int MAX_UPGRADE_STAGE = 3;

    private static final EntityDataAccessor<Integer> DATA_UPGRADE_STAGE =
            SynchedEntityData.defineId(MonarchTitanEntity.class, EntityDataSerializers.INT);

    public MonarchTitanEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_UPGRADE_STAGE, 0);
    }

    @Override
    public TitanClass getTitanClass() {
        return TitanClass.MONARCH;
    }

    @Override
    public int getUpgradeCoreStage() {
        return this.entityData.get(DATA_UPGRADE_STAGE);
    }

    public void setUpgradeCoreStage(int stage) {
        int clamped = Math.max(0, Math.min(MAX_UPGRADE_STAGE, stage));
        this.entityData.set(DATA_UPGRADE_STAGE, clamped);
    }

    @Override
    protected double getBonusMaxHealth() {
        return getUpgradeCoreStage() >= 3 ? 100.0D : 0.0D;
    }

    @Override
    protected float getShieldBonusMultiplier() {
        return getUpgradeCoreStage() >= 3 ? 1.3F : 1.0F;
    }

    @Override
    protected float getWeaponDamageMultiplier() {
        int stage = getUpgradeCoreStage();
        if (stage >= 3) return 1.40F;
        if (stage >= 1) return 1.25F;
        return 1.0F;
    }

    @Override
    protected float getFireCooldownMultiplier() {
        return getUpgradeCoreStage() >= 2 ? 0.80F : 1.0F;
    }

    @Override
    protected float getReloadTimeMultiplier() {
        return getUpgradeCoreStage() >= 2 ? 0.65F : 1.0F;
    }

    @Override
    protected float getDashRegenMultiplier() {
        return getUpgradeCoreStage() >= 2 ? 1.40F : 1.0F;
    }

    @Override
    protected float getEnergySiphonAmount() {
        return getUpgradeCoreStage() >= 1 ? 4.0F : 2.0F;
    }

    @Override
    public boolean activateCoreOverdrive(@Nullable Player pilot) {
        if (pilot != null && triggerCoreModule(pilot)) return true;
        if (getCoreCharge() < 100.0F) return false;

        int currentStage = getUpgradeCoreStage();
        if (currentStage >= MAX_UPGRADE_STAGE) {
            return super.activateCoreOverdrive(pilot);
        }

        float oldMaxHp = this.getMaxHealth();
        setCoreCharge(0.0F);
        int nextStage = currentStage + 1;
        setUpgradeCoreStage(nextStage);
        applyConfigStats();

        // Superior Chassis (Stage 3): immediately grant the +100 HP bonus on top of current hull
        float hpGain = this.getMaxHealth() - oldMaxHp;
        if (hpGain > 0.0F) {
            this.setHealth(Math.min(this.getMaxHealth(), this.getHealth() + hpGain));
        }
        // Every Upgrade Core activation restores full Overshield
        setShield(getMaxShield());

        if (!this.level().isClientSide) {
            this.level().playSound(null, this.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 2.5F, 1.1F + nextStage * 0.15F);
            this.level().playSound(null, this.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 2.0F, 1.0F + nextStage * 0.1F);
            if (pilot != null) {
                pilot.sendSystemMessage(Component.translatable("message.titancombat.monarch_upgrade_" + nextStage));
            }
        }
        return true;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("MonarchUpgradeStage", getUpgradeCoreStage());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("MonarchUpgradeStage")) {
            setUpgradeCoreStage(tag.getInt("MonarchUpgradeStage"));
        }
        super.readAdditionalSaveData(tag);
    }
}
