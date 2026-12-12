package io.github.sefiraat.slimetinker.items;

import io.github.sefiraat.slimetinker.SlimeTinker;
import io.github.sefiraat.slimetinker.itemgroups.ItemGroups;
import io.github.sefiraat.slimetinker.items.tinkermaterials.elements.MaterialTrait;
import io.github.sefiraat.slimetinker.items.templates.PartTemplate;
import io.github.sefiraat.slimetinker.items.templates.RepairkitTemplate;
import io.github.sefiraat.slimetinker.items.workstations.smeltery.DummySmeltery;
import io.github.sefiraat.slimetinker.items.workstations.workbench.DummyWorkbench;
import io.github.sefiraat.slimetinker.compat.Pdc;
import io.github.sefiraat.slimetinker.utils.Ids;
import io.github.sefiraat.slimetinker.utils.ItemUtils;
import io.github.sefiraat.slimetinker.utils.Keys;
import io.github.sefiraat.slimetinker.utils.SkullTextures;
import io.github.sefiraat.slimetinker.utils.ThemeUtils;
import io.github.sefiraat.slimetinker.utils.enums.ThemeItemType;
import io.github.thebusybiscuit.slimefun5.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun5.implementation.items.blocks.UnplaceableBlock;
import io.github.sefiraat.slimetinker.utils.MaterialCompat;
import io.github.thebusybiscuit.slimefun5.api.recipes.RecipeType;
import io.github.thebusybiscuit.slimefun5.libraries.xseries.XMaterial;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import javax.annotation.Nullable;

public final class Parts {

    private Parts() {
        throw new UnsupportedOperationException("Utility Class");
    }

    public static final String DESC_ERROR = "Error";

    public static final SlimefunItemStack PART_SHOVEL_HEAD_DUMMY = new BaseItem("PART_SHOVEL_HEAD_DUMMY", SkullTextures.PART_SHOVEL_HEAD);

    public static final SlimefunItemStack PART_PICKAXE_HEAD_DUMMY = new BaseItem("PART_PICKAXE_HEAD_DUMMY", SkullTextures.PART_PICKAXE_HEAD);

    public static final SlimefunItemStack PART_AXE_HEAD_DUMMY = new BaseItem("PART_AXE_HEAD_DUMMY", SkullTextures.PART_AXE_HEAD);

    public static final SlimefunItemStack PART_HOE_HEAD_DUMMY = new BaseItem("PART_HOE_HEAD_DUMMY", SkullTextures.PART_HOE_HEAD);

    public static final SlimefunItemStack PART_SWORD_BLADE_DUMMY = new BaseItem("PART_SWORD_BLADE_DUMMY", SkullTextures.PART_SWORD_BLADE);

    public static final SlimefunItemStack PART_TOOL_ROD_DUMMY = new BaseItem("PART_TOOL_ROD_DUMMY", SkullTextures.PART_TOOL_ROD);

    public static final SlimefunItemStack PART_BINDING_DUMMY = new BaseItem("PART_BINDING_DUMMY", SkullTextures.PART_BINDING);

    public static final SlimefunItemStack PART_HELM_PLATE_DUMMY = new BaseItem("PART_HELM_PLATE_DUMMY", SkullTextures.PART_HELM_PLATES);

    public static final SlimefunItemStack PART_CHEST_PLATE_DUMMY = new BaseItem("PART_CHEST_PLATE_DUMMY", SkullTextures.PART_CHEST_PLATES);

    public static final SlimefunItemStack PART_LEG_PLATE_DUMMY = new BaseItem("PART_LEG_PLATE_DUMMY", SkullTextures.PART_LEG_PLATES);

    public static final SlimefunItemStack PART_BOOT_PLATE_DUMMY = new BaseItem("PART_BOOT_PLATE_DUMMY", SkullTextures.PART_BOOTS_PLATES);

    public static final SlimefunItemStack PART_MAIL_LINKS_DUMMY = new BaseItem("PART_MAIL_LINKS_DUMMY", SkullTextures.PART_LINKS);

    public static final SlimefunItemStack PART_GAMBESON_DUMMY = new BaseItem("PART_GAMBESON_DUMMY", SkullTextures.PART_GAMBESON);

    public static final SlimefunItemStack PART_REPAIR_KIT_DUMMY = new BaseItem("PART_REPAIR_KIT_DUMMY", MaterialCompat.safe(XMaterial.CHEST_MINECART));

    public static final SlimefunItemStack PART_AXE_HEAD = new BaseItem("PART_AXE_HEAD", SkullTextures.PART_AXE_HEAD);

