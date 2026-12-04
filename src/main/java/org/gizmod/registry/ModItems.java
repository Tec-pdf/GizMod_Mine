package org.gizmod.registry;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.gizmod.ChalkConfig;
import org.gizmod.Gizmod;
import org.gizmod.chalk.ChalkVariant;
import org.gizmod.item.ChalkCaseItem;
import org.gizmod.item.ChalkItem;

import java.util.EnumMap;
import java.util.Map;


public final class ModItems {
    //Registra os itens no DeferredRegister
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, Gizmod.MODID);

    //CHALKS.get(cor).get(variante) retorna o giz correspondente
    public static final Map<DyeColor, Map<ChalkVariant, RegistryObject<ChalkItem>>> CHALKS =
            new EnumMap<>(DyeColor.class);

    public static final RegistryObject<ChalkCaseItem> CHALK_CASE_COPPER =
            ITEMS.register("chalk_case_copper", () ->
                    new ChalkCaseItem(ChalkConfig.CASE_SLOTS_COPPER));
    public static final RegistryObject<ChalkCaseItem> CHALK_CASE_IRON =
            ITEMS.register("chalk_case_iron", () -> new ChalkCaseItem(ChalkConfig.CASE_SLOTS_IRON));
    public static final RegistryObject<ChalkCaseItem> CHALK_CASE_GOLD =
            ITEMS.register("chalk_case_gold", () -> new ChalkCaseItem(ChalkConfig.CASE_SLOTS_GOLD));

    //Registra as 5 variantes de cada uma das 16 cores
    static {
        for (DyeColor color : DyeColor.values()) {
            Map<ChalkVariant, RegistryObject<ChalkItem>> byVariant =
                    new EnumMap<>(ChalkVariant.class);
            for (ChalkVariant variant : ChalkVariant.values()) {
                byVariant.put(variant, ITEMS.register(chalkName(color, variant), () ->
                        new ChalkItem(color, variant)));
            }
            CHALKS.put(color, byVariant);
        }
    }

    //Nome de registro, como chalk_red, chalk_red_waxed e chalk_light_blue_glowing
    public static String chalkName(DyeColor color, ChalkVariant variant) {
        return "chalk_" + color.getName() + (variant == ChalkVariant.NORMAL ? "" : "_"
                + variant.getSerializedName());
    }

    private ModItems() {}
}
