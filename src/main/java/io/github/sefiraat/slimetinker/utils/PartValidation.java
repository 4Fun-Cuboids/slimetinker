package io.github.sefiraat.slimetinker.utils;

import io.github.sefiraat.slimetinker.compat.Pdc;
import io.github.sefiraat.slimetinker.items.tinkermaterials.TinkerMaterialManager;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Shared part checks for the Tool Table and Armour Table.
 *
 * @implNote A part is only usable when its class, material and (for heads and plates) type are all present and
 *           the material is a registered {@link io.github.sefiraat.slimetinker.items.tinkermaterials.TinkerMaterial}.
 *           The tables used to accept a part with a missing type or an unknown material and then threw while
 *           building the result - from the block ticker as well, so Slimefun deleted the table after a few
 *           ticks. Bindings and gambesons crafted in the Tinker's Workbench before their template carried an
 *           identity have only their Slimefun id; their material is read from that id so they keep working.
 */
public final class PartValidation {

    public static final Set<String> TOOL_HEAD_TYPES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
        Ids.SHOVEL, Ids.PICKAXE, Ids.AXE, Ids.HOE, Ids.SWORD
    )));

    public static final Set<String> ARMOUR_PLATE_TYPES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
        Ids.HELMET, Ids.CHESTPLATE, Ids.LEGGINGS, Ids.BOOTS
    )));

    private static final String SLIMEFUN_ID_KEY = "slimefun:slimefun_item";

    private PartValidation() {}

    /**
     * Returns the part's material if {@code item} is a usable part of {@code expectedClass}, otherwise null.
     */
    @Nullable
    public static String material(@Nullable ItemStack item, String expectedClass) {
        ItemMeta meta = meta(item);
        if (meta == null) {
            return null;
        }

        String partClass = Pdc.getString(meta, Keys.PART_CLASS.toString());
        String material = Pdc.getString(meta, Keys.PART_MATERIAL.toString());

        if (partClass != null || material != null) {
            return expectedClass.equals(partClass) && isMaterial(material) ? material : null;
        }

        String prefix = legacyPrefix(expectedClass);
        if (prefix == null) {
            return null;
        }

        String id = Pdc.getString(meta, SLIMEFUN_ID_KEY);
        if (id == null || !id.startsWith(prefix)) {
            return null;
        }

        String fromId = id.substring(prefix.length());
        return isMaterial(fromId) ? fromId : null;
    }

    /**
     * Returns the part's type (for example {@code PICK} or {@code HELMET}) if it is one of {@code allowed}, otherwise null.
     */
    @Nullable
    public static String type(@Nullable ItemStack item, Set<String> allowed) {
        ItemMeta meta = meta(item);
        if (meta == null) {
            return null;
        }

        String partType = Pdc.getString(meta, Keys.PART_TYPE.toString());
        return partType != null && allowed.contains(partType) ? partType : null;
    }

    @Nullable
    private static ItemMeta meta(@Nullable ItemStack item) {
        return item == null || !item.hasItemMeta() ? null : item.getItemMeta();
    }

    private static boolean isMaterial(@Nullable String id) {
        return id != null && TinkerMaterialManager.getById(id) != null;
    }

    @Nullable
    private static String legacyPrefix(String expectedClass) {
        if (Ids.BINDING.equals(expectedClass)) {
            return "PART_BINDING_";
        }
        if (Ids.GAMBESON.equals(expectedClass)) {
            return "PART_GAMBESON_";
        }
        return null;
    }
}
