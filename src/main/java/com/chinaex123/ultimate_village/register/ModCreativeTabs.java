package com.chinaex123.ultimate_village.register;

import com.chinaex123.ultimate_village.UltimateVillage;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

// 模组创造模式标签页注册类
public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, UltimateVillage.MOD_ID);

    public static final Supplier<CreativeModeTab> ULTIMATE_VILLAGE_TAB =
            CREATIVE_MODE_TAB.register("ultimate_village_tab", () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItem.TRAIL_SEEKING.get()))
                    .title(Component.translatable("itemGroup.ultimate_village_tab"))
                    .displayItems((parameters, output) -> {

                        output.accept(ModItem.TRAIL_SEEKING.get()); // 寻迹罗盘

                    })
                    .build());

    // 注册到NeoForge事件总线里
    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TAB.register(eventBus);
    }
}
