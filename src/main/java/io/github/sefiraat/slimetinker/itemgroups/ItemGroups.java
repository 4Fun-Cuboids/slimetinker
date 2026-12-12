package io.github.sefiraat.slimetinker.itemgroups;

import io.github.sefiraat.slimetinker.SlimeTinker;
import io.github.sefiraat.slimetinker.utils.Keys;
import io.github.sefiraat.slimetinker.utils.MaterialCompat;
import io.github.sefiraat.slimetinker.utils.SkullTextures;
import io.github.sefiraat.slimetinker.utils.ThemeUtils;
import io.github.thebusybiscuit.slimefun5.libraries.dough.items.CustomItemStack;
import io.github.thebusybiscuit.slimefun5.libraries.xseries.XMaterial;
import io.github.thebusybiscuit.slimefun5.utils.compatibility.VersionedPlayerHead;
import org.bukkit.inventory.ItemStack;

public final class ItemGroups {

    private ItemGroups() {
        throw new UnsupportedOperationException("Utility Class");
    }

    /**
     * Category icons must be plain {@link CustomItemStack}s. Building them with
     * {@code SlimefunItemStack("DUMMY_ID", ...)} makes SF5 overwrite the display name with the raw id.
     */
    private static ItemStack skullIcon(String texture, String name) {
        return CustomItemStack.create(VersionedPlayerHead.getItemStack(texture), name);
    }

    private static ItemStack materialIcon(XMaterial material, String name) {
        return CustomItemStack.create(MaterialCompat.safe(material), name);
    }

    public static final MainFlexGroup MAIN = new MainFlexGroup(
        Keys.ITEM_GROUP_MAIN,
        skullIcon(SkullTextures.CAT_MAIN, ThemeUtils.MAIN + "SlimeTinker")
    );
    public static final DummyItemGroup WORKSTATIONS = new DummyItemGroup(
        Keys.ITEM_GROUP_WORKSTATIONS,
        skullIcon(SkullTextures.CAT_MAIN, ThemeUtils.MAIN + "Workstations")
    );
    public static final DummyItemGroup MATERIALS = new DummyItemGroup(
        Keys.ITEM_GROUP_MATERIALS,
        skullIcon(SkullTextures.CAT_MATERIALS, ThemeUtils.MAIN + "Materials")
    );
    public static final DummyItemGroup MOLTEN_METALS = new DummyItemGroup(
        Keys.ITEM_GROUP_MOLTEN,
        skullIcon(SkullTextures.CAT_MOLTEN, ThemeUtils.MAIN + "Molten Metals")
    );
    public static final DummyItemGroup ALLOYS = new DummyItemGroup(
        Keys.ITEM_GROUP_ALLOYS,
        skullIcon(SkullTextures.CAT_ALLOYS, ThemeUtils.MAIN + "Alloy Metals")
    );
    public static final DummyItemGroup CASTS = new DummyItemGroup(
        Keys.ITEM_GROUP_CASTS,
        skullIcon(SkullTextures.CAT_CASTS, ThemeUtils.MAIN + "Casts")
    );
    public static final DummyItemGroup PARTS = new DummyItemGroup(
        Keys.ITEM_GROUP_PARTS,
        skullIcon(SkullTextures.CAT_PARTS, ThemeUtils.MAIN + "Part Building Guide")
    );
    public static final DummyItemGroup TOOLS = new DummyItemGroup(
        Keys.ITEM_GROUP_TOOLS,
        materialIcon(XMaterial.DIAMOND_SWORD, ThemeUtils.MAIN + "Tool Building Guide")
    );
    public static final DummyItemGroup ARMOUR = new DummyItemGroup(
        Keys.ITEM_GROUP_ARMOUR,
        materialIcon(XMaterial.DIAMOND_CHESTPLATE, ThemeUtils.MAIN + "Armour Building Guide")
    );
    public static final DummyItemGroup TRAITS = new DummyItemGroup(
        Keys.ITEM_GROUP_PROPERTIES,
        skullIcon(SkullTextures.CAT_TRAITS, ThemeUtils.MAIN + "Metal Traits")
    );
    public static final DummyItemGroup MODIFICATIONS = new DummyItemGroup(
        Keys.ITEM_GROUP_MODIFICATIONS,
        materialIcon(XMaterial.REDSTONE, ThemeUtils.MAIN + "Mods")
    );
    public static final DummyItemGroup PART_DICT = new DummyItemGroup(
        Keys.ITEM_GROUP_PART_DICT,
        skullIcon(SkullTextures.PART_PICKAXE_HEAD, ThemeUtils.MAIN + "Part Dictionary")
    );
    public static final DummyItemGroup DUMMY = new DummyItemGroup(
        Keys.ITEM_GROUP_DUMMY,
        materialIcon(XMaterial.BARRIER, ThemeUtils.MAIN + "SlimeTinker Dummy")
    );

    public static void set(SlimeTinker p) {
        MAIN.setTheme("tools");
        WORKSTATIONS.setTheme("machines");
        MATERIALS.setTheme("resources");
        MOLTEN_METALS.setTheme("resources");
        ALLOYS.setTheme("resources");
        CASTS.setTheme("resources");
        PARTS.setTheme("resources");
        TOOLS.setTheme("tools");
        ARMOUR.setTheme("armor");
        TRAITS.setTheme("tools");
        MODIFICATIONS.setTheme("tools");
        PART_DICT.setTheme("resources");
        // Runtime-only templates live here; keep a category so any non-hidden leftover is classified.
        DUMMY.setTheme("resources");

        MAIN.register(p);
        WORKSTATIONS.register(p);
        MATERIALS.register(p);
        MOLTEN_METALS.register(p);
        ALLOYS.register(p);
        CASTS.register(p);
        PARTS.register(p);
        TOOLS.register(p);
        ARMOUR.register(p);
        TRAITS.register(p);
        MODIFICATIONS.register(p);
        PART_DICT.register(p);
        DUMMY.register(p);
    }

}
