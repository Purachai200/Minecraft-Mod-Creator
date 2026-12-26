package com.titancombat.entity;

import com.titancombat.TitanCombatMod;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, TitanCombatMod.MODID);

    public static final RegistryObject<EntityType<AegisStrikerEntity>> AEGIS_STRIKER =
            ENTITY_TYPES.register("aegis_striker", () -> EntityType.Builder.of(AegisStrikerEntity::new, MobCategory.MISC)
                    .sized(2.4F, 4.2F).clientTrackingRange(12).updateInterval(2).build("aegis_striker"));

    public static final RegistryObject<EntityType<IonTitanEntity>> ION_TITAN =
            ENTITY_TYPES.register("ion_titan", () -> EntityType.Builder.of(IonTitanEntity::new, MobCategory.MISC)
                    .sized(TitanClass.ION.getWidth(), TitanClass.ION.getHeight()).clientTrackingRange(16).updateInterval(2).build("ion_titan"));

    public static final RegistryObject<EntityType<ScorchTitanEntity>> SCORCH_TITAN =
            ENTITY_TYPES.register("scorch_titan", () -> EntityType.Builder.of(ScorchTitanEntity::new, MobCategory.MISC)
                    .sized(TitanClass.SCORCH.getWidth(), TitanClass.SCORCH.getHeight()).clientTrackingRange(16).updateInterval(2).build("scorch_titan"));

    public static final RegistryObject<EntityType<RoninTitanEntity>> RONIN_TITAN =
            ENTITY_TYPES.register("ronin_titan", () -> EntityType.Builder.of(RoninTitanEntity::new, MobCategory.MISC)
                    .sized(TitanClass.RONIN.getWidth(), TitanClass.RONIN.getHeight()).clientTrackingRange(16).updateInterval(2).build("ronin_titan"));

    public static final RegistryObject<EntityType<ToneTitanEntity>> TONE_TITAN =
            ENTITY_TYPES.register("tone_titan", () -> EntityType.Builder.of(ToneTitanEntity::new, MobCategory.MISC)
                    .sized(TitanClass.TONE.getWidth(), TitanClass.TONE.getHeight()).clientTrackingRange(16).updateInterval(2).build("tone_titan"));

    public static final RegistryObject<EntityType<LegionTitanEntity>> LEGION_TITAN =
            ENTITY_TYPES.register("legion_titan", () -> EntityType.Builder.of(LegionTitanEntity::new, MobCategory.MISC)
                    .sized(TitanClass.LEGION.getWidth(), TitanClass.LEGION.getHeight()).clientTrackingRange(16).updateInterval(2).build("legion_titan"));

    public static final RegistryObject<EntityType<MonarchTitanEntity>> MONARCH_TITAN =
            ENTITY_TYPES.register("monarch_titan", () -> EntityType.Builder.of(MonarchTitanEntity::new, MobCategory.MISC)
                    .sized(TitanClass.MONARCH.getWidth(), TitanClass.MONARCH.getHeight()).clientTrackingRange(16).updateInterval(2).build("monarch_titan"));

    public static final RegistryObject<EntityType<NorthstarTitanEntity>> NORTHSTAR_TITAN =
            ENTITY_TYPES.register("northstar_titan", () -> EntityType.Builder.of(NorthstarTitanEntity::new, MobCategory.MISC)
                    .sized(TitanClass.NORTHSTAR.getWidth(), TitanClass.NORTHSTAR.getHeight()).clientTrackingRange(16).updateInterval(2).build("northstar_titan"));

    public static final RegistryObject<EntityType<TrooperTitanEntity>> TROOPER_TITAN =
            ENTITY_TYPES.register("trooper_titan", () -> EntityType.Builder.of(TrooperTitanEntity::new, MobCategory.MISC)
                    .sized(TitanClass.TROOPER.getWidth(), TitanClass.TROOPER.getHeight()).clientTrackingRange(16).updateInterval(2).build("trooper_titan"));
    public static final RegistryObject<EntityType<ScoutTitanEntity>> SCOUT_TITAN =
            ENTITY_TYPES.register("scout_titan", () -> EntityType.Builder.of(ScoutTitanEntity::new, MobCategory.MISC)
                    .sized(TitanClass.SCOUT.getWidth(), TitanClass.SCOUT.getHeight()).clientTrackingRange(16).updateInterval(2).build("scout_titan"));
    public static final RegistryObject<EntityType<BulwarkTitanEntity>> BULWARK_TITAN =
            ENTITY_TYPES.register("bulwark_titan", () -> EntityType.Builder.of(BulwarkTitanEntity::new, MobCategory.MISC)
                    .sized(TitanClass.BULWARK.getWidth(), TitanClass.BULWARK.getHeight()).clientTrackingRange(16).updateInterval(2).build("bulwark_titan"));
    public static final RegistryObject<EntityType<ShadeTitanEntity>> SHADE_TITAN =
            ENTITY_TYPES.register("shade_titan", () -> EntityType.Builder.of(ShadeTitanEntity::new, MobCategory.MISC)
                    .sized(TitanClass.SHADE.getWidth(), TitanClass.SHADE.getHeight()).clientTrackingRange(16).updateInterval(2).build("shade_titan"));

    public static final RegistryObject<EntityType<ExoTitanFrameEntity>> EXO_FRAME_TITAN =
            ENTITY_TYPES.register("exo_frame_titan", () -> EntityType.Builder.of(ExoTitanFrameEntity::new, MobCategory.MISC)
                    .sized(TitanClass.EXO_FRAME.getWidth(), TitanClass.EXO_FRAME.getHeight()).clientTrackingRange(16).updateInterval(2).build("exo_frame_titan"));
    public static final RegistryObject<EntityType<TitanExoFrameEntity>> TITAN_EXO_TITAN =
            ENTITY_TYPES.register("titan_exo_titan", () -> EntityType.Builder.of(TitanExoFrameEntity::new, MobCategory.MISC)
                    .sized(TitanClass.TITAN_EXO.getWidth(), TitanClass.TITAN_EXO.getHeight()).clientTrackingRange(16).updateInterval(2).build("titan_exo_titan"));
    public static final RegistryObject<EntityType<StrikerTitanFrameEntity>> STRIKER_FRAME_TITAN =
            ENTITY_TYPES.register("striker_frame_titan", () -> EntityType.Builder.of(StrikerTitanFrameEntity::new, MobCategory.MISC)
                    .sized(TitanClass.STRIKER_FRAME.getWidth(), TitanClass.STRIKER_FRAME.getHeight()).clientTrackingRange(16).updateInterval(2).build("striker_frame_titan"));

    public static final RegistryObject<EntityType<VanguardTitanFrameEntity>> VANGUARD_FRAME_TITAN =
            ENTITY_TYPES.register("vanguard_frame_titan", () -> EntityType.Builder.of(VanguardTitanFrameEntity::new, MobCategory.MISC)
                    .sized(TitanClass.VANGUARD_FRAME.getWidth(), TitanClass.VANGUARD_FRAME.getHeight()).clientTrackingRange(16).updateInterval(2).build("vanguard_frame_titan"));

    public static final RegistryObject<EntityType<ColossusTitanFrameEntity>> COLOSSUS_FRAME_TITAN =
            ENTITY_TYPES.register("colossus_frame_titan", () -> EntityType.Builder.of(ColossusTitanFrameEntity::new, MobCategory.MISC)
                    .sized(TitanClass.COLOSSUS_FRAME.getWidth(), TitanClass.COLOSSUS_FRAME.getHeight()).clientTrackingRange(16).updateInterval(2).build("colossus_frame_titan"));

    public static final RegistryObject<EntityType<TerrainTitanFrameEntity>> TERRAIN_FRAME_TITAN =
            ENTITY_TYPES.register("terrain_frame_titan", () -> EntityType.Builder.of(TerrainTitanFrameEntity::new, MobCategory.MISC)
                    .sized(TitanClass.TERRAIN_FRAME.getWidth(), TitanClass.TERRAIN_FRAME.getHeight()).clientTrackingRange(16).updateInterval(2).build("terrain_frame_titan"));

    public static final RegistryObject<EntityType<CyclopsTitanFrameEntity>> CYCLOPS_FRAME_TITAN =
            ENTITY_TYPES.register("cyclops_frame_titan", () -> EntityType.Builder.of(CyclopsTitanFrameEntity::new, MobCategory.MISC)
                    .sized(TitanClass.CYCLOPS_FRAME.getWidth(), TitanClass.CYCLOPS_FRAME.getHeight()).clientTrackingRange(16).updateInterval(2).build("cyclops_frame_titan"));

    public static final RegistryObject<EntityType<SpiderTitanFrameEntity>> SPIDER_FRAME_TITAN =
            ENTITY_TYPES.register("spider_frame_titan", () -> EntityType.Builder.of(SpiderTitanFrameEntity::new, MobCategory.MISC)
                    .sized(TitanClass.SPIDER_FRAME.getWidth(), TitanClass.SPIDER_FRAME.getHeight()).clientTrackingRange(16).updateInterval(2).build("spider_frame_titan"));

    public static final RegistryObject<EntityType<TitanEnergyBlastEntity>> ENERGY_BLAST =
            ENTITY_TYPES.register("energy_blast", () -> EntityType.Builder.<TitanEnergyBlastEntity>of(TitanEnergyBlastEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(1).build("energy_blast"));

    public static final RegistryObject<EntityType<TitanBulletEntity>> TITAN_BULLET =
            ENTITY_TYPES.register("titan_bullet", () -> EntityType.Builder.<TitanBulletEntity>of(TitanBulletEntity::new, MobCategory.MISC)
                    .sized(0.6F, 0.6F).clientTrackingRange(16).updateInterval(1).build("titan_bullet"));

    public static final RegistryObject<EntityType<TitanCasingEntity>> TITAN_CASING =
            ENTITY_TYPES.register("titan_casing", () -> EntityType.Builder.<TitanCasingEntity>of(TitanCasingEntity::new, MobCategory.MISC)
                    .sized(0.35F, 0.35F).clientTrackingRange(8).updateInterval(1).build("titan_casing"));

    public static final RegistryObject<EntityType<TitanSmokeShellEntity>> TITAN_SMOKE_SHELL =
            ENTITY_TYPES.register("titan_smoke_shell", () -> EntityType.Builder.<TitanSmokeShellEntity>of(TitanSmokeShellEntity::new, MobCategory.MISC)
                    .sized(0.8F, 0.8F).clientTrackingRange(16).updateInterval(1).build("titan_smoke_shell"));

    public static final RegistryObject<EntityType<com.titancombat.entity.transport.TitanHaulerTruckEntity>> HAULER_TRUCK =
            ENTITY_TYPES.register("hauler_truck", () -> EntityType.Builder.of(com.titancombat.entity.transport.TitanHaulerTruckEntity::new, MobCategory.MISC)
                    .sized(3.8F, 3.2F).clientTrackingRange(16).updateInterval(2).build("hauler_truck"));

    public static final RegistryObject<EntityType<com.titancombat.entity.transport.TitanCargoBargeEntity>> CARGO_BARGE =
            ENTITY_TYPES.register("cargo_barge", () -> EntityType.Builder.of(com.titancombat.entity.transport.TitanCargoBargeEntity::new, MobCategory.MISC)
                    .sized(5.2F, 2.8F).clientTrackingRange(16).updateInterval(2).build("cargo_barge"));

    public static final RegistryObject<EntityType<com.titancombat.entity.transport.TitanSkyCraneDroneEntity>> SKYCRANE_DRONE =
            ENTITY_TYPES.register("skycrane_drone", () -> EntityType.Builder.of(com.titancombat.entity.transport.TitanSkyCraneDroneEntity::new, MobCategory.MISC)
                    .sized(5.0F, 3.5F).clientTrackingRange(16).updateInterval(2).build("skycrane_drone"));

    public static final RegistryObject<EntityType<com.titancombat.entity.transport.TitanOceanCarrierEntity>> OCEAN_CARRIER =
            ENTITY_TYPES.register("ocean_carrier", () -> EntityType.Builder.of(com.titancombat.entity.transport.TitanOceanCarrierEntity::new, MobCategory.MISC)
                    .sized(8.0F, 4.0F).clientTrackingRange(16).updateInterval(2).build("ocean_carrier"));

    public static final RegistryObject<EntityType<com.titancombat.entity.transport.TitanTacticalTruckEntity>> TACTICAL_TRUCK =
            ENTITY_TYPES.register("tactical_truck", () -> EntityType.Builder.of(com.titancombat.entity.transport.TitanTacticalTruckEntity::new, MobCategory.MISC)
                    .sized(3.2F, 2.6F).clientTrackingRange(16).updateInterval(2).build("tactical_truck"));

    public static final RegistryObject<EntityType<com.titancombat.entity.transport.TitanChinookTransporterEntity>> CHINOOK_TRANSPORTER =
            ENTITY_TYPES.register("chinook_transporter", () -> EntityType.Builder.of(com.titancombat.entity.transport.TitanChinookTransporterEntity::new, MobCategory.MISC)
                    .sized(7.5F, 4.2F).clientTrackingRange(16).updateInterval(2).build("chinook_transporter"));

    public static final RegistryObject<EntityType<com.titancombat.entity.transport.TitanV22OspreyEntity>> V22_OSPREY =
            ENTITY_TYPES.register("v22_osprey", () -> EntityType.Builder.of(com.titancombat.entity.transport.TitanV22OspreyEntity::new, MobCategory.MISC)
                    .sized(6.5F, 3.8F).clientTrackingRange(16).updateInterval(2).build("v22_osprey"));

    public static final RegistryObject<EntityType<com.titancombat.entity.transport.TitanArmoredApcEntity>> ARMORED_APC =
            ENTITY_TYPES.register("armored_apc", () -> EntityType.Builder.of(com.titancombat.entity.transport.TitanArmoredApcEntity::new, MobCategory.MISC)
                    .sized(3.8F, 2.8F).clientTrackingRange(16).updateInterval(2).build("armored_apc"));

    public static final RegistryObject<EntityType<com.titancombat.entity.transport.TitanMobileSuitTrailerEntity>> MOBILE_SUIT_TRAILER =
            ENTITY_TYPES.register("mobile_suit_trailer", () -> EntityType.Builder.of(com.titancombat.entity.transport.TitanMobileSuitTrailerEntity::new, MobCategory.MISC)
                    .sized(6.8F, 3.4F).clientTrackingRange(16).updateInterval(2).build("mobile_suit_trailer"));

    public static final RegistryObject<EntityType<com.titancombat.entity.transport.TitanLcacHovercraftEntity>> LCAC_HOVERCRAFT =
            ENTITY_TYPES.register("lcac_hovercraft", () -> EntityType.Builder.of(com.titancombat.entity.transport.TitanLcacHovercraftEntity::new, MobCategory.MISC)
                    .sized(7.25F, 3.0F).clientTrackingRange(16).updateInterval(2).build("lcac_hovercraft"));

    public static final RegistryObject<EntityType<com.titancombat.entity.transport.TitanPatrolBoatEntity>> PATROL_BOAT =
            ENTITY_TYPES.register("patrol_boat", () -> EntityType.Builder.of(com.titancombat.entity.transport.TitanPatrolBoatEntity::new, MobCategory.MISC)
                    .sized(3.0F, 2.2F).clientTrackingRange(16).updateInterval(2).build("patrol_boat"));

    public static final RegistryObject<EntityType<com.titancombat.entity.transport.TitanPatrolFrigateEntity>> PATROL_FRIGATE =
            ENTITY_TYPES.register("patrol_frigate", () -> EntityType.Builder.of(com.titancombat.entity.transport.TitanPatrolFrigateEntity::new, MobCategory.MISC)
                    .sized(6.0F, 3.0F).clientTrackingRange(16).updateInterval(2).build("patrol_frigate"));

    public static final RegistryObject<EntityType<com.titancombat.entity.transport.TitanSkyCarrierEntity>> SKY_CARRIER =
            ENTITY_TYPES.register("sky_carrier", () -> EntityType.Builder.of(com.titancombat.entity.transport.TitanSkyCarrierEntity::new, MobCategory.MISC)
                    .sized(10.0F, 4.0F).clientTrackingRange(16).updateInterval(2).build("sky_carrier"));

    public static final RegistryObject<EntityType<com.titancombat.entity.transport.TitanC130HerculesEntity>> C130_HERCULES =
            ENTITY_TYPES.register("c130_hercules", () -> EntityType.Builder.of(com.titancombat.entity.transport.TitanC130HerculesEntity::new, MobCategory.MISC)
                    .sized(6.0F, 6.0F).clientTrackingRange(16).updateInterval(2).build("c130_hercules"));

    public static final RegistryObject<EntityType<com.titancombat.entity.transport.TitanRepairTruckEntity>> REPAIR_TRUCK =
            ENTITY_TYPES.register("repair_truck", () -> EntityType.Builder.of(com.titancombat.entity.transport.TitanRepairTruckEntity::new, MobCategory.MISC)
                    .sized(3.0F, 3.1F).clientTrackingRange(16).updateInterval(2).build("repair_truck"));

    // --- Eastern Transport Fleet Package ---
    public static final RegistryObject<EntityType<com.titancombat.entity.transport.TitanMi26HaloEntity>> MI26_HALO =
            ENTITY_TYPES.register("mi26_halo", () -> EntityType.Builder.of(com.titancombat.entity.transport.TitanMi26HaloEntity::new, MobCategory.MISC)
                    .sized(9.5F, 5.0F).clientTrackingRange(16).updateInterval(2).build("mi26_halo"));

    public static final RegistryObject<EntityType<com.titancombat.entity.transport.TitanMi17HipEntity>> MI17_HIP =
            ENTITY_TYPES.register("mi17_hip", () -> EntityType.Builder.of(com.titancombat.entity.transport.TitanMi17HipEntity::new, MobCategory.MISC)
                    .sized(6.5F, 3.8F).clientTrackingRange(16).updateInterval(2).build("mi17_hip"));

    public static final RegistryObject<EntityType<com.titancombat.entity.transport.TitanMi24HindEntity>> MI24_HIND =
            ENTITY_TYPES.register("mi24_hind", () -> EntityType.Builder.of(com.titancombat.entity.transport.TitanMi24HindEntity::new, MobCategory.MISC)
                    .sized(6.8F, 3.6F).clientTrackingRange(16).updateInterval(2).build("mi24_hind"));

    public static final RegistryObject<EntityType<com.titancombat.entity.transport.TitanZ20EagleEntity>> Z20_EAGLE =
            ENTITY_TYPES.register("z20_eagle", () -> EntityType.Builder.of(com.titancombat.entity.transport.TitanZ20EagleEntity::new, MobCategory.MISC)
                    .sized(6.2F, 3.6F).clientTrackingRange(16).updateInterval(2).build("z20_eagle"));

    public static final RegistryObject<EntityType<com.titancombat.entity.transport.DeckColliderEntity>> DECK_COLLIDER =
            ENTITY_TYPES.register("deck_collider", () -> EntityType.Builder.<com.titancombat.entity.transport.DeckColliderEntity>of(com.titancombat.entity.transport.DeckColliderEntity::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F).noSave().noSummon().clientTrackingRange(16).updateInterval(1).build("deck_collider"));

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
