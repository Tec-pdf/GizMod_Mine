package org.gizmod.datagen;

import org.gizmod.Gizmod;
import org.gizmod.chalk.ChalkVariant;
import org.gizmod.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.DyeColor;
import net.minecraftforge.common.data.LanguageProvider;

//Gera os textos do mod em en_us e pt_br
public class ModLangProvider extends LanguageProvider {
    //Seguem a ordem dos ids de DyeColor, de white até black
    private static final String[] COLORS_EN = {
            "White", "Orange", "Magenta", "Light Blue", "Yellow", "Lime", "Pink", "Gray",
            "Light Gray", "Cyan", "Purple", "Blue", "Brown", "Green", "Red", "Black"};
    private static final String[] COLORS_PT = {
            "Branco", "Laranja", "Magenta", "Azul-claro", "Amarelo", "Verde-limão", "Rosa", "Cinza",
            "Cinza-claro", "Ciano", "Roxo", "Azul", "Marrom", "Verde", "Vermelho", "Preto"};

    private final boolean portuguese;

    public ModLangProvider(PackOutput output, String locale) {
        super(output, Gizmod.MODID, locale);
        this.portuguese = locale.equals("pt_br");
    }

    private String t(String en, String pt) {
        return portuguese ? pt : en;
    }

    private String chalkName(DyeColor color, ChalkVariant variant) {
        String colorEn = COLORS_EN[color.getId()];
        String colorPt = COLORS_PT[color.getId()];
        return switch (variant) {
            case NORMAL -> t(colorEn + " Chalk", "Giz " + colorPt);
            case WAXED -> t("Waterproof " + colorEn + " Chalk", "Giz " + colorPt
                    + " à Prova d'Água");
            case PHANTOM -> t("Phantom " + colorEn + " Chalk", "Giz " + colorPt + " Fantasma");
            case TEMPORARY -> t("Temporary " + colorEn + " Chalk", "Giz " + colorPt
                    + " Temporário");
            case GLOWING -> t("Glowing " + colorEn + " Chalk", "Giz " + colorPt + " Brilhante");
        };
    }

    @Override
    protected void addTranslations() {
        add("itemGroup." + Gizmod.MODID, t("Chalk of All Colors", "Giz de Todas as Cores"));

        for (DyeColor color : DyeColor.values()) {
            for (ChalkVariant variant : ChalkVariant.values()) {
                add(ModItems.CHALKS.get(color).get(variant).get(), chalkName(color, variant));
            }
        }

        add(ModItems.CHALK_CASE_COPPER.get(), t("Copper Chalk Case", "Estojo de Giz de Cobre"));
        add(ModItems.CHALK_CASE_IRON.get(), t("Iron Chalk Case", "Estojo de Giz de Ferro"));
        add(ModItems.CHALK_CASE_GOLD.get(), t("Golden Chalk Case", "Estojo de Giz de Ouro"));

        add("tooltip.gizmod.variant.waxed",
                t("Drawings do not wash away in water", "Os desenhos não somem na água"));
        add("tooltip.gizmod.variant.phantom",
                t("Drawings are only visible with Night Vision",
                        "Os desenhos só aparecem com Visão Noturna"));
        add("tooltip.gizmod.variant.temporary",
                t("Drawings last 3 minutes", "Os desenhos duram 3 minutos"));
        add("tooltip.gizmod.variant.glowing",
                t("Drawings glow in the dark", "Os desenhos brilham no escuro"));

        add("tooltip.gizmod.case_slots", t("Chalks: %s/%s", "Gizes: %s/%s"));
        add("tooltip.gizmod.case_hint",
                t("Use on a block to draw. Use in the air or Shift + use to open.",
                        "Use num bloco para desenhar. Use no ar ou Shift + usar para abrir."));

        add("gui.gizmod.draw.title", t("Draw with chalk", "Desenhar com giz"));
        add("gui.gizmod.draw.done", t("Done", "Concluir"));
        add("gui.gizmod.draw.undo_all", t("Undo all", "Desfazer tudo"));
        add("gui.gizmod.draw.cancel", t("Cancel", "Cancelar"));
        add("gui.gizmod.draw.pixels", t("New pixels: %s", "Pixels novos: %s"));
        add("message.gizmod.no_chalk", t("There is no chalk to draw with.",
                "Não há giz para desenhar."));
        add("message.gizmod.limit_reached",
                t("There are too many chalk drawings in this area.",
                        "Há desenhos de giz demais nesta área."));
        add("message.gizmod.draw_rejected",
                t("The drawing was refused (no permission, or the click expired).",
                        "O desenho foi recusado (sem permissão ou o clique expirou)."));
    }
}