    public static final SlimefunItemStack PART_HOE_HEAD = new BaseItem("PART_HOE_HEAD", SkullTextures.PART_HOE_HEAD);

    public static final SlimefunItemStack PART_PICKAXE_HEAD = new BaseItem("PART_PICKAXE_HEAD", SkullTextures.PART_PICKAXE_HEAD);

    public static final SlimefunItemStack PART_SHOVEL_HEAD = new BaseItem("PART_SHOVEL_HEAD", SkullTextures.PART_SHOVEL_HEAD);

    public static final SlimefunItemStack PART_SWORD_BLADE = new BaseItem("PART_SWORD_BLADE", SkullTextures.PART_SWORD_BLADE);

    public static final SlimefunItemStack PART_TOOL_ROD = new BaseItem("PART_TOOL_ROD", SkullTextures.PART_TOOL_ROD);

    public static final SlimefunItemStack PART_REPAIR_KIT = new BaseItem("PART_REPAIR_KIT", MaterialCompat.safe(XMaterial.CHEST_MINECART));

    public static final SlimefunItemStack PART_BINDING_GENERAL_DISPLAY = new BaseItem("PART_BINDING_GENERAL_DISPLAY", MaterialCompat.safe(XMaterial.STRING));

    public static final SlimefunItemStack PART_HELM_PLATES = new BaseItem("PART_HELM_PLATES", SkullTextures.PART_HELM_PLATES);

    public static final SlimefunItemStack PART_CHEST_PLATES = new BaseItem("PART_CHEST_PLATES", SkullTextures.PART_CHEST_PLATES);

    public static final SlimefunItemStack PART_LEG_PLATES = new BaseItem("PART_LEG_PLATES", SkullTextures.PART_LEG_PLATES);

    public static final SlimefunItemStack PART_BOOTS_PLATES = new BaseItem("PART_BOOTS_PLATES", SkullTextures.PART_BOOTS_PLATES);

    public static final SlimefunItemStack PART_MAIL_LINKS = ThemeUtils.themedItemStack(
        "PART_MAIL_LINKS",
        SkullTextures.PART_LINKS,
        ThemeItemType.PART,
        DESC_ERROR,
        ThemeUtils.PASSIVE + DESC_ERROR
    );

    public static final SlimefunItemStack PART_GAMBESON_GENERAL_DISPLAY = new BaseItem("PART_GAMBESON_GENERAL_DISPLAY", MaterialCompat.safe(XMaterial.STRING));

    // Statics for Recipes
    public static final PartTemplate SHOVEL_HEAD = new PartTemplate(ItemGroups.DUMMY, PART_SHOVEL_HEAD, DummySmeltery.TYPE, new ItemStack[9], "Shovel Head");
    public static final PartTemplate PICKAXE_HEAD = new PartTemplate(ItemGroups.DUMMY, PART_PICKAXE_HEAD, DummySmeltery.TYPE, new ItemStack[9], "Pickaxe Head");
    public static final PartTemplate AXE_HEAD = new PartTemplate(ItemGroups.DUMMY, PART_AXE_HEAD, DummySmeltery.TYPE, new ItemStack[9], "Axe Head");
    public static final PartTemplate HOE_HEAD = new PartTemplate(ItemGroups.DUMMY, PART_HOE_HEAD, DummySmeltery.TYPE, new ItemStack[9], "Hoe Head");
    public static final PartTemplate SWORD_BLADE = new PartTemplate(ItemGroups.DUMMY, PART_SWORD_BLADE, DummySmeltery.TYPE, new ItemStack[9], "Sword Blade");
    public static final PartTemplate TOOL_ROD = new PartTemplate(ItemGroups.DUMMY, PART_TOOL_ROD, DummySmeltery.TYPE, new ItemStack[9], "Tool Rod");
    public static final RepairkitTemplate REPAIR_KIT = new RepairkitTemplate(ItemGroups.DUMMY, PART_REPAIR_KIT, DummySmeltery.TYPE, new ItemStack[9], "Repair Kit");
    public static final PartTemplate HELM_PLATE = new PartTemplate(ItemGroups.DUMMY, PART_HELM_PLATES, DummySmeltery.TYPE, new ItemStack[9], "Helmet Plates");
    public static final PartTemplate CHEST_PLATE = new PartTemplate(ItemGroups.DUMMY, PART_CHEST_PLATES, DummySmeltery.TYPE, new ItemStack[9], "Chestplate Plates");
    public static final PartTemplate LEG_PLATE = new PartTemplate(ItemGroups.DUMMY, PART_LEG_PLATES, DummySmeltery.TYPE, new ItemStack[9], "Legging Plates");
    public static final PartTemplate BOOT_PLATE = new PartTemplate(ItemGroups.DUMMY, PART_BOOTS_PLATES, DummySmeltery.TYPE, new ItemStack[9], "Boot Plates");
    public static final PartTemplate MAIL_LINKS = new PartTemplate(ItemGroups.DUMMY, PART_MAIL_LINKS, DummySmeltery.TYPE, new ItemStack[9], "Mail Links");

