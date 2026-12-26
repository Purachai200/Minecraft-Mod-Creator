package com.titancombat.client.debug;

import com.titancombat.TitanCombatMod;
import com.titancombat.entity.BaseTitanEntity;
import com.titancombat.entity.ModEntities;
import com.titancombat.entity.MonarchTitanEntity;
import com.titancombat.gui.TitanMenu;
import com.titancombat.item.ModItems;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * TITAN_AUTOTEST=v211: End-to-end live verification for Monarch 3-stage Upgrade Core
 * and Auto-Titan AI (FOLLOW / GUARD / STANDBY + hostile engagement + zero friendly-fire).
 */
final class V211AutoTest {
    private static final Map<Integer, Consumer<Minecraft>> STEPS = new HashMap<>();
    private static int clock = 0, at = 0;
    private static volatile boolean serverBusy = false;
    private static int passed = 0, failed = 0;

    private static int monarchId = -1;
    private static int zombie1Id = -1;
    private static int zombie2Id = -1;
    private static double bx, by, bz;
    private static double followStartDist = 0.0D;
    private static float ownerStartHp = 20.0F;
    private static Vec3 standbyMark = Vec3.ZERO;

    private V211AutoTest() {}

    static void run(Minecraft mc) {
        if (STEPS.isEmpty()) build();
        if (serverBusy) return;
        Consumer<Minecraft> step = STEPS.get(++clock);
        if (step != null) step.accept(mc);
    }

    private static void then(int delay, Consumer<Minecraft> action) {
        at += delay;
        STEPS.put(at, action);
    }

    private static void server(Minecraft mc, BiConsumer<ServerPlayer, ServerLevel> a) {
        serverBusy = true;
        ClientAutoTest.server2(mc, (p, l) -> {
            try {
                a.accept(p, l);
            } catch (Throwable t) {
                failed++;
                TitanCombatMod.LOGGER.error("[autotest] V211 step exception", t);
            } finally {
                serverBusy = false;
            }
        });
    }

    private static void check(String name, boolean ok, Object detail) {
        if (ok) passed++; else failed++;
        TitanCombatMod.LOGGER.info("[autotest] V211 CHECK {} ({}) : {}", name, detail, ok ? "PASS" : "FAIL");
    }

    private static void shot(Minecraft mc, String name) {
        Screenshot.grab(mc.gameDirectory, "autotest_" + name + ".png", mc.getMainRenderTarget(), msg -> {});
        TitanCombatMod.LOGGER.info("[autotest] V211 screenshot: autotest_{}.png", name);
    }

    private static MonarchTitanEntity getMonarch(ServerLevel l) {
        Entity e = l.getEntity(monarchId);
        return e instanceof MonarchTitanEntity m ? m : null;
    }

