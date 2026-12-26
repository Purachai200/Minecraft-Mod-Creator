package com.obsolete.item;

import com.obsolete.entity.ExoframeEntity;
import com.obsolete.entity.ModEntities;
import com.obsolete.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Deployment kit that spawns an armored Exoframe physically piloted by a Pillager Raider
 * or Village Defender seated in the open cockpit.
 */
public class NpcExoframeKitItem extends Item {
    private final byte npcRole;

    public NpcExoframeKitItem(Properties properties, byte npcRole) {
        super(properties.stacksTo(1));
        this.npcRole = npcRole;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.FAIL;
        }

        BlockPos spawnPos = context.getClickedPos().relative(context.getClickedFace());
        ExoframeEntity exo = ModEntities.EXOFRAME.get().create(serverLevel);
        if (exo == null) {
            return InteractionResult.FAIL;
        }

        Player player = context.getPlayer();
        float yaw = player != null ? player.getYRot() : 0.0F;
        exo.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D, yaw, 0.0F);
        exo.yHeadRot = yaw;
        exo.yBodyRot = yaw;
        serverLevel.addFreshEntity(exo);
        ExoframeEntity.configureAsNpc(exo, serverLevel, this.npcRole);

        serverLevel.playSound(null, spawnPos, ModSounds.EXOFRAME_SERVO.get(), SoundSource.PLAYERS, 1.8F, 1.0F);

        if (player != null) {
            String msgKey = this.npcRole == ExoframeEntity.NPC_PILLAGER_RAIDER
                    ? "message.obsolete.npc_raider_deployed"
                    : "message.obsolete.npc_defender_deployed";
            player.displayClientMessage(Component.translatable(msgKey), true);
            if (!player.getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        boolean raider = this.npcRole == ExoframeEntity.NPC_PILLAGER_RAIDER;
        tooltip.add(Component.translatable(raider
                        ? "tooltip.obsolete.pillager_exoframe_kit_desc"
                        : "tooltip.obsolete.villager_exoframe_kit_desc")
                .withStyle(raider ? ChatFormatting.RED : ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.obsolete.npc_exoframe_kit_deploy")
                .withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
