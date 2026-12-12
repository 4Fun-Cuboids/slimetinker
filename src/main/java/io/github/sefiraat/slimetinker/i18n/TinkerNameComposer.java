package io.github.sefiraat.slimetinker.i18n;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.bukkit.inventory.meta.ItemMeta;

import io.github.sefiraat.slimetinker.compat.Pdc;
import io.github.sefiraat.slimetinker.items.tinkermaterials.TinkerMaterial;
import io.github.sefiraat.slimetinker.items.tinkermaterials.TinkerMaterialManager;
import io.github.sefiraat.slimetinker.utils.ItemUtils;
import io.github.sefiraat.slimetinker.utils.Keys;
import io.github.sefiraat.slimetinker.utils.ThemeUtils;
import net.md_5.bungee.api.ChatColor;

/**
 * Thread-safe name composition for tools / armour / parts from PDC material tags.
 * Shared by {@link TinkerTranslationListener} and {@link TinkerItemTextResolver}.
 */
public final class TinkerNameComposer {

    // (PART_CLASS[, PART_TYPE]) -> English display word, mirroring Parts templates.
    private static final Map<String, String> PART_NAMES;

    static {
        Map<String, String> m = new HashMap<>();
        m.put("HEAD_SHOVEL", "Shovel Head");
        m.put("HEAD_PICK", "Pickaxe Head");
        m.put("HEAD_AXE", "Axe Head");
        m.put("HEAD_HOE", "Hoe Head");
        m.put("HEAD_SWORD", "Sword Blade");
        m.put("ROD", "Tool Rod");
        m.put("BINDING", "Binding");
        m.put("PLATE_HELMET", "Helmet Plates");
        m.put("PLATE_CHESTPLATE", "Chestplate Plates");
        m.put("PLATE_LEGGINGS", "Legging Plates");
        m.put("PLATE_BOOTS", "Boot Plates");
        m.put("GAMBESON", "Gambeson");
        m.put("LINKS", "Mail Links");
        m.put("REPAIR", "Repair Kit");
        PART_NAMES = Collections.unmodifiableMap(m);
    }

    private TinkerNameComposer() {}

    @Nonnull
    public static String composeTool(@Nonnull ItemMeta meta, @Nullable String language) {
        String head = ItemUtils.getToolHeadMaterial(meta);
        String binder = ItemUtils.getToolBindingMaterial(meta);
        String rod = ItemUtils.getToolRodMaterial(meta);
        String type = ItemUtils.getToolTypeName(meta);

        return color(head) + TinkerLang.translate("materials", head, language)
            + "-" + color(binder) + TinkerLang.translate("materials", binder, language)
            + "-" + color(rod) + TinkerLang.translate("materials", rod, language)
            + " " + ChatColor.WHITE + TinkerLang.translate("tool-types", type, language);
    }

    @Nonnull
    public static String composeArmour(@Nonnull ItemMeta meta, @Nullable String language) {
        String plate = ItemUtils.getArmourPlateMaterial(meta);
        String gambeson = ItemUtils.getArmourGambesonMaterial(meta);
        String links = ItemUtils.getArmourLinksMaterial(meta);
        String type = ItemUtils.getArmourTypeName(meta);

        return color(plate) + TinkerLang.translate("materials", plate, language)
            + "-" + color(gambeson) + TinkerLang.translate("materials", gambeson, language)
            + "-" + color(links) + TinkerLang.translate("materials", links, language)
            + " " + ChatColor.WHITE + TinkerLang.translate("armour-types", type, language);
    }

    @Nullable
    public static String composePart(@Nonnull ItemMeta meta, @Nullable String language) {
        String material = Pdc.getString(meta, Keys.PART_MATERIAL.toString());
        String partClass = Pdc.getString(meta, Keys.PART_CLASS.toString());
        String partType = Pdc.getString(meta, Keys.PART_TYPE.toString());

        if (material == null || partClass == null) {
            return null;
        }

        String key = partType != null ? partClass + "_" + partType : partClass;
        String english = PART_NAMES.get(key);

        if (english == null) {
            return null;
        }

        String partName = TinkerLang.lookup("part-types", key, language);
        if (partName == null) {
            partName = english;
        }

        return color(material) + TinkerLang.translate("materials", material, language)
            + ThemeUtils.ITEM_PART + " " + partName;
    }

    @Nonnull
    private static String color(@Nullable String materialId) {
        if (materialId == null) {
            return "";
        }
        TinkerMaterial material = TinkerMaterialManager.getById(materialId);
        return material == null ? "" : material.getColor().toString();
    }
}