    private static void build() {
        // 1. Build clean flat stone arena & spawn Monarch with XO-16 Chaingun + ammo + full energy
        then(20, mc -> server(mc, (p, l) -> {
            l.setDayTime(6000L);
            l.setWeatherParameters(60000, 0, false, false);
            p.setGameMode(GameType.SURVIVAL);
            p.setHealth(p.getMaxHealth());

            bx = Math.floor(p.getX()) + 0.5D;
            by = 120.0D;
            bz = Math.floor(p.getZ()) + 0.5D;

            // Clear entities in arena
            l.getEntitiesOfClass(Entity.class, new AABB(bx - 50, by - 10, bz - 50, bx + 50, by + 30, bz + 50))
                    .stream().filter(e -> !(e instanceof ServerPlayer)).forEach(Entity::discard);

            // Build 49x49 flat stone deck at Y=119 with clear air above
            int cx = (int) Math.floor(bx), cz = (int) Math.floor(bz), floorY = (int) by - 1;
            BlockPos.MutableBlockPos mp = new BlockPos.MutableBlockPos();
            for (int dx = -24; dx <= 24; dx++) {
                for (int dz = -24; dz <= 24; dz++) {
                    mp.set(cx + dx, floorY, cz + dz);
                    l.setBlock(mp, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
                    for (int dy = 1; dy <= 10; dy++) {
                        mp.set(cx + dx, floorY + dy, cz + dz);
                        if (!l.getBlockState(mp).isAir()) {
                            l.setBlock(mp, Blocks.AIR.defaultBlockState(), 2);
                        }
                    }
                }
            }

            p.teleportTo(l, bx, by, bz - 4.0D, 0.0F, 0.0F);
            MonarchTitanEntity m = ModEntities.MONARCH_TITAN.get().create(l);
            m.moveTo(bx, by, bz, 0.0F, 0.0F);
            m.setOwner(p);
            m.setEnergy(m.getMaxEnergy());
            m.getTitanInventory().setItem(TitanMenu.WEAPON_SLOT, new ItemStack(ModItems.WEAPON_MODULES.get(com.titancombat.entity.TitanWeapon.XO16_CHAINGUN).get()));
            m.getTitanInventory().setItem(TitanMenu.AMMO_SLOT_1, new ItemStack(ModItems.WEAPON_MAGAZINES.get(com.titancombat.entity.TitanWeapon.XO16_CHAINGUN).get(), 8));
            m.getTitanInventory().setItem(TitanMenu.BATTERY_SLOT, new ItemStack(ModItems.DENSE_FUSION_BATTERY.get()));
            l.addFreshEntity(m);
            monarchId = m.getId();
            p.startRiding(m, true);

            double baseHp = m.getTitanClass().getMaxHealth();
            float baseShield = m.getTitanClass().getMaxShield();
            check("monarch_stage0_base_hp", Math.abs(m.getMaxHealth() - baseHp) < 0.5F, m.getMaxHealth());
            check("monarch_stage0_base_shield", Math.abs(m.getMaxShield() - baseShield) < 0.5F, m.getMaxShield());
        }));

        // 2. Test Monarch Upgrade Core Stages 0 -> 1 -> 2 -> 3
        then(15, mc -> server(mc, (p, l) -> {
            MonarchTitanEntity m = getMonarch(l);
            double baseHp = m.getTitanClass().getMaxHealth();
            float baseShield = m.getTitanClass().getMaxShield();
            m.setShield(10.0F);
            m.setCoreCharge(100.0F);
            boolean s1 = m.activateCoreOverdrive(p);
            check("monarch_upgrade_stage1", s1 && m.getUpgradeCoreStage() == 1 && m.getShield() >= baseShield - 1.0F,
                    "stage=" + m.getUpgradeCoreStage() + ",shield=" + m.getShield() + "/" + baseShield);

            m.setCoreCharge(100.0F);
            boolean s2 = m.activateCoreOverdrive(p);
            check("monarch_upgrade_stage2", s2 && m.getUpgradeCoreStage() == 2, "stage=" + m.getUpgradeCoreStage());

            m.setCoreCharge(100.0F);
            boolean s3 = m.activateCoreOverdrive(p);
            float expectedHp = (float) (baseHp + 100.0D);
            float expectedShield = baseShield * 1.3F;
            check("monarch_upgrade_stage3_superior_chassis",
                    s3 && m.getUpgradeCoreStage() == 3 && Math.abs(m.getMaxHealth() - expectedHp) < 0.5F
                            && Math.abs(m.getMaxShield() - expectedShield) < 0.5F && m.getHealth() >= expectedHp - 1.0F,
                    "stage=" + m.getUpgradeCoreStage() + ",hp=" + m.getHealth() + "/" + m.getMaxHealth() + ",shield=" + m.getMaxShield());
        }));

        // 3. Wait 55 ticks so both applyConfigStats() and cockpit Cold Boot finish, then confirm Stage 3 stats persist!
        then(55, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, (p, l) -> {
                MonarchTitanEntity m = getMonarch(l);
                float expectedHp = (float) (m.getTitanClass().getMaxHealth() + 100.0D);
                float expectedShield = m.getTitanClass().getMaxShield() * 1.3F;
                check("monarch_stage3_persists_after_config_tick",
                        Math.abs(m.getMaxHealth() - expectedHp) < 0.5F && Math.abs(m.getMaxShield() - expectedShield) < 0.5F,
                        "hp=" + m.getMaxHealth() + ",shield=" + m.getMaxShield());
            });
        });

