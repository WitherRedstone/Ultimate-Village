package com.chinaex123.ultimate_village.register;

import com.chinaex123.ultimate_village.UltimateVillage;
import com.chinaex123.ultimate_village.server.TrailSeeking;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItem {
    public static final DeferredRegister.Items ITEMS_REGISTER =
            DeferredRegister.createItems(UltimateVillage.MOD_ID);

    public static final DeferredItem<Item> TRAIL_SEEKING =
            ITEMS_REGISTER.register("trail_seeking", () -> new TrailSeeking(new Item.Properties()));

    // 注册到游戏
    public static void register(IEventBus eventBus){
        ITEMS_REGISTER.register(eventBus);
    }
}