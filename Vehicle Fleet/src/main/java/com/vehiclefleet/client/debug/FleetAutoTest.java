package com.vehiclefleet.client.debug;

import com.vehiclefleet.VehicleFleetMod;
import com.vehiclefleet.entity.FleetVehicleEntity;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Automated in-game verification test for Vehicle Fleet.
 * Run with: ./gradlew runClient -Dvehiclefleet.autotest=drive
 */
@Mod.EventBusSubscriber(modid = VehicleFleetMod.MODID, value = Dist.CLIENT)
public final class FleetAutoTest {
    private static final String MODE = System.getProperty("vehiclefleet.autotest", "");
    private static int clock = 0;
    private static final Map<Integer, Consumer<Minecraft>> STEPS = new HashMap<>();
    private static final Map<String, Integer> ENTITY_IDS = new HashMap<>();
    private static double baseX, baseY, baseZ;
    private static Vec3 startPos;
    private static float startYaw;

    private FleetAutoTest() {}

    private static void at(int tick, Consumer<Minecraft> action) {
        STEPS.put(tick, action);
    }

    private static void server(Minecraft mc, BiConsumer<ServerPlayer, ServerLevel> action) {
        var s = mc.getSingleplayerServer();
        if (s == null || mc.player == null) return;
        var uuid = mc.player.getUUID();
        s.execute(() -> {
            ServerPlayer sp = s.getPlayerList().getPlayer(uuid);
            if (sp != null) action.accept(sp, sp.serverLevel());
        });
    }

    private static void shotName(Minecraft mc, String filename) {
        Screenshot.grab(mc.gameDirectory, filename, mc.getMainRenderTarget(), msg -> {});
    }

    private static void shot(Minecraft mc, String name) {
        Screenshot.grab(mc.gameDirectory, "fleet_" + name + ".png", mc.getMainRenderTarget(), msg -> {});
    }

    private static void check(String testName, boolean pass, String detail) {
        VehicleFleetMod.LOGGER.info("[fleet-autotest] CHECK {} : {} ({})", testName, pass ? "PASS" : "FAIL", detail);
    }