        // Screenshot Monarch HUD showing UPGRADE CORE [III: SUPERIOR CHASSIS]
        then(8, mc -> shot(mc, "v211_monarch_upgrade_hud"));

        // 4. Test Stage 3+ Core activation triggers Overdrive burst (never wasted)
        then(5, mc -> server(mc, (p, l) -> {
            MonarchTitanEntity m = getMonarch(l);
            m.setCoreCharge(100.0F);
            boolean od = m.activateCoreOverdrive(p);
            check("monarch_stage3_overdrive_burst", od && m.isOverdriveActive() && m.getUpgradeCoreStage() == 3,
                    "overdrive=" + m.isOverdriveActive() + ",stage=" + m.getUpgradeCoreStage());
        }));

        // 5. Test Auto-Titan FOLLOW Mode (stands up from sitting & walks toward owner)
        then(15, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            server(mc, (p, l) -> {
                MonarchTitanEntity m = getMonarch(l);
                p.stopRiding();
                m.setSitting(true);
                m.setMechState(com.titancombat.entity.MechState.IDLE);
                p.teleportTo(l, bx, by, bz + 18.0D, 180.0F, 10.0F);
                followStartDist = m.distanceTo(p);
                m.cycleAutoMode(p); // STANDBY -> FOLLOW
                check("auto_mode_follow_set_and_stood_up",
                        m.getAutoMode() == BaseTitanEntity.AUTO_FOLLOW && !m.isSitting(),
                        "mode=" + m.getAutoMode() + ",sitting=" + m.isSitting());
            });
        });

        // Wait 65 ticks for Auto-Titan to walk toward owner
        then(65, mc -> server(mc, (p, l) -> {
            MonarchTitanEntity m = getMonarch(l);
            double endDist = m.distanceTo(p);
            check("auto_titan_followed_owner", endDist < followStartDist - 5.0D,
                    String.format("start=%.1f,end=%.1f", followStartDist, endDist));
        }));

        // 6. Test Auto-Titan Combat Engagement + Zero Owner Friendly-Fire
        then(10, mc -> server(mc, (p, l) -> {
            MonarchTitanEntity m = getMonarch(l);
            p.setHealth(p.getMaxHealth());
            ownerStartHp = p.getHealth();
            // Position owner slightly to the side watching combat
            p.teleportTo(l, m.getX() - 9.0D, by, m.getZ() + 4.0D, -110.0F, 8.0F);

            Zombie z1 = EntityType.ZOMBIE.create(l);
            z1.moveTo(m.getX() + 12.0D, by, m.getZ() + 2.0D, 90.0F, 0.0F);
            z1.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(net.minecraft.world.item.Items.IRON_HELMET));
            l.addFreshEntity(z1);
            zombie1Id = z1.getId();

            Zombie z2 = EntityType.ZOMBIE.create(l);
            z2.moveTo(m.getX() + 14.0D, by, m.getZ() - 2.0D, 90.0F, 0.0F);
            z2.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(net.minecraft.world.item.Items.IRON_HELMET));
            l.addFreshEntity(z2);
            zombie2Id = z2.getId();
        }));

        // Capture mid-combat screenshot after 35 ticks
        then(35, mc -> shot(mc, "v211_autotitan_combat"));

        // Verify zombies damaged/killed and owner took zero damage
        then(55, mc -> server(mc, (p, l) -> {
            Entity e1 = l.getEntity(zombie1Id);
            Entity e2 = l.getEntity(zombie2Id);
            boolean z1HurtOrDead = e1 == null || !e1.isAlive() || (e1 instanceof Zombie z && z.getHealth() < z.getMaxHealth());
            boolean z2HurtOrDead = e2 == null || !e2.isAlive() || (e2 instanceof Zombie z && z.getHealth() < z.getMaxHealth());
            check("auto_titan_engaged_hostiles", z1HurtOrDead || z2HurtOrDead,
                    "z1=" + (e1 == null || !e1.isAlive() ? "DEAD" : ((Zombie) e1).getHealth())
                            + ",z2=" + (e2 == null || !e2.isAlive() ? "DEAD" : ((Zombie) e2).getHealth()));
            check("auto_titan_no_friendly_fire", p.getHealth() >= ownerStartHp,
                    "ownerHp=" + p.getHealth() + "/" + ownerStartHp);
        }));

        // 7. Test GUARD -> STANDBY mode transitions & STANDBY stays stationary
        then(10, mc -> server(mc, (p, l) -> {
            MonarchTitanEntity m = getMonarch(l);
            m.cycleAutoMode(p); // FOLLOW -> GUARD
            check("auto_mode_guard_set", m.getAutoMode() == BaseTitanEntity.AUTO_GUARD, "mode=" + m.getAutoMode());
            m.cycleAutoMode(p); // GUARD -> STANDBY
            check("auto_mode_standby_set", m.getAutoMode() == BaseTitanEntity.AUTO_STANDBY, "mode=" + m.getAutoMode());
            standbyMark = m.position();
            p.teleportTo(l, m.getX() + 16.0D, by, m.getZ(), 90.0F, 0.0F);
        }));

        then(25, mc -> server(mc, (p, l) -> {
            MonarchTitanEntity m = getMonarch(l);
            double drift = m.position().distanceTo(standbyMark);
            check("auto_mode_standby_stationary", drift < 0.75D, String.format("drift=%.2f", drift));

            // 8. NBT Save/Load Round-Trip verification (Stage 3, damaged HP preservation, AutoMode GUARD)
            m.setAutoMode(BaseTitanEntity.AUTO_GUARD);
            m.setHealth(310.0F);
            net.minecraft.nbt.CompoundTag saved = new net.minecraft.nbt.CompoundTag();
            m.saveWithoutId(saved);

            MonarchTitanEntity reloaded = ModEntities.MONARCH_TITAN.get().create(l);
            reloaded.load(saved);
            reloaded.applyConfigStats();
            float expectedHp = (float) (reloaded.getTitanClass().getMaxHealth() + 100.0D);
            float expectedShield = reloaded.getTitanClass().getMaxShield() * 1.3F;
            check("nbt_roundtrip_monarch_stage3_and_hp",
                    reloaded.getUpgradeCoreStage() == 3
                            && Math.abs(reloaded.getMaxHealth() - expectedHp) < 0.5F
                            && Math.abs(reloaded.getHealth() - 310.0F) < 0.5F
                            && Math.abs(reloaded.getMaxShield() - expectedShield) < 0.5F,
                    "stage=" + reloaded.getUpgradeCoreStage() + ",hp=" + reloaded.getHealth() + "/" + reloaded.getMaxHealth() + ",shield=" + reloaded.getMaxShield());
            check("nbt_roundtrip_auto_mode",
                    reloaded.getAutoMode() == BaseTitanEntity.AUTO_GUARD,
                    "autoMode=" + reloaded.getAutoMode());
            reloaded.discard();

            TitanCombatMod.LOGGER.info("[autotest] V211_SUMMARY passed={} failed={} status={}",
                    passed, failed, failed == 0 ? "V211_ALL_PASSED" : "V211_FAILED");
            mc.execute(mc::stop);
        }));
    }
}
