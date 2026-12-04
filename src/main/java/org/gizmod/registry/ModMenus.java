package org.gizmod.registry;

import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.gizmod.Gizmod;
import org.gizmod.menu.ChalkCaseMenu;

public final class ModMenus {
    //Registra os menus no DeferredRegister
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, Gizmod.MODID);

    public static final RegistryObject<MenuType<ChalkCaseMenu>> CHALK_CASE =
            MENUS.register("chalk_case", () -> IForgeMenuType.create(ChalkCaseMenu::new));

    private ModMenus(){}
}
