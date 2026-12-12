package io.github.sefiraat.slimetinker.utils;

import io.github.mooy1.infinitylib.common.StackUtils;
import io.github.sefiraat.slimetinker.compat.Pdc;
import io.github.sefiraat.slimetinker.items.tinkermaterials.TinkerMaterialManager;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nullable;
import java.util.Set;

/**
 * Shared part checks for Tool / Armour tables.
 * Legacy Workbench binders/gambesons without PDC are accepted only via SF id prefix.
 */
public final class PartValidation {

    public static final Set<String> TOOL_HEAD_TYPES = Set.of(
        Ids.SHOVEL, Ids.PICKAXE, Ids.AXE, Ids.HOE, Ids.SWORD
    );

    public static final Set<String> ARMOUR_PLATE_TYPES = Set.of(
        Ids.HELMET, Ids.CHESTPLATE, Ids.LEGGINGS, Ids.BOOTS
    );

    private PartValidation() {
    }

    /**
     * Returns the part material if {@code item} is a valid part of {@code expectedClass}, otherwise null.
     */
    @Nullable
    public static String material(@Nullable ItemStack item, String expectedClass) {
        if (item == null || !item.hasItemMeta()) {
            return null;
        }

        String partClass = Pdc.getString(item, Keys.PART_CLASS.toString());
        String mat = Pdc.getString(item, Keys.PART_MATERIAL.toString());

        if (expectedClass.equals(partClass)
            && mat != null
            && TinkerMaterialManager.getById(mat) != null) {
            return mat;
        }

        // Legacy: Workbench binders/gambesons crafted before package B have SF id but no PDC.
        if (partClass == null && mat == null
            && (Ids.BINDING.equals(expectedClass) || Ids.GAMBESON.equals(expectedClass))) {
            String id = StackUtils.getId(item);
            String prefix = Ids.BINDING.equals(expectedClass) ? "PART_BINDING_" : "PART_GAMBESON_";
            if (id != null && id.startsWith(prefix)) {
                String fromId = id.substring(prefix.length());
                if (TinkerMaterialManager.getById(fromId) != null) {
                    return fromId;
                }
            }
        }

        return null;
    }

    /**
     * Returns the part type (e.g. {@code PICK}, {@code HELMET}) if present and allowed, otherwise null.
     */
    @Nullable
    public static String type(@Nullable ItemStack item, Set<String> allowed) {
        if (item == null || !item.hasItemMeta() || allowed == null) {
            return null;
        }
        String partType = Pdc.getString(item, Keys.PART_TYPE.toString());
        if (partType != null && allowed.contains(partType)) {
            return partType;
        }
        return null;
    }
}
