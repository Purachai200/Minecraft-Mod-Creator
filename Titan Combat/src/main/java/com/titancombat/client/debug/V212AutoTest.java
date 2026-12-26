package com.titancombat.client.debug;

import com.titancombat.TitanCombatMod;
import com.titancombat.entity.BaseTitanEntity;
import com.titancombat.entity.ModEntities;
import com.titancombat.entity.MonarchTitanEntity;
import com.titancombat.entity.TitanWeapon;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * TITAN_AUTOTEST=v212: Live QA verification for:
 *  1) Articulated bipedal walking knee-bend animation (side-profile stride shot)
 *  2) NPC Pillager Titan Raiders vs Villager Titan Defenders (alliance, targeting, combat, anti-hijack, NBT)
 */
final class V212AutoTest {
    private static final Map<Integer, Consumer<Minecraft>> STEPS = new HashMap<>();
    private static int clock = 0, at = 0;
    private static volatile boolean serverBusy = false;
    private static int passed = 0, failed = 0;

    private static double bx, by, bz;
    private static int walkerId = -1;
    private static int raiderId = -1;
    private static int defenderId = -1;
    private static int villagerId = -1;
    private static float raiderStartHp = 0.0F;
    private static float defenderStartHp = 0.0F;
    private static float villagerStartHp = 20.0F;