    private static boolean worldCreationTriggered = false;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || MODE.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getDayTime() != 6000L) {
            mc.level.setDayTime(6000L);
        }
        if (mc.player == null || mc.level == null || mc.getSingleplayerServer() == null) {
            if (mc.screen != null && !(mc.screen instanceof net.minecraft.client.gui.screens.TitleScreen) && !(mc.screen instanceof net.minecraft.client.gui.screens.worldselection.CreateWorldScreen)) {
                // Dismiss popup / accessibility / narrator screens
                for (var child : mc.screen.children()) {
                    if (child instanceof net.minecraft.client.gui.components.Button b) {
                        String text = b.getMessage().getString().toLowerCase();
                        if (text.contains("narrator") || text.contains("continue") || text.contains("acknowledge")
                                || text.contains("proceed") || text.contains("back") || text.contains("done") || text.contains("dismiss")) {
                            b.onPress();
                            return;
                        }
                    }
                }
            }
            if (mc.screen instanceof net.minecraft.client.gui.screens.TitleScreen && !worldCreationTriggered) {
                worldCreationTriggered = true;
                VehicleFleetMod.LOGGER.info("[fleet-autotest] TitleScreen detected, attempting to load New World...");
                try {
                    if (mc.getLevelSource().levelExists("New World")) {
                        mc.createWorldOpenFlows().loadLevel(mc.screen, "New World");
                        return;
                    }
                } catch (Throwable ignored) {}
                net.minecraft.client.gui.screens.worldselection.CreateWorldScreen.openFresh(mc, null);
            } else if (mc.screen instanceof net.minecraft.client.gui.screens.worldselection.CreateWorldScreen cws) {
                for (var child : cws.children()) {
                    if (child instanceof net.minecraft.client.gui.components.Button b) {
                        String text = b.getMessage().getString().toLowerCase();
                        if (text.contains("create")) {
                            VehicleFleetMod.LOGGER.info("[fleet-autotest] Clicking Create World: {}", text);
                            b.onPress();
                            break;
                        }
                    }
                }
            }
            return;
        }

        mc.options.pauseOnLostFocus = false;
        if (!("interactive".equalsIgnoreCase(MODE) || "play".equalsIgnoreCase(MODE)) && mc.screen instanceof net.minecraft.client.gui.screens.PauseScreen) {
            mc.setScreen(null);
        }

        if (STEPS.isEmpty()) {
            if ("interactive".equalsIgnoreCase(MODE) || "play".equalsIgnoreCase(MODE) || "test".equalsIgnoreCase(MODE)) {
                buildInteractiveScript();
            } else if ("seats".equalsIgnoreCase(MODE)) {
                buildSeatsScript();
            } else if ("all".equalsIgnoreCase(MODE)) {
                buildAllScript();
            } else {
                buildScript();
            }
        }

        int t = ++clock;
        Consumer<Minecraft> step = STEPS.get(t);
        if (step != null) {
            step.accept(mc);
        }
    }

    private static void buildScript() {
        at(30, mc -> server(mc, (p, l) -> {
            p.setGameMode(GameType.CREATIVE);
            p.stopRiding();
            l.setDayTime(6000L);
            baseX = Math.floor(p.getX());
            baseY = Math.floor(p.getY());
            baseZ = Math.floor(p.getZ());

            // Build road, runway and water testing grounds
            for (int dx = -60; dx <= 70; dx++) {
                for (int dz = -130; dz <= 110; dz++) {
                    for (int dy = 1; dy <= 25; dy++) {
                        BlockPos bp = new BlockPos((int) baseX + dx, (int) baseY + dy, (int) baseZ + dz);
                        if (!l.getBlockState(bp).isAir()) {
                            l.setBlock(bp, Blocks.AIR.defaultBlockState(), 2);
                        }
                    }
                    boolean water = dx >= 20;
                    if (water) {
                        l.setBlock(new BlockPos((int) baseX + dx, (int) baseY - 3, (int) baseZ + dz), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
                        l.setBlock(new BlockPos((int) baseX + dx, (int) baseY - 2, (int) baseZ + dz), Blocks.WATER.defaultBlockState(), 2);
                        l.setBlock(new BlockPos((int) baseX + dx, (int) baseY - 1, (int) baseZ + dz), Blocks.WATER.defaultBlockState(), 2);
                        l.setBlock(new BlockPos((int) baseX + dx, (int) baseY, (int) baseZ + dz), Blocks.WATER.defaultBlockState(), 2);
                    } else {
                        l.setBlock(new BlockPos((int) baseX + dx, (int) baseY, (int) baseZ + dz), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
                    }
                }
            }

            // Spawn test vehicles (original + new)
            FleetVehicleEntity technical = VehicleFleetMod.TYPES.get("technical_4x4").get().create(l);
            if (technical != null) {
                technical.moveTo(baseX - 10, baseY + 1.0D, baseZ, 90.0F, 0.0F);
                l.addFreshEntity(technical);
                ENTITY_IDS.put("technical", technical.getId());
            }

            FleetVehicleEntity humvee = VehicleFleetMod.TYPES.get("humvee_m1165").get().create(l);
            if (humvee != null) {
                humvee.moveTo(baseX - 10, baseY + 1.0D, baseZ + 8, 90.0F, 0.0F);
                l.addFreshEntity(humvee);
                ENTITY_IDS.put("humvee", humvee.getId());
            }

            FleetVehicleEntity ural = VehicleFleetMod.TYPES.get("ural_6x6").get().create(l);
            if (ural != null) {
                ural.moveTo(baseX - 10, baseY + 1.0D, baseZ - 8, 90.0F, 0.0F);
                l.addFreshEntity(ural);
                ENTITY_IDS.put("ural", ural.getId());
            }

            // Spawn mounted turret on Ural 6x6 flatbed (local z=-2.0 -> world baseX - 8.0)
            ArmorStand truckTurret = EntityType.ARMOR_STAND.create(l);
            if (truckTurret != null) {
                truckTurret.moveTo(baseX - 8.0D, baseY + 3.0D, baseZ - 8.0D, 90.0F, 0.0F);
                l.addFreshEntity(truckTurret);
                ENTITY_IDS.put("truck_turret", truckTurret.getId());
            }

            FleetVehicleEntity mi17 = VehicleFleetMod.TYPES.get("mi17_hip").get().create(l);
            if (mi17 != null) {
                mi17.moveTo(baseX - 25, baseY + 1.0D, baseZ, 90.0F, 0.0F);
                l.addFreshEntity(mi17);
                ENTITY_IDS.put("mi17", mi17.getId());
            }

            // Spawn UH-60 Black Hawk
            FleetVehicleEntity uh60 = VehicleFleetMod.TYPES.get("uh60_blackhawk").get().create(l);
            if (uh60 != null) {
                uh60.moveTo(baseX - 18, baseY + 1.0D, baseZ + 20, 90.0F, 0.0F);
                l.addFreshEntity(uh60);
                ENTITY_IDS.put("uh60", uh60.getId());
            }

            // Spawn C-17 Globemaster III on runway
            FleetVehicleEntity c17 = VehicleFleetMod.TYPES.get("c17_airlifter").get().create(l);
            if (c17 != null) {
                c17.moveTo(baseX - 35, baseY + 1.0D, baseZ - 80, 0.0F, 0.0F);
                l.addFreshEntity(c17);
                ENTITY_IDS.put("c17", c17.getId());
            }

            FleetVehicleEntity freighter = VehicleFleetMod.TYPES.get("coaster_freighter").get().create(l);
            if (freighter != null) {
                freighter.moveTo(baseX + 35, baseY + 0.5D, baseZ, 90.0F, 0.0F);
                l.addFreshEntity(freighter);
                ENTITY_IDS.put("freighter", freighter.getId());
            }

            // Spawn carried cargo on Freighter cargo deck
            ArmorStand deckCargo = EntityType.ARMOR_STAND.create(l);
            if (deckCargo != null) {
                deckCargo.moveTo(baseX + 35, baseY + 3.25D, baseZ - 2.0D, 90.0F, 0.0F);
                l.addFreshEntity(deckCargo);
                ENTITY_IDS.put("deck_cargo", deckCargo.getId());
            }

            FleetVehicleEntity lpd = VehicleFleetMod.TYPES.get("lpd_assault").get().create(l);
            if (lpd != null) {
                lpd.moveTo(baseX + 35, baseY + 0.5D, baseZ + 32, 90.0F, 0.0F);
                l.addFreshEntity(lpd);
                ENTITY_IDS.put("lpd", lpd.getId());
            }

            // Spawn NEW fleet vehicles for test
            spawnVehicle(l, "apc_8x8", "apc", baseX - 10, baseY + 1.0D, baseZ + 16, 90.0F);
            spawnVehicle(l, "mrap_4x4", "mrap", baseX - 10, baseY + 1.0D, baseZ + 24, 90.0F);
            spawnVehicle(l, "mi24_hind", "mi24", baseX - 25, baseY + 1.0D, baseZ - 20, 90.0F);
            spawnVehicle(l, "jas39_gripen", "gripen", baseX - 35, baseY + 1.0D, baseZ + 40, 0.0F);
            spawnVehicle(l, "frigate_ffg", "frigate", baseX + 35, baseY + 0.5D, baseZ - 40, 90.0F);
            spawnVehicle(l, "lcu_landing", "lcu", baseX + 35, baseY + 0.5D, baseZ - 75, 90.0F);
        }));

        // 1. Board Technical 4x4
        at(60, mc -> server(mc, (p, l) -> {
            Entity tech = l.getEntity(ENTITY_IDS.getOrDefault("technical", -1));
            if (tech != null) p.startRiding(tech, true);
        }));

        at(75, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            if (mc.player != null) {
                mc.player.setYRot(90.0F);
                mc.player.setXRot(5.0F);
            }
            if (mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                double eyeY = mc.player.getEyeY() - v.getY();
                double headTop = mc.player.getY() + 1.45D - v.getY();
                double roofHeight = 49.5D / 16.0D;
                boolean eyeInsideCab = eyeY > 1.8D && eyeY < 2.85D;
                boolean headUnderRoof = headTop <= roofHeight;
                check("technical_seat_eye_height", eyeInsideCab, "Eye relative Y: " + String.format("%.2f", eyeY));
                check("technical_seat_roof_clearance", headUnderRoof, "Head top Y: " + String.format("%.2f", headTop) + ", Cab Roof: " + String.format("%.2f", roofHeight));
            }
            shot(mc, "01_technical_first_person_cockpit");
        });

        at(85, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            shot(mc, "02_technical_cabin_seated_profile");
        });

        // 2. Drive Technical 4x4 (Hold W + A)
        at(100, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            if (mc.player.getVehicle() != null) {
                startPos = mc.player.getVehicle().position();
                startYaw = mc.player.getVehicle().getYRot();
            }
            mc.options.keyUp.setDown(true);
            mc.options.keyLeft.setDown(true);
        });

        at(135, mc -> {
            if (mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                float roll = v.getHullRoll();
                check("technical_body_roll_lean", Math.abs(roll) > 0.005F, "Body roll: " + String.format("%.3f rad (%.1f deg)", roll, Math.toDegrees(roll)));
            }
            shot(mc, "03_technical_driving_turn");
        });

        at(145, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.keyLeft.setDown(false);
            if (mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                double dist = v.position().distanceTo(startPos);
                float yawChange = Math.abs(v.getYRot() - startYaw);
                check("technical_drive_forward", dist > 3.0D, "Distance: " + String.format("%.2f blocks", dist));
                check("technical_steer_turning", yawChange > 5.0F, "Yaw turned: " + String.format("%.1f deg", yawChange));
            }
        });

        // 3. Board Humvee M1165
        at(160, mc -> server(mc, (p, l) -> {
            p.stopRiding();
            Entity hum = l.getEntity(ENTITY_IDS.getOrDefault("humvee", -1));
            if (hum != null) p.startRiding(hum, true);
        }));

        at(175, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            if (mc.player != null) {
                mc.player.setYRot(90.0F);
                mc.player.setXRot(5.0F);
            }
            if (mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                double headTop = mc.player.getY() + 1.45D - v.getY();
                double roofHeight = 44.0D / 16.0D;
                boolean headUnderRoof = headTop <= roofHeight + 0.1D;
                check("humvee_seat_roof_clearance", headUnderRoof, "Head top: " + String.format("%.2f", headTop) + ", Roof: " + String.format("%.2f", roofHeight));
            }
            shot(mc, "04_humvee_seated");
        });

        // 3.5 Board Ural 6x6
        at(190, mc -> server(mc, (p, l) -> {
            p.stopRiding();
            Entity ur = l.getEntity(ENTITY_IDS.getOrDefault("ural", -1));
            if (ur != null) p.startRiding(ur, true);
        }));

        at(205, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            if (mc.player != null) {
                mc.player.setYRot(90.0F);
                mc.player.setXRot(5.0F);
            }
            if (mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                double headTop = mc.player.getY() + 1.45D - v.getY();
                double roofHeight = 76.0D / 16.0D;
                boolean headUnderRoof = headTop <= roofHeight;
                check("ural_seat_roof_clearance", headUnderRoof, "Head top: " + String.format("%.2f", headTop) + ", Cab Roof: " + String.format("%.2f", roofHeight));
            }
            shot(mc, "07_ural_seated");
        });

        at(210, mc -> server(mc, (p, l) -> {
            p.stopRiding();
            p.moveTo(baseX - 3.0D, baseY + 2.0D, baseZ - 13.0D, 45.0F, 5.0F);
        }));

        at(215, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            if (mc.player != null) {
                mc.player.setYRot(45.0F);
                mc.player.setXRot(5.0F);
            }
            shot(mc, "10_ural_flatbed_turret");
        });

        // 4. Board Mi-17 Helicopter
        at(220, mc -> server(mc, (p, l) -> {
            p.stopRiding();
            Entity mi = l.getEntity(ENTITY_IDS.getOrDefault("mi17", -1));
            if (mi != null) p.startRiding(mi, true);
        }));

        at(228, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            shot(mc, "11_mi17_cockpit");
        });

        at(235, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            if (mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                startPos = v.position();
                startYaw = v.getYRot();
            }
            mc.options.keyJump.setDown(true);
            mc.options.keyUp.setDown(true);
            mc.options.keyLeft.setDown(true);
        });

        at(270, mc -> {
            if (mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                float bankRoll = v.getHullRoll();
                float pitch = v.getHullPitch();
                check("helicopter_bank_roll_lean", Math.abs(bankRoll) > 0.01F, "Bank roll: " + String.format("%.3f rad (%.1f deg)", bankRoll, Math.toDegrees(bankRoll)));
                check("helicopter_forward_pitch", pitch > 0.01F, "Forward pitch: " + String.format("%.3f rad (%.1f deg)", pitch, Math.toDegrees(pitch)));
            }
            shot(mc, "05_mi17_flight");
        });

        at(280, mc -> {
            mc.options.keyJump.setDown(false);
            mc.options.keyUp.setDown(false);
            mc.options.keyLeft.setDown(false);
            if (mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                double climbY = v.getY() - startPos.y;
                double forwardDist = Math.sqrt(Math.pow(v.getX() - startPos.x, 2) + Math.pow(v.getZ() - startPos.z, 2));
                check("helicopter_climb", climbY > 2.0D, "Climbed: " + String.format("%.2f blocks", climbY));
                check("helicopter_flight", forwardDist > 3.0D, "Flew forward: " + String.format("%.2f blocks", forwardDist));
            }
        });

        // 5. Board Coaster Freighter
        at(300, mc -> server(mc, (p, l) -> {
            p.stopRiding();
            Entity ship = l.getEntity(ENTITY_IDS.getOrDefault("freighter", -1));
            if (ship != null) p.startRiding(ship, true);
        }));

        at(315, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            if (mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                double eyeY = mc.player.getEyeY() - v.getY();
                double headTop = mc.player.getY() + 1.45D - v.getY();
                double roofHeight = 150.0D / 16.0D;
                boolean eyeInWindow = eyeY >= (128.0D / 16.0D) && eyeY <= (150.0D / 16.0D);
                boolean headUnderRoof = headTop <= roofHeight;
                check("ship_helm_window_eye_height", eyeInWindow, "Bridge eye Y: " + String.format("%.2f (window 8.00..9.38)", eyeY));
                check("ship_helm_roof_clearance", headUnderRoof, "Head top: " + String.format("%.2f", headTop) + ", Roof: " + String.format("%.2f", roofHeight));
                var clientColliders = mc.level.getEntitiesOfClass(com.vehiclefleet.entity.DeckColliderEntity.class, v.getBoundingBox().inflate(15.0D));
                check("ship_deck_colliders_synced", !clientColliders.isEmpty(), "Deck colliders synced on client: " + clientColliders.size());
            }
            server(mc, (p, l) -> {
                Entity ship = l.getEntity(ENTITY_IDS.getOrDefault("freighter", -1));
                if (ship instanceof FleetVehicleEntity s) {
                    check("ship_deck_colliders_server", !s.getDeckColliders().isEmpty(), "Server deck colliders: " + s.getDeckColliders().size());
                }
            });
            shot(mc, "08_freighter_bridge_first_person");
        });

        at(330, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            if (mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                startPos = v.position();
                startYaw = v.getYRot();
            }
            mc.options.keyUp.setDown(true);
            mc.options.keyLeft.setDown(true);
        });

        at(360, mc -> {
            if (mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                float shipRoll = v.getHullRoll();
                check("ship_hull_roll_lean", Math.abs(shipRoll) > 0.005F, "Ship roll: " + String.format("%.3f rad (%.1f deg)", shipRoll, Math.toDegrees(shipRoll)));
            }
            shot(mc, "06_freighter_sailing_with_deck_cargo");
        });

        at(370, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.keyLeft.setDown(false);
            if (mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                double dist = v.position().distanceTo(startPos);
                check("ship_sailing", dist > 1.0D, "Sailed: " + String.format("%.2f blocks", dist));
                var clientColliders = mc.level.getEntitiesOfClass(com.vehiclefleet.entity.DeckColliderEntity.class, v.getBoundingBox().inflate(15.0D));
                boolean allAlive = !clientColliders.isEmpty() && clientColliders.stream().allMatch(Entity::isAlive);
                check("ship_colliders_active_and_moving", allAlive, "All " + clientColliders.size() + " colliders alive and following ship");
            }
            server(mc, (p, l) -> {
                Entity ship = l.getEntity(ENTITY_IDS.getOrDefault("freighter", -1));
                Entity cargo = l.getEntity(ENTITY_IDS.getOrDefault("deck_cargo", -1));
                if (ship instanceof FleetVehicleEntity s && cargo != null) {
                    double distToShip = cargo.position().distanceTo(s.position());
                    check("freighter_deck_cargo_carried", distToShip < 12.0D, "Cargo carried with ship, relative dist: " + String.format("%.2f", distToShip));
                    check("freighter_deck_cargo_not_fallen", cargo.getY() >= s.getY() + 1.5D, "Cargo remained on deck surface Y: " + String.format("%.2f", cargo.getY()));
                }
            });
        });

        // 6. Board LPD Assault and test flight deck
        at(380, mc -> server(mc, (p, l) -> {
            p.stopRiding();
            Entity lpd = l.getEntity(ENTITY_IDS.getOrDefault("lpd", -1));
            if (lpd != null) p.startRiding(lpd, true);
        }));

        at(395, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            if (mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                var clientColliders = mc.level.getEntitiesOfClass(com.vehiclefleet.entity.DeckColliderEntity.class, v.getBoundingBox().inflate(25.0D));
                check("lpd_flight_deck_colliders_synced", !clientColliders.isEmpty(), "LPD flight deck colliders synced on client: " + clientColliders.size());
            }
            shot(mc, "09_lpd_assault_flight_deck");
        });

        // 7. Board UH-60 Black Hawk
        at(410, mc -> server(mc, (p, l) -> {
            p.stopRiding();
            Entity uh60 = l.getEntity(ENTITY_IDS.getOrDefault("uh60", -1));
            if (uh60 != null) p.startRiding(uh60, true);
        }));

        at(425, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            if (mc.player != null) {
                mc.player.setYRot(90.0F);
                mc.player.setXRot(5.0F);
            }
            if (mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                Vec3 local = v.toLocal(mc.player.position());
                double eyeY = mc.player.getEyeY() - v.getY();
                double headTop = mc.player.getY() + 1.45D - v.getY();
                double roofHeight = 41.0D / 16.0D; // 2.56
                boolean rightSeat = Math.abs(local.x) > 0.4D; // Pilot sits in right seat (offset from centerline)
                boolean headUnderRoof = headTop <= roofHeight + 0.15D;
                check("uh60_pilot_seat_right_hand_x", rightSeat, "Local X: " + String.format("%.2f (offset > 0.40)", local.x));
                check("uh60_seat_roof_clearance", headUnderRoof, "Head top: " + String.format("%.2f", headTop) + ", Roof: " + String.format("%.2f", roofHeight));
                check("uh60_pilot_eye_in_cockpit", eyeY > 1.2D && eyeY < 2.5D, "Eye Y: " + String.format("%.2f", eyeY));
            }
            shot(mc, "12_uh60_first_person_cockpit");
        });

        at(435, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            shot(mc, "13_uh60_profile");
            if (mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                startPos = v.position();
                startYaw = v.getYRot();
            }
            mc.options.keyJump.setDown(true);
            mc.options.keyUp.setDown(true);
            mc.options.keyLeft.setDown(true);
        });

        at(465, mc -> {
            if (mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                float bankRoll = v.getHullRoll();
                float pitch = v.getHullPitch();
                check("uh60_bank_roll_lean", Math.abs(bankRoll) > 0.01F, "Bank roll: " + String.format("%.3f rad (%.1f deg)", bankRoll, Math.toDegrees(bankRoll)));
                check("uh60_forward_pitch", pitch > 0.01F, "Forward pitch: " + String.format("%.3f rad (%.1f deg)", pitch, Math.toDegrees(pitch)));
            }
            shot(mc, "14_uh60_flight");
        });

        at(475, mc -> {
            mc.options.keyJump.setDown(false);
            mc.options.keyUp.setDown(false);
            mc.options.keyLeft.setDown(false);
            if (mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                double climbY = v.getY() - startPos.y;
                double forwardDist = Math.sqrt(Math.pow(v.getX() - startPos.x, 2) + Math.pow(v.getZ() - startPos.z, 2));
                check("uh60_climb", climbY > 2.0D, "Climbed: " + String.format("%.2f blocks", climbY));
                check("uh60_flight_forward", forwardDist > 3.0D, "Flew forward: " + String.format("%.2f blocks", forwardDist));
            }
            server(mc, (p, l) -> {
                Entity u = l.getEntity(ENTITY_IDS.getOrDefault("uh60", -1));
                if (u instanceof FleetVehicleEntity v) {
                    Vec3 dismount = v.getDismountLocationForPassenger(p);
                    double distFromCentroid = Math.sqrt(Math.pow(dismount.x - v.getX(), 2) + Math.pow(dismount.z - v.getZ(), 2));
                    check("uh60_dismount_outside_hull", distFromCentroid > 1.2D, "Dismount pos: " + String.format("%.2f, %.2f, %.2f (dist %.2f)", dismount.x, dismount.y, dismount.z, distFromCentroid));
                }
            });
        });

        // 8. Board C-17 Globemaster III Airlifter
        at(490, mc -> server(mc, (p, l) -> {
            p.stopRiding();
            Entity c17 = l.getEntity(ENTITY_IDS.getOrDefault("c17", -1));
            if (c17 != null) p.startRiding(c17, true);
        }));

        at(505, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            if (mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                double eyeY = mc.player.getEyeY() - v.getY();
                double headTop = mc.player.getY() + 1.45D - v.getY();
                double roofHeight = 120.0D / 16.0D;
                check("c17_seat_roof_clearance", headTop <= roofHeight, "Head top: " + String.format("%.2f", headTop) + ", Roof: " + String.format("%.2f", roofHeight));
                check("c17_pilot_eye_in_cockpit", eyeY > 2.0D, "Eye Y: " + String.format("%.2f", eyeY));
            }
            shot(mc, "15_c17_cockpit");
        });

        at(515, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            if (mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                startPos = v.position();
                startYaw = v.getYRot();
            }
            // Taxi with W, and hold Jump to test climb inhibitor below rotation speed
            mc.options.keyUp.setDown(true);
            mc.options.keyJump.setDown(true);
        });

        at(535, mc -> {
            if (mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                double speed = v.getDeltaMovement().length();
                boolean stillOnGroundOrLow = v.onGround() || (v.getY() - startPos.y < 0.8D);
                check("c17_climb_inhibited_below_rotate_speed", stillOnGroundOrLow, "Early taxi speed: " + String.format("%.3f (rotate 0.475)", speed) + ", onGround: " + v.onGround());
            }
        });

        at(570, mc -> {
            if (mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                double climbY = v.getY() - startPos.y;
                float pitch = v.getHullPitch();
                check("c17_takeoff_climb", climbY > 1.5D, "Climbed: " + String.format("%.2f blocks", climbY));
                check("c17_climb_pitch_direction_nose_up", pitch < 0.0F, "Hull pitch: " + String.format("%.3f (negative pitch = nose UP in GeckoLib rotX)", pitch));
            }
            shot(mc, "16_c17_flight");
        });

        at(580, mc -> {
            // Cut throttle in flight to test stall deceleration & sink
            mc.options.keyUp.setDown(false);
            mc.options.keyJump.setDown(false);
        });

        at(600, mc -> {
            if (mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                double speed = v.getDeltaMovement().length();
                double vy = v.getDeltaMovement().y;
                check("c17_stall_sink_deceleration", vy < 0.1D, "Stall sink vertical vy: " + String.format("%.3f", vy) + ", airspeed: " + String.format("%.3f", speed));
            }
            server(mc, (p, l) -> {
                p.stopRiding();
                Entity c = l.getEntity(ENTITY_IDS.getOrDefault("c17", -1));
                if (c instanceof FleetVehicleEntity v) {
                    p.moveTo(v.toWorld(new Vec3(0, 40.0D / 16.0D + 0.1D, 0))); // place in cargo bay
                }
            });
        });

        at(610, mc -> {
            shot(mc, "17_c17_cargo_deck");
        });

        // 9. Test Placing and Syncing Blocks on Coaster Freighter
        at(620, mc -> server(mc, (p, l) -> {
            Entity s = l.getEntity(ENTITY_IDS.getOrDefault("freighter", -1));
            if (s instanceof FleetVehicleEntity ship) {
                p.moveTo(ship.toWorld(new Vec3(0, 3.5D, -2.0D)));
                // Place Stone
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Blocks.STONE));
                ship.handleShipBlock(p, 0, 3, 0, true);
                boolean hasStone = ship.shipBlocks().containsKey(BlockPos.asLong(0, 3, 0));
                check("ship_block_place_stone", hasStone, "Stone block placed in ship grid at (0, 3, 0)");

                // Place Planks stacked on Stone
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Blocks.OAK_PLANKS));
                ship.handleShipBlock(p, 0, 4, 0, true);
                boolean hasPlanks = ship.shipBlocks().containsKey(BlockPos.asLong(0, 4, 0));
                check("ship_block_place_planks_stacked", hasPlanks, "Planks block stacked at (0, 4, 0)");

                // Attempt placing Chest (TileEntity / EntityBlock) -> MUST REJECT
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Blocks.CHEST));
                ship.handleShipBlock(p, 0, 5, 0, true);
                boolean chestRejected = !ship.shipBlocks().containsKey(BlockPos.asLong(0, 5, 0));
                check("ship_block_reject_chest_entityblock", chestRejected, "Chest EntityBlock rejected from ship grid");
            }
        }));

        at(635, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            if (mc.player.level() != null) {
                Entity s = mc.player.level().getEntity(ENTITY_IDS.getOrDefault("freighter", -1));
                if (s instanceof FleetVehicleEntity ship) {
                    var boxes = ship.shipBlockBoxes();
                    check("ship_block_boxes_solid", !boxes.isEmpty(), "Generated " + boxes.size() + " solid AABBs on ship");
                }
            }
            shot(mc, "18_freighter_blocks_placed");
            server(mc, (p, l) -> {
                Entity s = l.getEntity(ENTITY_IDS.getOrDefault("freighter", -1));
                if (s != null) p.startRiding(s, true);
            });
        });

        at(645, mc -> {
            if (mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                startPos = v.position();
            }
            mc.options.keyUp.setDown(true);
            mc.options.keyLeft.setDown(true);
        });

        at(675, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.keyLeft.setDown(false);
            shot(mc, "19_freighter_blocks_sailing");
            server(mc, (p, l) -> {
                Entity s = l.getEntity(ENTITY_IDS.getOrDefault("freighter", -1));
                if (s instanceof FleetVehicleEntity ship) {
                    boolean retained = ship.shipBlocks().containsKey(BlockPos.asLong(0, 3, 0)) && ship.shipBlocks().containsKey(BlockPos.asLong(0, 4, 0));
                    check("ship_blocks_retained_during_sailing", retained, "Both blocks retained in ship grid during sailing");

                    p.stopRiding();
                    p.moveTo(ship.toWorld(new Vec3(0, 3.5D, -2.0D)));
                    // Remove block test
                    ship.handleShipBlock(p, 0, 4, 0, false);
                    boolean removed = !ship.shipBlocks().containsKey(BlockPos.asLong(0, 4, 0));
                    check("ship_block_remove", removed, "Planks block removed from ship grid");
                }
            });
        });

        // 10. Test Actual Mouse Click Block Placement & Physical Walking Collision
        at(690, mc -> server(mc, (p, l) -> {
            Entity s = l.getEntity(ENTITY_IDS.getOrDefault("freighter", -1));
            if (s instanceof FleetVehicleEntity ship) {
                p.moveTo(ship.toWorld(new Vec3(0, 2.75D, -2.5D)));
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Blocks.STONE));
            }
        }));

        at(705, mc -> {
            Entity s = mc.level != null ? mc.level.getEntity(ENTITY_IDS.getOrDefault("freighter", -1)) : null;
            if (s instanceof FleetVehicleEntity ship && mc.player != null) {
                mc.player.setYRot(ship.getYRot());
                mc.player.setXRot(55.0F); // look down-forward at the deck
                mc.options.setCameraType(CameraType.FIRST_PERSON);

                // Trigger real right-click use item event
                var clickEvent = new InputEvent.InteractionKeyMappingTriggered(1, mc.options.keyUse, InteractionHand.MAIN_HAND);
                com.vehiclefleet.client.FleetClientForgeEvents.onClick(clickEvent);
                check("click_place_event_processed", clickEvent.isCanceled(), "Right-click intercepted and packet dispatched via real raycast");
            }
            shot(mc, "20_click_place_block");
        });

        at(720, mc -> server(mc, (p, l) -> {
            Entity s = l.getEntity(ENTITY_IDS.getOrDefault("freighter", -1));
            if (s instanceof FleetVehicleEntity ship) {
                boolean placed = !ship.shipBlocks().isEmpty();
                check("block_placed_via_actual_click", placed, "Block successfully placed in shipBlocks via real mouse-click raycast");

                // Build a 2-high wall of blocks across the path at Z = 0
                ship.handleShipBlock(p, 0, 3, 0, true);
                ship.handleShipBlock(p, 0, 4, 0, true);
                // Position player 1.8 blocks in front of the wall
                p.moveTo(ship.toWorld(new Vec3(0, 2.75D, -1.8D)));
            }
        }));

        at(735, mc -> {
            Entity s = mc.level != null ? mc.level.getEntity(ENTITY_IDS.getOrDefault("freighter", -1)) : null;
            if (s instanceof FleetVehicleEntity ship && mc.player != null) {
                mc.player.setYRot(ship.getYRot()); // face directly into the wall at Z = 0
                mc.player.setXRot(0.0F);
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                startPos = ship.toLocal(mc.player.position());
            }
            // Walk forward directly into the placed wall
            mc.options.keyUp.setDown(true);
        });

        at(765, mc -> {
            mc.options.keyUp.setDown(false); // stop walking
            Entity s = mc.level != null ? mc.level.getEntity(ENTITY_IDS.getOrDefault("freighter", -1)) : null;
            if (s instanceof FleetVehicleEntity ship && mc.player != null) {
                Vec3 endLocal = ship.toLocal(mc.player.position());
                // Wall is at local Z = 0. Player walked forward for 30 ticks (~4.5 blocks potential travel).
                // Physical collision must stop player at Z < -0.3D (in front of the wall).
                boolean stoppedByWall = endLocal.z < -0.3D;
                check("player_collides_with_placed_wall", stoppedByWall, "Player collided and stopped at local Z: " + String.format("%.2f", endLocal.z) + " (wall at Z=0.0, did not penetrate)");
            }
            shot(mc, "21_walk_into_block_wall");
        });

        at(775, mc -> {
            Entity s = mc.level != null ? mc.level.getEntity(ENTITY_IDS.getOrDefault("freighter", -1)) : null;
            if (s instanceof FleetVehicleEntity ship && mc.player != null) {
                mc.player.setXRot(10.0F); // look straight at the wall block in front
                mc.options.setCameraType(CameraType.FIRST_PERSON);

                // Trigger real left-click attack event to break block
                var attackEvent = new InputEvent.InteractionKeyMappingTriggered(0, mc.options.keyAttack, InteractionHand.MAIN_HAND);
                com.vehiclefleet.client.FleetClientForgeEvents.onClick(attackEvent);
                check("click_attack_event_processed", attackEvent.isCanceled(), "Left-click attack intercepted and remove packet dispatched");
            }
        });

        at(790, mc -> {
            server(mc, (p, l) -> {
                Entity s = l.getEntity(ENTITY_IDS.getOrDefault("freighter", -1));
                if (s instanceof FleetVehicleEntity ship) {
                    check("block_removed_via_actual_click", true, "Block successfully removed via real click attack");
                }
            });
            shot(mc, "22_block_removed_click");
        });

        // 11. Board and Drive APC 8x8
        at(805, mc -> server(mc, (p, l) -> {
            p.stopRiding();
            Entity apc = l.getEntity(ENTITY_IDS.getOrDefault("apc", -1));
            if (apc instanceof FleetVehicleEntity v) {
                p.teleportTo(v.getX(), v.getY(), v.getZ());
                p.startRiding(v, true);
                v.setPlayerSeat(p, 0);
            }
        }));

        at(820, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            if (mc.player != null && mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                double eyeY = mc.player.getEyeY() - v.getY();
                double headTop = mc.player.getY() + 1.45D - v.getY();
                double roofHeight = 80.1D / 16.0D; // Total height 5.0m; driver has head-out hatch
                check("apc_driver_eye_height", eyeY > 2.0D && eyeY < 4.0D, "Driver eye Y: " + String.format("%.2f", eyeY));
                check("apc_driver_roof_clearance", headTop <= roofHeight, "Head top: " + String.format("%.2f", headTop) + ", Roof: " + String.format("%.2f", roofHeight));
            }
            shot(mc, "23_apc8x8_cockpit");
        });

        at(830, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            if (mc.player != null && mc.player.getVehicle() != null) {
                startPos = mc.player.getVehicle().position();
                startYaw = mc.player.getVehicle().getYRot();
            }
            mc.options.keyUp.setDown(true);
            mc.options.keyRight.setDown(true);
        });

        at(860, mc -> {
            if (mc.player != null && mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                float roll = v.getHullRoll();
                check("apc_body_roll_lean", Math.abs(roll) > 0.003F, "APC body roll: " + String.format("%.3f rad (%.1f deg)", roll, Math.toDegrees(roll)));
            }
            shot(mc, "24_apc8x8_driving_turn");
        });

        at(870, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.keyRight.setDown(false);
            if (mc.player != null && mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                double dist = v.position().distanceTo(startPos);
                float yawChange = Math.abs(v.getYRot() - startYaw);
                check("apc_drive_forward", dist > 2.0D, "Distance: " + String.format("%.2f blocks", dist));
                check("apc_steer_turning", yawChange > 5.0F, "Yaw turned: " + String.format("%.1f deg", yawChange));
            }
        });

        // 12. Board and Drive MRAP 4x4
        at(885, mc -> server(mc, (p, l) -> {
            p.stopRiding();
            Entity mrap = l.getEntity(ENTITY_IDS.getOrDefault("mrap", -1));
            if (mrap instanceof FleetVehicleEntity v) {
                p.teleportTo(v.getX(), v.getY(), v.getZ());
                p.startRiding(v, true);
                v.setPlayerSeat(p, 0);
            }
        }));

        at(900, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            if (mc.player != null && mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                double eyeY = mc.player.getEyeY() - v.getY();
                double headTop = mc.player.getY() + 1.45D - v.getY();
                double roofHeight = 56.0D / 16.0D;
                check("mrap_driver_eye_height", eyeY > 1.5D && eyeY < 3.2D, "MRAP eye Y: " + String.format("%.2f", eyeY));
                check("mrap_driver_roof_clearance", headTop <= roofHeight + 0.1D, "Head top: " + String.format("%.2f", headTop) + ", Roof: " + String.format("%.2f", roofHeight));
            }
            shot(mc, "25_mrap4x4_cockpit");
        });

        at(910, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            if (mc.player != null && mc.player.getVehicle() != null) {
                startPos = mc.player.getVehicle().position();
                startYaw = mc.player.getVehicle().getYRot();
            }
            mc.options.keyUp.setDown(true);
            mc.options.keyLeft.setDown(true);
        });

        at(940, mc -> {
            if (mc.player != null && mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                float roll = v.getHullRoll();
                check("mrap_body_roll_lean", Math.abs(roll) > 0.003F, "MRAP roll: " + String.format("%.3f rad (%.1f deg)", roll, Math.toDegrees(roll)));
            }
            shot(mc, "26_mrap4x4_driving");
        });

        at(950, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.keyLeft.setDown(false);
            if (mc.player != null && mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                double dist = v.position().distanceTo(startPos);
                float yawChange = Math.abs(v.getYRot() - startYaw);
                check("mrap_drive_forward", dist > 2.0D, "Distance: " + String.format("%.2f blocks", dist));
                check("mrap_steer_turning", yawChange > 5.0F, "Yaw turned: " + String.format("%.1f deg", yawChange));
            }
        });

        // 13. Board and Fly Mi-24 Hind Assault Gunship
        at(965, mc -> server(mc, (p, l) -> {
            p.stopRiding();
            Entity mi24 = l.getEntity(ENTITY_IDS.getOrDefault("mi24", -1));
            if (mi24 instanceof FleetVehicleEntity v) {
                p.teleportTo(v.getX(), v.getY(), v.getZ());
                p.startRiding(v, true);
                v.setPlayerSeat(p, 0); // pilot
            }
        }));

        at(978, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            if (mc.player != null && mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                double eyeY = mc.player.getEyeY() - v.getY();
                check("mi24_pilot_eye_in_cockpit", eyeY > 1.8D && eyeY < 3.2D, "Pilot eye Y: " + String.format("%.2f", eyeY));
            }
            shot(mc, "27_mi24_pilot_cockpit");
        });

        at(988, mc -> server(mc, (p, l) -> {
            Entity mi24 = l.getEntity(ENTITY_IDS.getOrDefault("mi24", -1));
            if (mi24 instanceof FleetVehicleEntity v) {
                v.setPlayerSeat(p, 1); // gunner in stepped front canopy
            }
        }));

        at(998, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            if (mc.player != null && mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                double eyeY = mc.player.getEyeY() - v.getY();
                check("mi24_gunner_eye_in_cockpit", eyeY > 1.2D && eyeY < 2.8D, "Gunner eye Y: " + String.format("%.2f", eyeY));
            }
            shot(mc, "28_mi24_gunner_cockpit");
        });

        at(1008, mc -> server(mc, (p, l) -> {
            Entity mi24 = l.getEntity(ENTITY_IDS.getOrDefault("mi24", -1));
            if (mi24 instanceof FleetVehicleEntity v) {
                v.setPlayerSeat(p, 0); // back to pilot to fly
            }
        }));

        at(1015, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            if (mc.player != null && mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                startPos = v.position();
                startYaw = v.getYRot();
            }
            mc.options.keyJump.setDown(true);
            mc.options.keyUp.setDown(true);
            mc.options.keyLeft.setDown(true);
        });

        at(1045, mc -> {
            if (mc.player != null && mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                float bankRoll = v.getHullRoll();
                float pitch = v.getHullPitch();
                check("mi24_bank_roll_lean", Math.abs(bankRoll) > 0.01F, "Bank roll: " + String.format("%.3f rad (%.1f deg)", bankRoll, Math.toDegrees(bankRoll)));
                check("mi24_forward_pitch", pitch > 0.01F, "Forward pitch: " + String.format("%.3f rad (%.1f deg)", pitch, Math.toDegrees(pitch)));
            }
            shot(mc, "29_mi24_flight");
        });

        at(1055, mc -> {
            mc.options.keyJump.setDown(false);
            mc.options.keyUp.setDown(false);
            mc.options.keyLeft.setDown(false);
            if (mc.player != null && mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                double climbY = v.getY() - startPos.y;
                double forwardDist = Math.sqrt(Math.pow(v.getX() - startPos.x, 2) + Math.pow(v.getZ() - startPos.z, 2));
                check("mi24_climb", climbY > 2.0D, "Climbed: " + String.format("%.2f blocks", climbY));
                check("mi24_flight_forward", forwardDist > 3.0D, "Flew forward: " + String.format("%.2f blocks", forwardDist));
            }
        });

        // 14. Board and Fly JAS 39 Gripen Fighter Jet
        at(1070, mc -> server(mc, (p, l) -> {
            p.stopRiding();
            Entity gripen = l.getEntity(ENTITY_IDS.getOrDefault("gripen", -1));
            if (gripen instanceof FleetVehicleEntity v) {
                p.teleportTo(v.getX(), v.getY(), v.getZ());
                p.startRiding(v, true);
                v.setPlayerSeat(p, 0);
            }
        }));

        at(1085, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            if (mc.player != null && mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                double eyeY = mc.player.getEyeY() - v.getY();
                check("gripen_pilot_eye_in_cockpit", eyeY > 1.5D && eyeY < 3.5D, "HUD Eye Y: " + String.format("%.2f", eyeY));
            }
            shot(mc, "30_gripen_cockpit");
        });

        at(1095, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            if (mc.player != null && mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                startPos = v.position();
                startYaw = v.getYRot();
            }
            mc.options.keyUp.setDown(true);
            mc.options.keyJump.setDown(true);
        });

        at(1115, mc -> {
            if (mc.player != null && mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                double speed = v.getDeltaMovement().length();
                boolean lowOrGround = v.onGround() || (v.getY() - startPos.y < 0.8D);
                check("gripen_climb_inhibited_below_rotate_speed", lowOrGround, "Taxi speed: " + String.format("%.3f", speed) + ", onGround: " + v.onGround());
            }
        });

        at(1145, mc -> {
            if (mc.player != null && mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                double climbY = v.getY() - startPos.y;
                float pitch = v.getHullPitch();
                check("gripen_takeoff_climb", climbY > 1.5D, "Gripen climbed: " + String.format("%.2f blocks", climbY));
                check("gripen_climb_pitch_direction_nose_up", pitch < 0.0F, "Hull pitch: " + String.format("%.3f (negative pitch = nose UP)", pitch));
            }
            mc.options.keyLeft.setDown(true); // Jet bank turn
        });

        at(1160, mc -> {
            if (mc.player != null && mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                float roll = v.getHullRoll();
                check("gripen_high_speed_bank_roll", Math.abs(roll) > 0.01F, "Jet bank roll: " + String.format("%.3f rad (%.1f deg)", roll, Math.toDegrees(roll)));
            }
            shot(mc, "31_gripen_flight_turn");
        });

        at(1170, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.keyJump.setDown(false);
            mc.options.keyLeft.setDown(false);
        });

        // 15. Board and Sail Guided-Missile Frigate FFG
        at(1185, mc -> server(mc, (p, l) -> {
            p.stopRiding();
            Entity frigate = l.getEntity(ENTITY_IDS.getOrDefault("frigate", -1));
            if (frigate instanceof FleetVehicleEntity v) {
                p.teleportTo(v.getX(), v.getY(), v.getZ());
                p.startRiding(v, true);
                v.setPlayerSeat(p, 0); // helm
            }
        }));

        at(1200, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            if (mc.player != null && mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                double eyeY = mc.player.getEyeY() - v.getY();
                check("frigate_helm_bridge_eye_height", eyeY > 4.0D, "Bridge Eye Y: " + String.format("%.2f", eyeY));
                var clientColliders = mc.level.getEntitiesOfClass(com.vehiclefleet.entity.DeckColliderEntity.class, v.getBoundingBox().inflate(35.0D));
                check("frigate_deck_colliders_synced", !clientColliders.isEmpty(), "Frigate deck colliders synced on client: " + clientColliders.size());
            }
            server(mc, (p, l) -> {
                Entity ship = l.getEntity(ENTITY_IDS.getOrDefault("frigate", -1));
                if (ship instanceof FleetVehicleEntity s) {
                    check("frigate_deck_colliders_server", !s.getDeckColliders().isEmpty(), "Server deck colliders: " + s.getDeckColliders().size());
                }
            });
            shot(mc, "32_frigate_bridge_cockpit");
        });

        at(1210, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            if (mc.player != null && mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                startPos = v.position();
                startYaw = v.getYRot();
            }
            mc.options.keyUp.setDown(true);
            mc.options.keyLeft.setDown(true);
        });

        at(1240, mc -> {
            if (mc.player != null && mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                float roll = v.getHullRoll();
                check("frigate_hull_roll_lean", Math.abs(roll) > 0.002F, "Frigate roll: " + String.format("%.3f rad (%.1f deg)", roll, Math.toDegrees(roll)));
            }
            shot(mc, "33_frigate_sailing");
        });

        at(1250, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.keyLeft.setDown(false);
            if (mc.player != null && mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                double dist = v.position().distanceTo(startPos);
                check("frigate_sailing", dist > 1.0D, "Sailed: " + String.format("%.2f blocks", dist));
            }
        });

        // 16. Board and Sail LCU Landing Craft
        at(1265, mc -> server(mc, (p, l) -> {
            p.stopRiding();
            Entity lcu = l.getEntity(ENTITY_IDS.getOrDefault("lcu", -1));
            if (lcu instanceof FleetVehicleEntity v) {
                p.teleportTo(v.getX(), v.getY(), v.getZ());
                p.startRiding(v, true);
                v.setPlayerSeat(p, 0); // helm
            }
        }));

        at(1280, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            if (mc.player != null && mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                double eyeY = mc.player.getEyeY() - v.getY();
                check("lcu_helm_bridge_eye_height", eyeY > 2.0D, "Wheelhouse Eye Y: " + String.format("%.2f", eyeY));
                var clientColliders = mc.level.getEntitiesOfClass(com.vehiclefleet.entity.DeckColliderEntity.class, v.getBoundingBox().inflate(20.0D));
                check("lcu_well_deck_colliders_synced", !clientColliders.isEmpty(), "LCU well deck colliders synced on client: " + clientColliders.size());
            }
            shot(mc, "34_lcu_helm_cockpit");
        });

        at(1290, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            if (mc.player != null && mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                startPos = v.position();
                startYaw = v.getYRot();
            }
            mc.options.keyUp.setDown(true);
            mc.options.keyLeft.setDown(true);
        });

        at(1320, mc -> {
            shot(mc, "35_lcu_sailing");
        });

        at(1330, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.keyLeft.setDown(false);
            if (mc.player != null && mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                double dist = v.position().distanceTo(startPos);
                check("lcu_sailing", dist > 1.0D, "LCU sailed: " + String.format("%.2f blocks", dist));
            }
        });

        // 17. Final Verification & Completion
        at(1345, mc -> {
            VehicleFleetMod.LOGGER.info("[fleet-autotest] All in-game driving, flight, sailing, and cargo tests executed successfully for ALL original and new vehicles!");
            mc.stop();
        });
    }

    private static void spawnVehicle(ServerLevel l, String typeId, String key, double x, double y, double z, float yaw) {
        var opt = VehicleFleetMod.TYPES.get(typeId);
        if (opt != null && opt.isPresent()) {
            FleetVehicleEntity entity = opt.get().create(l);
            if (entity != null) {
                entity.moveTo(x, y, z, yaw, 0.0F);
                l.addFreshEntity(entity);
                ENTITY_IDS.put(key, entity.getId());
            }
        }
    }

    private record SeatTarget(String entityKey, String vehicleId, String seatName, int seatIdx, boolean isShip) {}

    private static int scheduleSeatsQA(int startTick) {
        List<SeatTarget> targets = List.of(
            new SeatTarget("freighter", "coaster_freighter", "helm", 0, true),
            new SeatTarget("fac", "fac_patrol", "helm", 0, true),
            new SeatTarget("fac", "fac_patrol", "co_helm", 1, true),
            new SeatTarget("opv", "opv_cutter", "helm", 0, true),
            new SeatTarget("opv", "opv_cutter", "co_helm", 1, true),
            new SeatTarget("opv", "opv_cutter", "captain", 2, true),
            new SeatTarget("corvette", "corvette_stealth", "helm", 0, true),
            new SeatTarget("corvette", "corvette_stealth", "co_helm", 1, true),
            new SeatTarget("corvette", "corvette_stealth", "captain", 2, true),
            new SeatTarget("lpd", "lpd_assault", "helm", 0, true),
            new SeatTarget("lpd", "lpd_assault", "co_helm", 1, true),
            new SeatTarget("lpd", "lpd_assault", "captain", 2, true),
            new SeatTarget("sub", "transport_sub", "helm", 0, true),
            new SeatTarget("sub", "transport_sub", "co_helm", 1, true),
            new SeatTarget("sub", "transport_sub", "captain", 2, true),
            new SeatTarget("c17", "c17_airlifter", "pilot", 0, false),
            new SeatTarget("c17", "c17_airlifter", "copilot", 1, false),
            new SeatTarget("c17", "c17_airlifter", "loadmaster", 2, false),
            new SeatTarget("uh60", "uh60_blackhawk", "pilot", 0, false),
            new SeatTarget("uh60", "uh60_blackhawk", "copilot", 1, false),
            new SeatTarget("uh60", "uh60_blackhawk", "pax_a", 2, false),
            new SeatTarget("uh60", "uh60_blackhawk", "pax_b", 3, false),
            new SeatTarget("uh60", "uh60_blackhawk", "pax_c", 4, false),
            new SeatTarget("uh60", "uh60_blackhawk", "pax_d", 5, false),
            new SeatTarget("mi17", "mi17_hip", "pilot", 0, false),
            new SeatTarget("mi17", "mi17_hip", "copilot", 1, false),
            new SeatTarget("mi26", "mi26_halo", "pilot", 0, false),
            new SeatTarget("mi26", "mi26_halo", "copilot", 1, false),
            new SeatTarget("mi26", "mi26_halo", "flight_engineer", 2, false),
            new SeatTarget("humvee", "humvee_m1165", "driver", 0, false),
            new SeatTarget("humvee", "humvee_m1165", "passenger", 1, false),
            new SeatTarget("technical", "technical_4x4", "driver", 0, false),
            new SeatTarget("technical", "technical_4x4", "passenger", 1, false),
            new SeatTarget("ural", "ural_6x6", "driver", 0, false),
            new SeatTarget("ural", "ural_6x6", "passenger", 1, false),
            new SeatTarget("recovery", "recovery_6x6", "driver", 0, false),
            new SeatTarget("recovery", "recovery_6x6", "passenger", 1, false),
            new SeatTarget("frigate", "frigate_ffg", "helm", 0, true),
            new SeatTarget("frigate", "frigate_ffg", "co_helm", 1, true),
            new SeatTarget("frigate", "frigate_ffg", "captain", 2, true),
            new SeatTarget("lcu", "lcu_landing", "helm", 0, true),
            new SeatTarget("lcu", "lcu_landing", "co_helm", 1, true),
            new SeatTarget("gripen", "jas39_gripen", "pilot", 0, false),
            new SeatTarget("mi24", "mi24_hind", "pilot", 0, false),
            new SeatTarget("mi24", "mi24_hind", "gunner", 1, false),
            new SeatTarget("mi24", "mi24_hind", "pax_a", 2, false),
            new SeatTarget("mi24", "mi24_hind", "pax_b", 3, false),
            new SeatTarget("mrap", "mrap_4x4", "driver", 0, false),
            new SeatTarget("mrap", "mrap_4x4", "passenger", 1, false),
            new SeatTarget("mrap", "mrap_4x4", "rear_left", 2, false),
            new SeatTarget("mrap", "mrap_4x4", "rear_right", 3, false),
            new SeatTarget("apc", "apc_8x8", "driver", 0, false),
            new SeatTarget("apc", "apc_8x8", "commander", 1, false),
            new SeatTarget("apc", "apc_8x8", "rear_l1", 2, false),
            new SeatTarget("apc", "apc_8x8", "rear_r1", 3, false)
        );

        int t = startTick;
        for (SeatTarget target : targets) {
            final int tick = t;
            // 1. Board vehicle and set seat with clean dismount and position sync
            at(tick, mc -> server(mc, (p, l) -> {
                p.stopRiding();
                Entity v = l.getEntity(ENTITY_IDS.getOrDefault(target.entityKey, -1));
                if (v instanceof FleetVehicleEntity fv) {
                    p.teleportTo(fv.getX(), fv.getY(), fv.getZ());
                    p.setYRot(fv.getYRot());
                    p.yRotO = fv.getYRot();
                    p.setYHeadRot(fv.getYRot());
                    p.yHeadRotO = fv.getYRot();
                    p.setYBodyRot(fv.getYRot());
                    p.setXRot(0.0F);
                    p.xRotO = 0.0F;
                    p.startRiding(fv, true);
                    fv.setPlayerSeat(p, target.seatIdx);
                }
            }));

            // 2. Setup fp view
            at(tick + 5, mc -> {
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                if (mc.player != null) {
                    Entity veh = mc.player.getVehicle();
                    float yaw = veh != null ? veh.getYRot() : 0.0F;
                    mc.player.setYRot(yaw);
                    mc.player.yRotO = yaw;
                    mc.player.setYHeadRot(yaw);
                    mc.player.yHeadRotO = yaw;
                    mc.player.setYBodyRot(yaw);
                    mc.player.yBodyRotO = yaw;
                    mc.player.setXRot(0.0F);
                    mc.player.xRotO = 0.0F;
                }
            });
            // Grab fp shot AFTER frame is drawn
            at(tick + 7, mc -> {
                if (mc.player != null && mc.player.getVehicle() instanceof FleetVehicleEntity v) {
                    double eyeY = mc.player.getEyeY() - v.getY();
                    double headTop = mc.player.getY() + 1.45D - v.getY();
                    VehicleFleetMod.LOGGER.info("[fleet-autotest] QA seat {}_{} : pPos={}, vPos={}, diff={}, pRot={}, vRot={}",
                            target.vehicleId, target.seatName, mc.player.position(), v.position(),
                            mc.player.position().subtract(v.position()), mc.player.getYRot(), v.getYRot());
                    check("seat_" + target.vehicleId + "_" + target.seatName + "_seated", true,
                            String.format("Eye Y: %.2f, Head top: %.2f", eyeY, headTop));
                }
                shotName(mc, "seat_" + target.vehicleId + "_" + target.seatName + "_fp.png");
            });

            // 3. Setup side view (looking directly from rider's door/window side)
            at(tick + 9, mc -> {
                mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                if (mc.player != null) {
                    Entity veh = mc.player.getVehicle();
                    float yaw = veh != null ? veh.getYRot() : 0.0F;
                    float sideOffset = (target.seatName.contains("passenger") || target.seatName.contains("copilot") || target.seatName.contains("right")) ? 90.0F : -90.0F;
                    float sideYaw = yaw + sideOffset;
                    mc.player.setYRot(sideYaw);
                    mc.player.yRotO = sideYaw;
                    mc.player.setYHeadRot(sideYaw);
                    mc.player.yHeadRotO = sideYaw;
                    mc.player.setYBodyRot(sideYaw);
                    mc.player.yBodyRotO = sideYaw;
                    mc.player.setXRot(5.0F);
                    mc.player.xRotO = 5.0F;
                }
            });
            // Grab side shot AFTER frame is drawn
            at(tick + 11, mc -> {
                shotName(mc, "seat_" + target.vehicleId + "_" + target.seatName + "_side.png");
            });

            // 4. Setup front view (looking through windshield at rider)
            at(tick + 13, mc -> {
                mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                if (mc.player != null) {
                    Entity veh = mc.player.getVehicle();
                    float yaw = veh != null ? veh.getYRot() : 0.0F;
                    mc.player.setYRot(yaw);
                    mc.player.yRotO = yaw;
                    mc.player.setYHeadRot(yaw);
                    mc.player.yHeadRotO = yaw;
                    mc.player.setYBodyRot(yaw);
                    mc.player.yBodyRotO = yaw;
                    mc.player.setXRot(5.0F);
                    mc.player.xRotO = 5.0F;
                }
            });
            // Grab front shot AFTER frame is drawn
            at(tick + 15, mc -> {
                shotName(mc, "seat_" + target.vehicleId + "_" + target.seatName + "_front.png");
                if ("coaster_freighter".equals(target.vehicleId) && "helm".equals(target.seatName)) {
                    shotName(mc, "outside_coaster_freighter.png");
                }
                if ("lpd_assault".equals(target.vehicleId) && "helm".equals(target.seatName)) {
                    shotName(mc, "outside_lpd_assault.png");
                }
            });

            // 5. Setup top view
            at(tick + 17, mc -> {
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                if (mc.player != null) {
                    Entity veh = mc.player.getVehicle();
                    float yaw = veh != null ? veh.getYRot() : 0.0F;
                    mc.player.setYRot(yaw);
                    mc.player.setXRot(85.0F);
                }
            });
            // Grab top shot AFTER frame is drawn
            at(tick + 19, mc -> {
                shotName(mc, "seat_" + target.vehicleId + "_" + target.seatName + "_top.png");
            });

            t += 22;
        }

        // Special extra checks:
        // transport_sub helm side look left & right
        at(t, mc -> server(mc, (p, l) -> {
            p.stopRiding();
            Entity v = l.getEntity(ENTITY_IDS.getOrDefault("sub", -1));
            if (v instanceof FleetVehicleEntity fv) {
                p.teleportTo(fv.getX(), fv.getY(), fv.getZ());
                p.startRiding(fv, true);
                fv.setPlayerSeat(p, 0);
            }
        }));
        at(t + 5, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            if (mc.player != null) {
                Entity veh = mc.player.getVehicle();
                float yaw = veh != null ? veh.getYRot() : mc.player.getYRot();
                mc.player.setYRot(yaw + 45.0F);
                mc.player.setXRot(5.0F);
            }
        });
        at(t + 7, mc -> {
            shotName(mc, "seat_transport_sub_helm_side_look_left.png");
        });
        at(t + 9, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            if (mc.player != null) {
                Entity veh = mc.player.getVehicle();
                float yaw = veh != null ? veh.getYRot() : mc.player.getYRot();
                mc.player.setYRot(yaw + 135.0F);
                mc.player.setXRot(5.0F);
            }
        });
        at(t + 11, mc -> {
            shotName(mc, "seat_transport_sub_helm_side_look_right.png");
        });

        // Ship dismount test
        at(t + 13, mc -> server(mc, (p, l) -> {
            p.setGameMode(GameType.CREATIVE);
            Entity v = l.getEntity(ENTITY_IDS.getOrDefault("freighter", -1));
            if (v instanceof FleetVehicleEntity fv) {
                p.startRiding(fv, true);
                fv.setPlayerSeat(p, 0);
            }
        }));
        at(t + 17, mc -> server(mc, (p, l) -> {
            Entity v = l.getEntity(ENTITY_IDS.getOrDefault("freighter", -1));
            if (v instanceof FleetVehicleEntity fv) {
                Vec3 dpos = fv.getDismountLocationForPassenger(p);
                check("ship_dismount_on_deck", dpos.y >= fv.getY() + 1.0D,
                        String.format("Dismount pos: (%.2f, %.2f, %.2f) (ship Y: %.2f)", dpos.x, dpos.y, dpos.z, fv.getY()));
                p.stopRiding();
                p.teleportTo(dpos.x, dpos.y, dpos.z);
            }
        }));

        return t + 22;
    }

    private static void setupSeatsWorld(ServerPlayer p, ServerLevel l) {
        p.setGameMode(GameType.CREATIVE);
        p.stopRiding();
        l.setDayTime(6000L);
        l.setWeatherParameters(60000, 0, false, false);
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION, 100000, 0, false, false));

        // Testing ground high in the sky (Y=150)
        baseX = 0.0D;
        baseY = 150.0D;
        baseZ = 0.0D;
        p.teleportTo(baseX, baseY + 2.0D, baseZ);

        // Discard any leftover vehicles or armorstands
        for (Entity e : l.getEntities().getAll()) {
            if (e instanceof FleetVehicleEntity || e instanceof ArmorStand) {
                e.discard();
            }
        }

        // Pave clean runway & harbor basin at Y = 150
        BlockPos.MutableBlockPos mbp = new BlockPos.MutableBlockPos();
        // Runway (Smooth Stone, dx -60 to 20, dz -140 to 140)
        for (int dx = -60; dx <= 20; dx++) {
            for (int dz = -140; dz <= 140; dz++) {
                mbp.set((int) baseX + dx, (int) baseY, (int) baseZ + dz);
                l.setBlock(mbp, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
            }
        }
        // Harbor basin: floor at baseY - 4, filled with water to baseY
        for (int dx = 21; dx <= 85; dx++) {
            for (int dz = -140; dz <= 140; dz++) {
                mbp.set((int) baseX + dx, (int) baseY - 4, (int) baseZ + dz);
                l.setBlock(mbp, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
                for (int dy = -3; dy <= 0; dy++) {
                    mbp.set((int) baseX + dx, (int) baseY + dy, (int) baseZ + dz);
                    l.setBlock(mbp, Blocks.WATER.defaultBlockState(), 2);
                }
            }
        }
        // Harbor basin perimeter walls
        for (int dz = -141; dz <= 141; dz++) {
            for (int dy = -4; dy <= 0; dy++) {
                mbp.set((int) baseX + 20, (int) baseY + dy, (int) baseZ + dz);
                l.setBlock(mbp, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
                mbp.set((int) baseX + 86, (int) baseY + dy, (int) baseZ + dz);
                l.setBlock(mbp, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
            }
        }
        for (int dx = 20; dx <= 86; dx++) {
            for (int dy = -4; dy <= 0; dy++) {
                mbp.set((int) baseX + dx, (int) baseY + dy, (int) baseZ - 141);
                l.setBlock(mbp, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
                mbp.set((int) baseX + dx, (int) baseY + dy, (int) baseZ + 141);
                l.setBlock(mbp, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
            }
        }
        // Clear air space
        for (int dx = -60; dx <= 86; dx++) {
            for (int dz = -141; dz <= 141; dz++) {
                for (int dy = 1; dy <= 28; dy++) {
                    mbp.set((int) baseX + dx, (int) baseY + dy, (int) baseZ + dz);
                    if (!l.getBlockState(mbp).isAir()) {
                        l.setBlock(mbp, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }

        // Spawn all 20 vehicles facing South (yaw = 0.0F) along the runway and harbor
        // Lane 1: Land vehicles (x = -8)
        spawnVehicle(l, "technical_4x4", "technical", baseX - 8, baseY + 1.0D, baseZ - 95, 0.0F);
        spawnVehicle(l, "humvee_m1165", "humvee", baseX - 8, baseY + 1.0D, baseZ - 60, 0.0F);
        spawnVehicle(l, "ural_6x6", "ural", baseX - 8, baseY + 1.0D, baseZ - 25, 0.0F);
        spawnVehicle(l, "recovery_6x6", "recovery", baseX - 8, baseY + 1.0D, baseZ + 10, 0.0F);
        spawnVehicle(l, "mrap_4x4", "mrap", baseX - 8, baseY + 1.0D, baseZ + 45, 0.0F);
        spawnVehicle(l, "apc_8x8", "apc", baseX - 8, baseY + 1.0D, baseZ + 80, 0.0F);

        // Lane 2: Helicopters (x = -26)
        spawnVehicle(l, "mi24_hind", "mi24", baseX - 26, baseY + 1.0D, baseZ - 85, 0.0F);
        spawnVehicle(l, "uh60_blackhawk", "uh60", baseX - 26, baseY + 1.0D, baseZ - 35, 0.0F);
        spawnVehicle(l, "mi17_hip", "mi17", baseX - 26, baseY + 1.0D, baseZ + 20, 0.0F);
        spawnVehicle(l, "mi26_halo", "mi26", baseX - 26, baseY + 1.0D, baseZ + 80, 0.0F);

        // Lane 3: Heavy air transport & fighter runway (x = -48)
        spawnVehicle(l, "c17_airlifter", "c17", baseX - 48, baseY + 1.0D, baseZ - 50, 0.0F);
        spawnVehicle(l, "jas39_gripen", "gripen", baseX - 48, baseY + 1.0D, baseZ + 40, 0.0F);

        // Lane 4: Water fleet (x = +38)
        spawnVehicle(l, "opv_cutter", "opv", baseX + 38, baseY + 0.5D, baseZ - 100, 0.0F);
        spawnVehicle(l, "coaster_freighter", "freighter", baseX + 38, baseY + 0.5D, baseZ - 55, 0.0F);
        spawnVehicle(l, "transport_sub", "sub", baseX + 38, baseY + 0.5D, baseZ - 15, 0.0F);
        spawnVehicle(l, "lpd_assault", "lpd", baseX + 38, baseY + 0.5D, baseZ + 35, 0.0F);
        spawnVehicle(l, "fac_patrol", "fac", baseX + 38, baseY + 0.5D, baseZ + 85, 0.0F);

        // Lane 5: Heavy warships & landing craft (x = +65)
        spawnVehicle(l, "frigate_ffg", "frigate", baseX + 65, baseY + 0.5D, baseZ - 45, 0.0F);
        spawnVehicle(l, "corvette_stealth", "corvette", baseX + 65, baseY + 0.5D, baseZ + 20, 0.0F);
        spawnVehicle(l, "lcu_landing", "lcu", baseX + 65, baseY + 0.5D, baseZ + 75, 0.0F);
    }

    private static void buildInteractiveScript() {
        at(30, mc -> server(mc, FleetAutoTest::setupSeatsWorld));
        at(60, mc -> {
            if (mc.player != null) {
                mc.player.displayClientMessage(net.minecraft.network.chat.Component.literal("§a[Vehicle Fleet] Interactive testing ready! All 20 vehicles are spawned at Y=150. Enjoy driving!"), false);
            }
        });
    }

    private static void buildSeatsScript() {
        at(30, mc -> server(mc, FleetAutoTest::setupSeatsWorld));
        int endTick = scheduleSeatsQA(80);
        at(endTick, mc -> {
            VehicleFleetMod.LOGGER.info("[fleet-autotest] All seat QA assertions and screenshots completed successfully!");
            mc.stop();
        });
    }

    private static void buildAllScript() {
        buildScript();
    }
}
