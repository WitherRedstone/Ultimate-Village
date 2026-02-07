package com.chinaex123.ultimate_village.server;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;

public class LocatorServer {

    // 结构标签
    private static final TagKey<Structure> VILLAGE_TAG =
            TagKey.create(Registries.STRUCTURE,
                    ResourceLocation.parse("ultimate_village:ultimate_village"));

    private static final int SEARCH_RADIUS = 10000;

    /**
     * 查找最近的村庄结构
     */
    public static BlockPos findNearestVillage(ServerLevel serverLevel, BlockPos centerPos) {
        return serverLevel.findNearestMapStructure(
                VILLAGE_TAG,
                centerPos,
                SEARCH_RADIUS,
                false
        );
    }

    /**
     * 计算距离
     */
    public static double calculateDistance(BlockPos pos1, BlockPos pos2) {
        return Math.sqrt(pos1.distSqr(pos2));
    }
}