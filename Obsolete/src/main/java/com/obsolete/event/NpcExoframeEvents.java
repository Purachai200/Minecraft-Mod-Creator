package com.obsolete.event;

import com.obsolete.ObsoleteMod;
import com.obsolete.entity.ExoframeEntity;
import com.obsolete.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Reliable natural world spawns for NPC-piloted Exoframes (uses EntityJoinLevelEvent on ServerLevel
 * so village worldgen, villager-summoned Iron Golems, Raid waves, and Patrols all work reliably):
 * - Raid waves & Patrol Captains: 22% chance to deploy a Pillager Raider Exoframe (max 1 per 96 blocks)
 * - Natural Village Iron Golems: 35% chance to deploy a Village Defender Exoframe (max 1 per 96 blocks)
 */
@Mod.EventBusSubscriber(modid = ObsoleteMod.MODID)
public final class NpcExoframeEvents {
    private static final double CAP_RADIUS = 96.0D;

    private NpcExoframeEvents() {}

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getLevel() instanceof ServerLevel level)) return;
        if (!System.getProperty("obsolete.autotest", "").isEmpty()) return;

        var entity = event.getEntity();
        if (entity instanceof Raider raider && !event.loadedFromDisk()
                && (raider.isPatrolLeader() || raider.hasActiveRaid())) {
            if (level.random.nextFloat() < 0.22F) {
                trySpawnNpcExoframe(level, raider.blockPosition(), ExoframeEntity.NPC_PILLAGER_RAIDER);
            }
        } else if (entity instanceof IronGolem golem && !golem.isPlayerCreated()) {
            if (level.random.nextFloat() < 0.35F) {
                trySpawnNpcExoframe(level, golem.blockPosition(), ExoframeEntity.NPC_VILLAGER_DEFENDER);
            }
        }
    }

    public static boolean trySpawnNpcExoframe(ServerLevel level, BlockPos origin, byte role) {
        AABB box = new AABB(origin).inflate(CAP_RADIUS);
        boolean alreadyNearby = !level.getEntitiesOfClass(ExoframeEntity.class, box,
                e -> e.isAlive() && e.getNpcRole() == role).isEmpty();
        if (alreadyNearby) return false;

        int ox = origin.getX() + level.random.nextInt(9) - 4;
        int oz = origin.getZ() + level.random.nextInt(9) - 4;
        BlockPos surface = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(ox, origin.getY(), oz));
        if (Math.abs(surface.getY() - origin.getY()) > 12) return false;

        ExoframeEntity exo = ModEntities.EXOFRAME.get().create(level);
        if (exo == null) return false;

        exo.moveTo(surface.getX() + 0.5D, surface.getY(), surface.getZ() + 0.5D, level.random.nextFloat() * 360.0F, 0.0F);
        level.addFreshEntity(exo);
        ExoframeEntity.configureAsNpc(exo, level, role);
        return true;
    }
}
