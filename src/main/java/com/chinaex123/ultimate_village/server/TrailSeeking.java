package com.chinaex123.ultimate_village.server;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class TrailSeeking extends Item {

    private static final int COOLDOWN_TICKS = 200;

    public TrailSeeking(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(Level level, Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }

        ServerLevel serverLevel = (ServerLevel) level;

        // 检查冷却
        if (player.getCooldowns().isOnCooldown(this)) {
            sendLocalizedActionBar(player, "trail_seeking.message.cooldown");
            return InteractionResultHolder.fail(stack);
        }

        BlockPos playerPos = player.blockPosition();

        // Shift + 右键：清除坐标
        if (player.isShiftKeyDown()) {
            clearCoordinates(stack);
            sendLocalizedActionBar(player, "trail_seeking.message.cleared");
            level.playSound(null, player.blockPosition(),
                    SoundEvents.ENDER_EYE_DEATH, SoundSource.PLAYERS, 1.0F, 1.0F);
            return InteractionResultHolder.success(stack);
        }

        // 显示搜索中
        sendLocalizedActionBar(player, "trail_seeking.message.searching");

        // 调用 LocatorServer 的方法来寻找村庄
        BlockPos villagePos = LocatorServer.findNearestVillage(serverLevel, playerPos);

        if (villagePos == null) {
            sendLocalizedActionBar(player, "trail_seeking.message.not_found");
            level.playSound(null, player.blockPosition(),
                    SoundEvents.ENDER_EYE_DEATH, SoundSource.PLAYERS, 0.5F, 0.5F);
            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
            return InteractionResultHolder.fail(stack);
        }

        // 保存坐标到物品
        saveCoordinates(stack, villagePos);

        // 显示结果
        double distance = LocatorServer.calculateDistance(playerPos, villagePos);
        String distanceStr = String.format("%.1f", distance);

        Component message = Component.translatable(
                "trail_seeking.message.found",
                villagePos.getX(),
                villagePos.getZ(),
                Component.translatable("trail_seeking.message.found.distance", distanceStr)
        );

        // 发送动作栏数据包
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.send(new ClientboundSetActionBarTextPacket(message));
        }

        level.playSound(null, player.blockPosition(),
                SoundEvents.ENDER_EYE_LAUNCH, SoundSource.PLAYERS, 1.0F, 1.0F);

        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context,
                                List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);

        // 添加工具提示
        tooltip.add(Component.translatable("trail_seeking.tooltip.use"));
        tooltip.add(Component.translatable("trail_seeking.tooltip.shift_use"));

        // 检查是否有保存的坐标
        CompoundTag tag = getCoordinatesTag(stack);

        if (Screen.hasShiftDown()) {
            // 按住Shift时：如果有坐标就显示坐标
            if (tag != null && tag.contains("x")) {
                tooltip.add(Component.translatable("trail_seeking.tooltip.recorded_coordinates"));
                tooltip.add(Component.literal(String.format("§e[%d, ~, %d]",
                        tag.getInt("x"), tag.getInt("z"))));
                tooltip.add(Component.literal(""));
            }
        } else {
            // 没有按住Shift时：如果有坐标就提示按Shift查看，没有坐标就不显示任何提示
            if (tag != null && tag.contains("x")) {
                tooltip.add(Component.translatable("trail_seeking.tooltip.has_coordinates"));
            }
        }
    }

    // 发送动作栏消息
    private void sendLocalizedActionBar(Player player, String translationKey) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.send(
                    new ClientboundSetActionBarTextPacket(Component.translatable(translationKey))
            );
        }
    }

    // 组件操作方法
    private CompoundTag getCoordinatesTag(ItemStack stack) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null) {
            return null;
        }
        return customData.copyTag();
    }

    private void saveCoordinates(ItemStack stack, BlockPos pos) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("x", pos.getX());
        tag.putInt("y", pos.getY());
        tag.putInt("z", pos.getZ());
        tag.putLong("time", System.currentTimeMillis());

        CustomData customData = CustomData.of(tag);
        stack.set(DataComponents.CUSTOM_DATA, customData);
    }

    private void clearCoordinates(ItemStack stack) {
        stack.remove(DataComponents.CUSTOM_DATA);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        CompoundTag tag = getCoordinatesTag(stack);
        return tag != null && tag.contains("x");
    }
}