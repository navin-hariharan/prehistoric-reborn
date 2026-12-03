package com.prehistoricreborn.registry;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.lab.LabMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, PrehistoricReborn.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<LabMenu>> LAB_MACHINE = MENUS.register("lab_machine",
            () -> IMenuTypeExtension.create(LabMenu::client));


    private ModMenus() {}
}