    public static void set(SlimeTinker p) {

        // Dummies for the recipe book
        registerPartEntry(p, PART_SHOVEL_HEAD_DUMMY, DummySmeltery.TYPE, ItemUtils.getMiddleOnlyRecipe(Casts.CAST_SHOVELHEAD.item()), Ids.HEAD, Ids.SHOVEL);
        registerPartEntry(p, PART_PICKAXE_HEAD_DUMMY, DummySmeltery.TYPE, ItemUtils.getMiddleOnlyRecipe(Casts.CAST_PICKAXEHEAD.item()), Ids.HEAD, Ids.PICKAXE);
        registerPartEntry(p, PART_AXE_HEAD_DUMMY, DummySmeltery.TYPE, ItemUtils.getMiddleOnlyRecipe(Casts.CAST_AXEHEAD.item()), Ids.HEAD, Ids.AXE);
        registerPartEntry(p, PART_HOE_HEAD_DUMMY, DummySmeltery.TYPE, ItemUtils.getMiddleOnlyRecipe(Casts.CAST_HOEHEAD.item()), Ids.HEAD, Ids.HOE);
        registerPartEntry(p, PART_SWORD_BLADE_DUMMY, DummySmeltery.TYPE, ItemUtils.getMiddleOnlyRecipe(Casts.CAST_SWORDBLADE.item()), Ids.HEAD, Ids.SWORD);
        registerPartEntry(p, PART_TOOL_ROD_DUMMY, DummySmeltery.TYPE, ItemUtils.getMiddleOnlyRecipe(Casts.CAST_TOOLROD.item()), Ids.ROD, null);
        registerPartEntry(p, PART_BINDING_DUMMY, DummyWorkbench.TYPE, new ItemStack[]{
        PART_BINDING_GENERAL_DISPLAY.item(), null, PART_BINDING_GENERAL_DISPLAY.item(),
            null, PART_BINDING_GENERAL_DISPLAY.item(), null,
        PART_BINDING_GENERAL_DISPLAY.item(), null, PART_BINDING_GENERAL_DISPLAY.item()
        }, Ids.BINDING, null);
        registerPartEntry(p, PART_HELM_PLATE_DUMMY, DummySmeltery.TYPE, ItemUtils.getMiddleOnlyRecipe(Casts.CAST_HELM_PLATE.item()), Ids.PLATE, Ids.HELMET);
        registerPartEntry(p, PART_CHEST_PLATE_DUMMY, DummySmeltery.TYPE, ItemUtils.getMiddleOnlyRecipe(Casts.CAST_CHEST_PLATE.item()), Ids.PLATE, Ids.CHESTPLATE);
        registerPartEntry(p, PART_LEG_PLATE_DUMMY, DummySmeltery.TYPE, ItemUtils.getMiddleOnlyRecipe(Casts.CAST_LEG_PLATE.item()), Ids.PLATE, Ids.LEGGINGS);
        registerPartEntry(p, PART_BOOT_PLATE_DUMMY, DummySmeltery.TYPE, ItemUtils.getMiddleOnlyRecipe(Casts.CAST_BOOT_PLATE.item()), Ids.PLATE, Ids.BOOTS);
        registerPartEntry(p, PART_MAIL_LINKS_DUMMY, DummySmeltery.TYPE, ItemUtils.getMiddleOnlyRecipe(Casts.CAST_MAIL_LINK.item()), Ids.LINKS, null);
        registerPartEntry(p, PART_GAMBESON_DUMMY, DummyWorkbench.TYPE, new ItemStack[]{
            null, PART_GAMBESON_GENERAL_DISPLAY.item(), PART_BINDING_GENERAL_DISPLAY.item(),
        PART_GAMBESON_GENERAL_DISPLAY.item(), null, PART_GAMBESON_GENERAL_DISPLAY.item(),
        PART_BINDING_GENERAL_DISPLAY.item(), PART_GAMBESON_GENERAL_DISPLAY.item(), null
        }, Ids.GAMBESON, null);
        registerPartEntry(p, PART_REPAIR_KIT_DUMMY, DummySmeltery.TYPE, ItemUtils.getMiddleOnlyRecipe(Casts.CAST_REPAIRKIT.item()), Ids.REPAIR, null);

        // Real ones, not in recipe book due to the variations
        registerTemplateOnly(p, SHOVEL_HEAD);
        registerTemplateOnly(p, PICKAXE_HEAD);
        registerTemplateOnly(p, AXE_HEAD);
        registerTemplateOnly(p, HOE_HEAD);
        registerTemplateOnly(p, SWORD_BLADE);
        registerTemplateOnly(p, TOOL_ROD);

        registerTemplateOnly(p, MAIL_LINKS);
        registerTemplateOnly(p, REPAIR_KIT);

        registerTemplateOnly(p, HELM_PLATE);
        registerTemplateOnly(p, CHEST_PLATE);
        registerTemplateOnly(p, LEG_PLATE);
        registerTemplateOnly(p, BOOT_PLATE);

        registerDisplayOnly(p, PART_BINDING_GENERAL_DISPLAY);
        registerDisplayOnly(p, PART_GAMBESON_GENERAL_DISPLAY);
        registerDisplayOnly(p, MaterialTrait.PROP_HEAD);
        registerDisplayOnly(p, MaterialTrait.PROP_BINDING);
        registerDisplayOnly(p, MaterialTrait.PROP_ROD);
        registerDisplayOnly(p, MaterialTrait.PROP_PLATES);
        registerDisplayOnly(p, MaterialTrait.PROP_GAMBESON);
        registerDisplayOnly(p, MaterialTrait.PROP_LINKS);
    }

