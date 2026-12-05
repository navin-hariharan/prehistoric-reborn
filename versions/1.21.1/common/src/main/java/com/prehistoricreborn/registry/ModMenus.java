package com.prehistoricreborn.registry;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.lab.LabMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import com.prehistoricreborn.platform.Services;
import com.prehistoricreborn.platform.registry.DeferredHolder;
import com.prehistoricreborn.platform.registry.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, PrehistoricReborn.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<LabMenu>> LAB_MACHINE = MENUS.register("lab_machine",
            () -> Services.PLATFORM.createMenuType(LabMenu::client));


    private ModMenus() {}
}