    private V212AutoTest() {}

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
                TitanCombatMod.LOGGER.error("[autotest] V212 step exception", t);
            } finally {
                serverBusy = false;
            }
        });
    }

    private static void check(String name, boolean ok, Object detail) {
        if (ok) passed++; else failed++;
        TitanCombatMod.LOGGER.info("[autotest] V212 CHECK {} ({}) : {}", name, detail, ok ? "PASS" : "FAIL");
    }

    private static void shot(Minecraft mc, String name) {
        Screenshot.grab(mc.gameDirectory, "autotest_" + name + ".png", mc.getMainRenderTarget(), msg -> {});
        TitanCombatMod.LOGGER.info("[autotest] V212 screenshot: autotest_{}.png", name);
    }

    private static void build() {
        // 1. Build clean flat stone arena + spawn walking Monarch for side-profile knee-bend verification
        then(20, mc -> server(mc, (p, l) -> {
            l.setDayTime(6000L);
            l.setWeatherParameters(60000, 0, false, false);
            p.setGameMode(GameType.CREATIVE);

            bx = Math.floor(p.getX()) + 0.5D;
            by = 120.0D;
            bz = Math.floor(p.getZ()) + 0.5D;

            l.getEntitiesOfClass(Entity.class, new AABB(bx - 50, by - 10, bz - 50, bx + 50, by + 30, bz + 50))
                    .stream().filter(e -> !(e instanceof ServerPlayer)).forEach(Entity::discard);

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

            // Place Monarch walking in +Z, camera standing to its right (+X) for crisp side-profile knee shot
            MonarchTitanEntity walker = ModEntities.MONARCH_TITAN.get().create(l);
            walker.moveTo(bx, by, bz - 14.0D, 0.0F, 0.0F);
            walker.setOwner(p);
            walker.setEnergy(walker.getMaxEnergy());
            walker.setAutoMode(BaseTitanEntity.AUTO_FOLLOW);
            l.addFreshEntity(walker);
            walkerId = walker.getId();

            // Put player ahead so Monarch walks continuously in +Z while we snap 3 stride frames
            p.teleportTo(l, bx + 10.0D, by + 1.5D, bz + 16.0D, 118.0F, 8.0F);
        }));

        // Snap 3 sequential frames across Monarch's walking stride (front swing, mid-stance, push-off)
        for (int frame = 1; frame <= 3; frame++) {
            final int fIdx = frame;
            then(fIdx == 1 ? 14 : 7, mc -> {
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                server(mc, (p, l) -> {
                    Entity w = l.getEntity(walkerId);
                    if (w != null) {
                        double dx = w.getX() - (w.getX() + 8.5D);
                        double dy = (w.getY() + 2.3D) - (by + 1.4D + p.getEyeHeight());
                        double dz = w.getZ() - (w.getZ() + 0.5D);
                        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
                        float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
                        p.teleportTo(l, w.getX() + 8.5D, by + 1.4D, w.getZ() + 0.5D, yaw, pitch);
                    }
                });
            });
            then(2, mc -> shot(mc, "v212_monarch_walk_f" + fIdx));
        }

        // Also test piloted RUN (sprint) on Monarch + Ronin (Strider chassis) from side view
        then(6, mc -> server(mc, (p, l) -> {
            Entity w = l.getEntity(walkerId);
            if (w instanceof BaseTitanEntity m) {
                m.setAutoMode(BaseTitanEntity.AUTO_STANDBY);
                m.moveTo(bx, by, bz - 16.0D, 0.0F, 0.0F);
                p.startRiding(m, true);
            }
        }));
        then(6, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            mc.options.keyUp.setDown(true);
            mc.options.keySprint.setDown(true);
        });
        then(14, mc -> shot(mc, "v212_monarch_run_f1"));
        then(8, mc -> shot(mc, "v212_monarch_run_f2"));
        then(4, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.keySprint.setDown(false);
        });

        // Test Ronin (Strider legs) walking side-profile
        then(8, mc -> server(mc, (p, l) -> {
            p.stopRiding();
            Entity oldW = l.getEntity(walkerId);
            if (oldW != null) oldW.discard();
            BaseTitanEntity ronin = ModEntities.RONIN_TITAN.get().create(l);
            ronin.moveTo(bx, by, bz - 12.0D, 0.0F, 0.0F);
            ronin.setOwner(p);
            ronin.setEnergy(ronin.getMaxEnergy());
            ronin.setAutoMode(BaseTitanEntity.AUTO_FOLLOW);
            l.addFreshEntity(ronin);
            walkerId = ronin.getId();
            p.teleportTo(l, bx + 9.0D, by + 1.4D, bz + 14.0D, 118.0F, 8.0F);
        }));
        then(16, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, (p, l) -> {
                Entity w = l.getEntity(walkerId);
                if (w != null) {
                    double dx = -8.5D, dy = (w.getY() + 2.3D) - (by + 1.4D + p.getEyeHeight()), dz = -0.5D;
                    float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
                    float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
                    p.teleportTo(l, w.getX() + 8.5D, by + 1.4D, w.getZ() + 0.5D, yaw, pitch);
                }
            });
        });
        then(2, mc -> shot(mc, "v212_ronin_walk_f1"));

        // 2. Spawn Pillager Raider Titan vs Village Defender Titan + Villager + Survival Player check
        then(12, mc -> server(mc, (p, l) -> {
            Entity oldW = l.getEntity(walkerId);
            if (oldW != null) oldW.discard();

            Villager villager = EntityType.VILLAGER.create(l);
            villager.moveTo(bx - 13.0D, by, bz, -90.0F, 0.0F);
            l.addFreshEntity(villager);
            villagerId = villager.getId();
            villagerStartHp = villager.getHealth();

            BaseTitanEntity defender = ModEntities.BULWARK_TITAN.get().create(l);
            defender.moveTo(bx - 7.0D, by, bz, -90.0F, 0.0F);
            BaseTitanEntity.configureAsNpc(defender, BaseTitanEntity.NPC_VILLAGER_DEFENDER, TitanWeapon.ROTARY_MACHINE_GUN);
            l.addFreshEntity(defender);
            defenderId = defender.getId();
            defenderStartHp = defender.getHealth();

            BaseTitanEntity raider = ModEntities.TROOPER_TITAN.get().create(l);
            raider.moveTo(bx + 10.0D, by, bz, 90.0F, 0.0F);
            BaseTitanEntity.configureAsNpc(raider, BaseTitanEntity.NPC_PILLAGER_RAIDER, TitanWeapon.HEAVY_ASSAULT_RIFLE);
            l.addFreshEntity(raider);
            raiderId = raider.getId();
            raiderStartHp = raider.getHealth();

            // Verify roles, alliances, and anti-hijack lock
            check("raider_configured", raider.isPillagerRaider() && !raider.isAlliedTo(defender) && !raider.isAlliedTo(villager),
                    "role=" + raider.getNpcRole() + ",name=" + raider.getName().getString());
            check("defender_configured_and_allied", defender.isVillagerDefender() && defender.isAlliedTo(villager) && defender.isAlliedTo(p) && !defender.isAlliedTo(raider),
                    "role=" + defender.getNpcRole() + ",name=" + defender.getName().getString());

            // Anti-hijack check: player interacting with Raider Titan must FAIL and not mount it
            InteractionResult interactRes = raider.mobInteract(p, InteractionHand.MAIN_HAND);
            check("cannot_hijack_npc_raider", interactRes == InteractionResult.FAIL && !p.isPassenger(),
                    "res=" + interactRes + ",riding=" + p.isPassenger());

            // Verify all 4 merged Mac helicopters spawn & render cleanly with camo + SafeVehicleGlowingGeoLayer
            var h1 = ModEntities.MI17_HIP.get().create(l);
            var h2 = ModEntities.MI24_HIND.get().create(l);
            var h3 = ModEntities.MI26_HALO.get().create(l);
            var h4 = ModEntities.Z20_EAGLE.get().create(l);
            boolean allHelis = h1 != null && h2 != null && h3 != null && h4 != null;
            if (allHelis) {
                h1.moveTo(bx - 16.0D, by, bz - 16.0D, 0.0F, 0.0F); h1.setCamo(1); l.addFreshEntity(h1);
                h2.moveTo(bx - 4.0D, by, bz - 16.0D, 0.0F, 0.0F);  h2.setCamo(2); l.addFreshEntity(h2);
                h3.moveTo(bx + 10.0D, by, bz - 16.0D, 0.0F, 0.0F); h3.setCamo(3); l.addFreshEntity(h3);
                h4.moveTo(bx + 20.0D, by, bz - 14.0D, 0.0F, 0.0F); h4.setCamo(4); l.addFreshEntity(h4);
            }
            check("merged_mac_helicopters_spawned", allHelis, "mi17,mi24,mi26,z20");

            // Position observer camera for clean wide shot of Raider vs Defender battle
            p.teleportTo(l, bx + 1.5D, by + 6.0D, bz + 16.0D, 180.0F, 16.0F);
        }));

        // Mid-battle screenshot
        then(35, mc -> shot(mc, "v212_raider_vs_defender"));

        // Verify autonomous Titan-vs-Titan engagement + Villager safety + NBT round-trip
        then(65, mc -> server(mc, (p, l) -> {
            Entity re = l.getEntity(raiderId);
            Entity de = l.getEntity(defenderId);
            Entity ve = l.getEntity(villagerId);

            boolean raiderDamaged = re == null || !re.isAlive()
                    || (re instanceof BaseTitanEntity r && (r.getHealth() < raiderStartHp || r.getShield() < r.getMaxShield()));
            boolean defenderDamaged = de == null || !de.isAlive()
                    || (de instanceof BaseTitanEntity d && (d.getHealth() < defenderStartHp || d.getShield() < d.getMaxShield()));
            check("raider_and_defender_engaged", raiderDamaged || defenderDamaged,
                    "raider=" + (re instanceof BaseTitanEntity r ? r.getHealth() + "/sh=" + r.getShield() : "DEAD")
                            + ",defender=" + (de instanceof BaseTitanEntity d ? d.getHealth() + "/sh=" + d.getShield() : "DEAD"));

            boolean villagerSafe = ve instanceof Villager v && v.isAlive() && v.getHealth() >= villagerStartHp;
            check("villager_protected_by_defender", villagerSafe,
                    ve instanceof Villager v ? "villagerHp=" + v.getHealth() : "MISSING");

            // NBT Save/Load Round-Trip for NpcRole + Ejection on death check
            if (de instanceof BaseTitanEntity d) {
                CompoundTag saved = new CompoundTag();
                d.saveWithoutId(saved);
                BaseTitanEntity reloaded = ModEntities.BULWARK_TITAN.get().create(l);
                reloaded.load(saved);
                check("nbt_roundtrip_npc_role", reloaded.isVillagerDefender(), "npcRole=" + reloaded.getNpcRole());
                reloaded.discard();
            } else {
                check("nbt_roundtrip_npc_role", false, "defender missing");
            }

            // Destroy Raider & Defender to verify Pillager + Villager skyward ejection!
            if (re instanceof BaseTitanEntity r && r.isAlive()) {
                r.hurt(l.damageSources().genericKill(), 9999.0F);
                var ejectedPillagers = l.getEntitiesOfClass(net.minecraft.world.entity.monster.Pillager.class, r.getBoundingBox().inflate(6.0D));
                check("raider_ejected_pillager_on_death", !ejectedPillagers.isEmpty(), "pillagers=" + ejectedPillagers.size());
            } else {
                check("raider_ejected_pillager_on_death", false, "raider already dead");
            }
            if (de instanceof BaseTitanEntity d && d.isAlive()) {
                int beforeVillagers = l.getEntitiesOfClass(Villager.class, d.getBoundingBox().inflate(8.0D)).size();
                d.hurt(l.damageSources().genericKill(), 9999.0F);
                int afterVillagers = l.getEntitiesOfClass(Villager.class, d.getBoundingBox().inflate(8.0D)).size();
                check("defender_ejected_villager_on_death", afterVillagers > beforeVillagers,
                        "before=" + beforeVillagers + ",after=" + afterVillagers);
            } else {
                check("defender_ejected_villager_on_death", false, "defender already dead");
            }

            TitanCombatMod.LOGGER.info("[autotest] V212_SUMMARY passed={} failed={} status={}",
                    passed, failed, failed == 0 ? "V212_ALL_PASSED" : "V212_FAILED");
            mc.execute(mc::stop);
        }));
    }
}