    /**
     * Registers a stack that only ever appears as an ingredient in guide recipes, so following it in the guide
     * lands on an item instead of nothing; hidden, and never obtainable as anything usable.
     */
    private static void registerDisplayOnly(SlimeTinker plugin, SlimefunItemStack item) {
        UnplaceableBlock display = new UnplaceableBlock(ItemGroups.DUMMY, item, RecipeType.NULL, new ItemStack[9]);
        display.register(plugin);
        display.setHidden(true);
    }

    /**
     * Registers a material-less shape template and keeps it out of the guide.
     *
     * @implNote These carry no material in their PDC, so no workstation will accept one - they exist only so
     *           that parts already in player inventories keep resolving. Guide search filters on the item's
     *           own hidden flag rather than the dummy item group they sit in, so without this they are both
     *           reachable and useless. Hidden after registering because a server that booted earlier has
     *           {@code hide-in-guide: false} persisted, which {@code SlimefunItem#register} would let win.
     */
    private static void registerTemplateOnly(SlimeTinker plugin, UnplaceableBlock template) {
        template.register(plugin);
        template.setHidden(true);
    }

    /**
     * The material a part obtained straight from the guide is made of. Any registered
     * {@link io.github.sefiraat.slimetinker.items.tinkermaterials.TinkerMaterial} works; iron is the
     * lowest-tier one that always exists.
     */
    private static final String GUIDE_PART_MATERIAL = Ids.IRON;

    /**
     * Registers a part's guide entry and stamps it with the part identity every workstation reads.
     *
     * @implNote The tables identify a part purely from its persistent data ({@code ST_Class}/{@code ST_Type}
     *           /{@code ST_Material}), which only {@link PartTemplate#getStack} used to write - so a part
     *           taken from the guide carried none and every table silently refused to combine it. Stamping
     *           the registered template makes a guide part a real, usable {@code GUIDE_PART_MATERIAL} part.
     *           <p>
     *           Hidden from the guide: {@code TinkerMaterial} registers a real part per material with the
     *           same casting recipe, and {@link PartVariantGroups} collapses those into one tile per shape,
     *           so this entry only added a duplicate placeholder tile beside them. It stays registered so
     *           parts already in player inventories keep resolving.
     */
    private static void registerPartEntry(SlimeTinker plugin, SlimefunItemStack item, RecipeType recipeType,
            ItemStack[] recipe, String partClass, @Nullable String partType) {
        UnplaceableBlock entry = new UnplaceableBlock(ItemGroups.PARTS, item, recipeType, recipe);
        entry.register(plugin);
        entry.setHidden(true);

        ItemStack template = entry.getItem();
        ItemMeta meta = template.getItemMeta();

        if (meta == null) {
            return;
        }

        Pdc.setString(meta, Keys.PART_MATERIAL.toString(), GUIDE_PART_MATERIAL);
        Pdc.setString(meta, Keys.PART_CLASS.toString(), partClass);

        if (partType != null) {
            Pdc.setString(meta, Keys.PART_TYPE.toString(), partType);
        }

        template.setItemMeta(meta);
    }
}





