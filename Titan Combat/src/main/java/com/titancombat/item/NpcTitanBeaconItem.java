package com.titancombat.item;

import com.titancombat.entity.BaseTitanEntity;
import com.titancombat.entity.ModEntities;
import com.titancombat.entity.TitanClass;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Deployment beacon for autonomous faction NPC Titans:
 *  - Pillager Raider Beacon: deploys hostile Illager-faction Titan Raiders
 *  - Villager Defender Beacon: deploys allied Village Guard Defender Titans
 * Shift + Right-Click in air cycles the chassis class; Right-Click on ground deploys the unit.
 */
public class NpcTitanBeaconItem extends Item {
    private static final TitanClass[] RAIDER_ROSTER = {
            TitanClass.TROOPER, TitanClass.BULWARK, TitanClass.SCORCH, TitanClass.RONIN, TitanClass.LEGION
    };
    private static final TitanClass[] DEFENDER_ROSTER = {
            TitanClass.TROOPER, TitanClass.BULWARK, TitanClass.ION, TitanClass.MONARCH, TitanClass.TONE
    };

    private final byte npcRole;

    public NpcTitanBeaconItem(byte npcRole, Properties properties) {
        super(properties);
        this.npcRole = npcRole;
    }

    private TitanClass[] roster() {
        return this.npcRole == BaseTitanEntity.NPC_PILLAGER_RAIDER ? RAIDER_ROSTER : DEFENDER_ROSTER;
    }

    public TitanClass getSelectedClass(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        TitanClass[] pool = roster();
        if (tag != null && tag.contains("SelectedClass")) {
            TitanClass c = TitanClass.byId(tag.getString("SelectedClass"));
            for (TitanClass allowed : pool) {
                if (allowed == c) return c;
            }
        }
        return pool[0];
    }

    public void setSelectedClass(ItemStack stack, TitanClass c) {
        stack.getOrCreateTag().putString("SelectedClass", c.getId());
    }

    public static EntityType<? extends BaseTitanEntity> entityTypeFor(TitanClass c) {
        return switch (c) {
            case SCORCH -> ModEntities.SCORCH_TITAN.get();
            case RONIN -> ModEntities.RONIN_TITAN.get();
            case TONE -> ModEntities.TONE_TITAN.get();
            case LEGION -> ModEntities.LEGION_TITAN.get();
            case MONARCH -> ModEntities.MONARCH_TITAN.get();
            case NORTHSTAR -> ModEntities.NORTHSTAR_TITAN.get();
            case BULWARK -> ModEntities.BULWARK_TITAN.get();
            case TROOPER -> ModEntities.TROOPER_TITAN.get();
            default -> ModEntities.ION_TITAN.get();
        };
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                TitanClass[] pool = roster();
                TitanClass cur = getSelectedClass(stack);
                int idx = 0;
                for (int i = 0; i < pool.length; i++) {
                    if (pool[i] == cur) {
                        idx = (i + 1) % pool.length;
                        break;
                    }
                }
                TitanClass next = pool[idx];
                setSelectedClass(stack, next);
                player.displayClientMessage(Component.translatable("message.titancombat.beacon_switched",
                        next.getDisplayName(), next.getRole()), true);
                level.playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.get(), SoundSource.PLAYERS, 0.8F, 1.3F);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return super.use(level, player, hand);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide) return InteractionResult.SUCCESS;

        BlockPos pos = context.getClickedPos().above();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        TitanClass selected = getSelectedClass(stack);

        BaseTitanEntity titan = entityTypeFor(selected).create(level);
        if (titan == null) return InteractionResult.FAIL;

        float yaw = player != null ? player.getYRot() + 180.0F : 0.0F;
        titan.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, yaw, 0.0F);
        titan.yBodyRot = yaw;
        titan.yHeadRot = yaw;
        BaseTitanEntity.configureAsNpc(titan, this.npcRole, null);
        level.addFreshEntity(titan);

        level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.NEUTRAL, 2.0F,
                this.npcRole == BaseTitanEntity.NPC_PILLAGER_RAIDER ? 0.65F : 1.25F);
        if (player != null) {
            player.displayClientMessage(Component.translatable(
                    this.npcRole == BaseTitanEntity.NPC_PILLAGER_RAIDER
                            ? "message.titancombat.npc_raider_deployed"
                            : "message.titancombat.npc_defender_deployed",
                    selected.getDisplayName()), true);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        boolean raider = this.npcRole == BaseTitanEntity.NPC_PILLAGER_RAIDER;
        tooltip.add(Component.literal(raider ? "Faction: Pillager Raiders (Hostile)" : "Faction: Village Defense Force (Allied)")
                .withStyle(raider ? ChatFormatting.RED : ChatFormatting.AQUA));
        tooltip.add(Component.literal("Selected Chassis: ").withStyle(ChatFormatting.GRAY)
                .append(Component.literal(getSelectedClass(stack).getDisplayName()).withStyle(ChatFormatting.YELLOW)));
        tooltip.add(Component.literal("Shift + Right-Click Air: Cycle Titan Class").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Right-Click Ground: Deploy Armed NPC Titan").withStyle(ChatFormatting.DARK_GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
