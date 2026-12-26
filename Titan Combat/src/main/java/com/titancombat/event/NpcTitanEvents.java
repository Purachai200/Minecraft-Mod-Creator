package com.titancombat.event;

import com.titancombat.TitanCombatMod;
import com.titancombat.entity.BaseTitanEntity;
import com.titancombat.entity.TitanClass;
import com.titancombat.item.NpcTitanBeaconItem;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/**
 * Natural world integration for NPC faction Titans:
 *  - Raid Captains / active Raid waves have a chance to deploy a Pillager Raider Titan (max 1 per 96m).
 *  - Natural Village Iron Golems have a chance to deploy a Village Defender Titan (max 1 per 96m).
 */
@Mod.EventBusSubscriber(modid = TitanCombatMod.MODID)
public final class NpcTitanEvents {
    private static final TitanClass[] NATURAL_RAIDERS = {TitanClass.TROOPER, TitanClass.BULWARK, TitanClass.SCORCH, TitanClass.RONIN};
    private static final TitanClass[] NATURAL_DEFENDERS = {TitanClass.TROOPER, TitanClass.BULWARK, TitanClass.ION};

    private NpcTitanEvents() {}

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getLevel() instanceof ServerLevel level)) return;
        // Never interfere with scripted QA autotests
        if (!System.getProperty("titancombat.autotest", "").isEmpty()) return;

        var entity = event.getEntity();
        if (entity instanceof Raider raider && (raider.isPatrolLeader() || raider.hasActiveRaid())) {
            if (level.random.nextFloat() < 0.18F && !hasNearbyNpcTitan(level, raider.blockPosition(), BaseTitanEntity.NPC_PILLAGER_RAIDER)) {
                spawnNpcTitanNear(level, raider.blockPosition(), BaseTitanEntity.NPC_PILLAGER_RAIDER,
                        NATURAL_RAIDERS[level.random.nextInt(NATURAL_RAIDERS.length)]);
            }
        } else if (entity instanceof IronGolem golem && !golem.isPlayerCreated()) {
            if (level.random.nextFloat() < 0.15F && !hasNearbyNpcTitan(level, golem.blockPosition(), BaseTitanEntity.NPC_VILLAGER_DEFENDER)) {
                spawnNpcTitanNear(level, golem.blockPosition(), BaseTitanEntity.NPC_VILLAGER_DEFENDER,
                        NATURAL_DEFENDERS[level.random.nextInt(NATURAL_DEFENDERS.length)]);
            }
        }
    }

    private static boolean hasNearbyNpcTitan(ServerLevel level, BlockPos center, byte role) {
        AABB box = new AABB(center).inflate(96.0D);
        List<BaseTitanEntity> existing = level.getEntitiesOfClass(BaseTitanEntity.class, box,
                t -> t.isAlive() && t.getNpcRole() == role);
        return !existing.isEmpty();
    }

    private static void spawnNpcTitanNear(ServerLevel level, BlockPos origin, byte role, TitanClass clazz) {
        int ox = origin.getX() + level.random.nextInt(9) - 4;
        int oz = origin.getZ() + level.random.nextInt(9) - 4;
        BlockPos surface = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(ox, origin.getY(), oz));
        if (Math.abs(surface.getY() - origin.getY()) > 12) return;

        BaseTitanEntity titan = NpcTitanBeaconItem.entityTypeFor(clazz).create(level);
        if (titan == null) return;
        titan.moveTo(surface.getX() + 0.5D, surface.getY(), surface.getZ() + 0.5D, level.random.nextFloat() * 360.0F, 0.0F);
        BaseTitanEntity.configureAsNpc(titan, role, null);
        level.addFreshEntity(titan);
    }
}
