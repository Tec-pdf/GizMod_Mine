package org.gizmod.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.gizmod.Gizmod;
import org.gizmod.chalk.ChalkVariant;

public final class ModTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Gizmod.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + Gizmod.MODID))
                    .icon(() -> new ItemStack(
                            ModItems.CHALKS.get(DyeColor.RED).get(ChalkVariant.NORMAL).get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.CHALK_CASE_COPPER.get());
                        output.accept(ModItems.CHALK_CASE_IRON.get());
                        output.accept(ModItems.CHALK_CASE_GOLD.get());
                        for(ChalkVariant variant : ChalkVariant.values()){
                            for(DyeColor color : DyeColor.values()){
                                output.accept(ModItems.CHALKS.get(color).get(variant).get());
                            }
                        }
                    })
                    .build());

    private ModTabs(){}
}
