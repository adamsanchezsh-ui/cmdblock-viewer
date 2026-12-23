package dev.cmdviewer;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.entity.CommandBlockEntity;

public class CmdBlockViewer implements ModInitializer {
    @Override
    public void onInitialize() {
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (!(player instanceof ServerPlayer serverPlayer) || hand != InteractionHand.MAIN_HAND) {
                return InteractionResult.PASS;
            }
            // Operators in creative keep the normal editor. Sneaking keeps normal block placement.
            if (player.canUseGameMasterBlocks() || player.isSecondaryUseActive()) {
                return InteractionResult.PASS;
            }
            if (!(level.getBlockEntity(hit.getBlockPos()) instanceof CommandBlockEntity commandBlock)) {
                return InteractionResult.PASS;
            }

            String command = commandBlock.getCommandBlock().getCommand();
            serverPlayer.sendSystemMessage(Component.literal("[Command Block] ")
                    .withStyle(ChatFormatting.GOLD)
                    .append(Component.literal(command.isEmpty() ? "(empty)" : command)
                            .withStyle(ChatFormatting.WHITE)));
            return InteractionResult.SUCCESS_SERVER;
        });
    }
}
