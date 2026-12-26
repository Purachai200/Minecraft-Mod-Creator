package com.obsolete.event;

import com.obsolete.ObsoleteMod;
import com.obsolete.entity.ExoframeEntity;
import com.obsolete.entity.ModEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Balanced natural world spawns for NPC-piloted Exoframes:
 * - Pillager Raid / Patrol Captains (15% chance, max 1 Raider Exoframe within 96 blocks)
 * - Natural Village Iron Golems (12% chance, max 1 Defender Exoframe within 96 blocks)
 */
@Mod.EventBusSubscriber(modid = ObsoleteMod.MODID)
public final class NpcExoframeEvents {
    private static final double CAP_RADIUS = 96.0D;

    @SubscribeEvent
    public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        if (!System.getProperty("obsolete.autotest", "").isEmpty()) return;
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) return;

        MobSpawnType type = event.getSpawnType();
        if (type != MobSpawnType.EVENT && type != MobSpawnType.PATROL
                && type != MobSpawnType.NATURAL && type != MobSpawnType.STRUCTURE) {
            return;
        }

        if (event.getEntity() instanceof Pillager pillager && (pillager.isPatrolLeader() || type == MobSpawnType.EVENT)) {
            if (serverLevel.random.nextFloat() < 0.15F) {
                trySpawnNpcExoframe(serverLevel, pillager.getX(), pillager.getY(), pillager.getZ(), ExoframeEntity.NPC_PILLAGER_RAIDER);
            }
        } else if (event.getEntity() instanceof IronGolem golem && !golem.isPlayerCreated()) {
            if (serverLevel.random.nextFloat() < 0.12F) {
                trySpawnNpcExoframe(serverLevel, golem.getX(), golem.getY(), golem.getZ(), ExoframeEntity.NPC_VILLAGER_DEFENDER);
            }
        }
    }

    private static void trySpawnNpcExoframe(ServerLevel level, double x, double y, double z, byte role) {
        AABB box = new AABB(x - CAP_RADIUS, y - 32.0D, z - CAP_RADIUS, x + CAP_RADIUS, y + 32.0D, z + CAP_RADIUS);
        boolean alreadyNearby = !level.getEntitiesOfClass(ExoframeEntity.class, box, e -> e.isAlive() && e.getNpcRole() == role).isEmpty();
        if (alreadyNearby) return;

        ExoframeEntity exo = ModEntities.EXOFRAME.get().create(level);
        if (exo == null) return;

        double ox = (level.random.nextDouble() - 0.5D) * 4.0D;
        double oz = (level.random.nextDouble() - 0.5D) * 4.0D;
        exo.moveTo(x + ox, y, z + oz, level.random.nextFloat() * 360.0F, 0.0F);
        level.addFreshEntity(exo);
        ExoframeEntity.configureAsNpc(exo, level, role);
    }
}
