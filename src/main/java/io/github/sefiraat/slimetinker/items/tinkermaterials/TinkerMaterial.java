package io.github.sefiraat.slimetinker.items.tinkermaterials;

import io.github.sefiraat.slimetinker.SlimeTinker;
import io.github.sefiraat.slimetinker.events.friend.EventFriend;
import io.github.sefiraat.slimetinker.events.friend.TraitEventType;
import io.github.sefiraat.slimetinker.events.friend.TraitPartType;
import io.github.sefiraat.slimetinker.itemgroups.ItemGroups;
import io.github.sefiraat.slimetinker.items.Casts;
import io.github.sefiraat.slimetinker.items.templates.PartTemplate;
import io.github.sefiraat.slimetinker.items.tinkermaterials.elements.Alloy;
import io.github.sefiraat.slimetinker.items.tinkermaterials.elements.Liquid;
import io.github.sefiraat.slimetinker.items.tinkermaterials.elements.MaterialTrait;
import io.github.sefiraat.slimetinker.items.workstations.smeltery.DummySmeltery;
import io.github.sefiraat.slimetinker.items.workstations.workbench.Workbench;
import io.github.sefiraat.slimetinker.managers.TraitManager;
import io.github.sefiraat.slimetinker.utils.Ids;
import io.github.sefiraat.slimetinker.utils.Keys;
import io.github.sefiraat.slimetinker.utils.ColorCompat;
import io.github.sefiraat.slimetinker.utils.MaterialCompat;
import io.github.sefiraat.slimetinker.utils.SkullTextures;
import io.github.sefiraat.slimetinker.utils.ThemeUtils;
import io.github.sefiraat.slimetinker.utils.enums.ThemeItemType;
import io.github.thebusybiscuit.slimefun5.api.items.SlimefunItemStack;
import io.github.sefiraat.slimetinker.compat.Pdc;
import io.github.thebusybiscuit.slimefun5.libraries.xseries.XMaterial;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

public class TinkerMaterial {

    // Constructor
    private final String id;
    private final ItemStack representativeStack;

    @Nullable
    private String liquidTexture;
    private final String colorHex;

    // Liquid
    @Nullable
    private Liquid liquid;

    // Traits
    @Nullable
    private MaterialTrait traitToolHead;
    @Nullable
    private MaterialTrait traitToolBinder;
    @Nullable
    private MaterialTrait traitToolRod;
    @Nullable
    private MaterialTrait traitArmorPlates;
    @Nullable
    private MaterialTrait traitArmorGambeson;
    @Nullable
    private MaterialTrait traitArmorLinks;

    //Forms
    @Nullable
    private String formNugget;
    @Nullable
    private String formIngot;
    @Nullable
    private String formBlock;
    @Nullable
    private String formOre;
    @Nullable
    private String formGem;
    @Nullable
    private String formDust;
    @Nullable
    private String formBoots;
    @Nullable
    private String formLeggings;
    @Nullable
    private String formChestplate;
    @Nullable
    private String formHelmet;

    @Nullable
    private Alloy alloy;
    @Nullable
    private SlimefunItemStack[] alloyRecipe;

    @ParametersAreNonnullByDefault
    public TinkerMaterial(String id, ItemStack representativeStack, String colorHex) {
        this.id = id;
        this.representativeStack = representativeStack;
        this.colorHex = colorHex;
    }

    public TinkerMaterial build() {
        if (this.liquid != null) {
            this.liquid.setupLiquid(this);
        }

        if (this.alloy != null) {
            this.alloy.setupAlloy(this);
        }

        setupTraits();
        registerParts();
        return this;
    }

    public void setupTraits() {
        final TraitManager manager = SlimeTinker.getInstance().getTraitManager();

        if (this.traitToolHead != null && manager.getEnabled(this.id, Ids.HEAD)) {
            this.traitToolHead.setupTrait(this);
        }
        if (this.traitToolBinder != null && manager.getEnabled(this.id, Ids.BINDING)) {
            this.traitToolBinder.setupTrait(this);
        }
        if (this.traitToolRod != null && manager.getEnabled(this.id, Ids.ROD)) {
            this.traitToolRod.setupTrait(this);
        }

        if (this.traitArmorPlates != null && manager.getEnabled(this.id, Ids.PLATE)) {
            this.traitArmorPlates.setupTrait(this);
        }
        if (this.traitArmorGambeson != null && manager.getEnabled(this.id, Ids.GAMBESON)) {
            this.traitArmorGambeson.setupTrait(this);
        }
        if (this.traitArmorLinks != null && manager.getEnabled(this.id, Ids.LINKS)) {
            this.traitArmorLinks.setupTrait(this);
        }
        manager.save();
    }

    public void registerParts() {
        final SlimeTinker plugin = SlimeTinker.getInstance();
        final TraitManager traitManager = plugin.getTraitManager();

        // Heads (and repair kits)
        if (this.traitToolHead != null && traitManager.isEnabled(this.id, Ids.HEAD)) {
            registerPart(plugin, headStack(this.id, "SWORD", SkullTextures.PART_SWORD_BLADE),
                basicRecipe(Casts.CAST_SWORDBLADE.item(), getLiquidItemStack(2).item()),
                "Sword Blade", Ids.HEAD, Ids.SWORD);
            registerPart(plugin, headStack(this.id, "HOE", SkullTextures.PART_HOE_HEAD),
                basicRecipe(Casts.CAST_HOEHEAD.item(), getLiquidItemStack(1).item()),
                "Hoe Head", Ids.HEAD, Ids.HOE);
            registerPart(plugin, headStack(this.id, "AXE", SkullTextures.PART_AXE_HEAD),
                basicRecipe(Casts.CAST_AXEHEAD.item(), getLiquidItemStack(1).item()),
                "Axe Head", Ids.HEAD, Ids.AXE);
            registerPart(plugin, headStack(this.id, "PICK", SkullTextures.PART_PICKAXE_HEAD),
                basicRecipe(Casts.CAST_PICKAXEHEAD.item(), getLiquidItemStack(1).item()),
                "Pickaxe Head", Ids.HEAD, Ids.PICKAXE);
            registerPart(plugin, headStack(this.id, "SHOVEL", SkullTextures.PART_SHOVEL_HEAD),
                basicRecipe(Casts.CAST_SHOVELHEAD.item(), getLiquidItemStack(1).item()),
                "Shovel Head", Ids.HEAD, Ids.SHOVEL);
        }

        // Binders
        if (this.traitToolBinder != null && traitManager.isEnabled(this.id, Ids.BINDING)) {
            PartTemplate binder = new PartTemplate(
                ItemGroups.DUMMY,
                bindingStack(this.id),
                Workbench.TYPE,
                bindingRecipe(this.representativeStack),
                ThemeUtils.toTitleCase(this.id) + " Binding",
                Ids.BINDING,
                null
            );
            binder.setMaterialType(this.id);
            binder.setHidden(true);
            binder.register(plugin);
        }

        // Tool Rods
        if (this.traitToolRod != null && traitManager.isEnabled(this.id, Ids.ROD)) {
            registerPart(plugin, rodStack(this.id),
                basicRecipe(Casts.CAST_TOOLROD.item(), getLiquidItemStack(1).item()),
                "Tool Rod", Ids.ROD, null);
        }

        // Plates
        if (this.traitArmorPlates != null && traitManager.isEnabled(this.id, Ids.PLATE)) {
            registerPart(plugin, platesStack(this.id, "HELMET", SkullTextures.PART_HELM_PLATES),
                basicRecipe(Casts.CAST_HELM_PLATE.item(), getLiquidItemStack(TinkerMaterialManager.AMOUNT_ARM_HELM).item()),
                "Helmet Plates", Ids.PLATE, Ids.HELMET);
            registerPart(plugin, platesStack(this.id, "CHESTPLATE", SkullTextures.PART_CHEST_PLATES),
                basicRecipe(Casts.CAST_CHEST_PLATE.item(), getLiquidItemStack(TinkerMaterialManager.AMOUNT_ARM_CHEST).item()),
                "Chestplate Plates", Ids.PLATE, Ids.CHESTPLATE);
            registerPart(plugin, platesStack(this.id, "LEGGINGS", SkullTextures.PART_LEG_PLATES),
                basicRecipe(Casts.CAST_LEG_PLATE.item(), getLiquidItemStack(TinkerMaterialManager.AMOUNT_ARM_LEG).item()),
                "Legging Plates", Ids.PLATE, Ids.LEGGINGS);
            registerPart(plugin, platesStack(this.id, "BOOTS", SkullTextures.PART_BOOTS_PLATES),
                basicRecipe(Casts.CAST_BOOT_PLATE.item(), getLiquidItemStack(TinkerMaterialManager.AMOUNT_ARM_BOOT).item()),
                "Boot Plates", Ids.PLATE, Ids.BOOTS);
        }

        // Gambeson
        if (this.traitArmorGambeson != null && traitManager.isEnabled(this.id, Ids.GAMBESON)) {
            PartTemplate gambeson = new PartTemplate(
                ItemGroups.DUMMY,
                gambesonStack(this.id),
                Workbench.TYPE,
                gambesonRecipe(this.representativeStack),
                ThemeUtils.toTitleCase(this.id) + " Gambeson",
                Ids.GAMBESON,
                null
            );
            gambeson.setMaterialType(this.id);
            gambeson.setHidden(true);
            gambeson.register(plugin);
        }

        // Mail Links
        if (this.traitArmorLinks != null && traitManager.isEnabled(this.id, Ids.LINKS)) {
            registerPart(plugin, linksStack(this.id),
                basicRecipe(Casts.CAST_MAIL_LINK.item(), getLiquidItemStack(TinkerMaterialManager.AMOUNT_ARM_LINKS).item()),
                "Mail Links", Ids.LINKS, null);
        }

        // Repair Kit (uses PartTemplate + PDC class REPAIR so cheat/getItem stamps material)
        if (this.traitToolHead != null || this.traitArmorPlates != null) {
            registerPart(plugin, repairStack(this.id),
                basicRecipe(Casts.CAST_REPAIRKIT.item(), getLiquidItemStack(1).item()),
                "Repair Kit", Ids.REPAIR, null);
        }
    }

    private void registerPart(
        SlimeTinker plugin,
        SlimefunItemStack stack,
        ItemStack[] recipe,
        String displayName,
        String partClass,
        String partType
    ) {
        PartTemplate part = new PartTemplate(
            ItemGroups.PART_DICT,
            stack,
            DummySmeltery.TYPE,
            recipe,
            displayName,
            partClass,
            partType
        );
        part.setMaterialType(this.id);
        part.register(plugin);
    }

    public TinkerMaterial setLiquidTexture(@Nonnull String liquidTexture) {
        this.liquidTexture = liquidTexture;
        this.liquid = new Liquid(liquidTexture);
        return this;
    }

    public TinkerMaterial addAlloyRecipe(@Nonnull SlimefunItemStack... alloyRecipe) {
        this.alloyRecipe = alloyRecipe;
        this.alloy = new Alloy(alloyRecipe);
        return this;
    }

    @Nullable
    public MaterialTrait getTraitToolHead() {
        return traitToolHead;
    }

    public TinkerMaterial setTraitToolHead(@Nullable MaterialTrait traitToolHead) {
        this.traitToolHead = traitToolHead;
        return this;
    }

    @Nullable
    public MaterialTrait getTraitToolBinder() {
        return traitToolBinder;
    }

    public TinkerMaterial setTraitToolBinder(@Nullable MaterialTrait traitToolBinding) {
        this.traitToolBinder = traitToolBinding;
        return this;
    }

    @Nullable
    public MaterialTrait getTraitToolRod() {
        return traitToolRod;
    }

    public TinkerMaterial setTraitToolRod(@Nullable MaterialTrait traitToolRod) {
        this.traitToolRod = traitToolRod;
        return this;
    }

    @Nullable
    public MaterialTrait getTraitArmorPlates() {
        return traitArmorPlates;
    }

    public TinkerMaterial setTraitArmorPlates(@Nullable MaterialTrait traitArmorPlates) {
        this.traitArmorPlates = traitArmorPlates;
        return this;
    }

    @Nullable
    public MaterialTrait getTraitArmorGambeson() {
        return traitArmorGambeson;
    }

    public TinkerMaterial setTraitArmorGambeson(@Nullable MaterialTrait traitArmorGambeson) {
        this.traitArmorGambeson = traitArmorGambeson;
        return this;
    }

    @Nullable
    public MaterialTrait getTraitArmorLinks() {
        return traitArmorLinks;
    }

    public TinkerMaterial setTraitArmorLinks(@Nullable MaterialTrait traitArmorLinks) {
        this.traitArmorLinks = traitArmorLinks;
        return this;
    }

    @Nullable
    public String getFormNugget() {
        return formNugget;
    }

    public TinkerMaterial setFormNugget(@Nullable String formNugget) {
        this.formNugget = formNugget;
        return this;
    }

    @Nullable
    public String getFormIngot() {
        return formIngot;
    }

    public TinkerMaterial setFormIngot(@Nullable String formIngot) {
        this.formIngot = formIngot;
        return this;
    }

    @Nullable
    public String getFormBlock() {
        return formBlock;
    }

    public TinkerMaterial setFormBlock(@Nullable String formBlock) {
        this.formBlock = formBlock;
        return this;
    }

    @Nullable
    public String getFormOre() {
        return formOre;
    }

    public TinkerMaterial setFormOre(@Nullable String formOre) {
        this.formOre = formOre;
        return this;
    }

    @Nullable
    public String getFormGem() {
        return formGem;
    }

    public TinkerMaterial setFormGem(@Nullable String formGem) {
        this.formGem = formGem;
        return this;
    }

    @Nullable
    public String getFormDust() {
        return formDust;
    }

    public TinkerMaterial setFormDust(@Nullable String formDust) {
        this.formDust = formDust;
        return this;
    }

    @Nullable
    public String getFormBoots() {
        return formBoots;
    }

    public TinkerMaterial setFormBoots(@Nullable String formBoots) {
        this.formBoots = formBoots;
        return this;
    }

    @Nullable
    public String getFormLeggings() {
        return formLeggings;
    }

    public TinkerMaterial setFormLeggings(@Nullable String formLeggings) {
        this.formLeggings = formLeggings;
        return this;
    }

    @Nullable
    public String getFormChestplate() {
        return formChestplate;
    }

    public TinkerMaterial setFormChestplate(@Nullable String formChestplate) {
        this.formChestplate = formChestplate;
        return this;
    }

    @Nullable
    public String getFormHelmet() {
        return formHelmet;
    }

    public TinkerMaterial setFormHelmet(@Nullable String formHelmet) {
        this.formHelmet = formHelmet;
        return this;
    }

    public ChatColor getColor() {
        return ColorCompat.of(this.colorHex);
    }

    public SlimefunItemStack getLiquidItemStack(int amount) {
        return new SlimefunItemStack(liquid.getItemStack(), amount);
    }

    public String getId() {
        return this.id;
    }

    public String getLiquidTexture() {
        return this.liquidTexture;
    }

    public ItemStack getRepresentativeStack() {
        return this.representativeStack;
    }

    @Nullable
    public SlimefunItemStack[] getAlloyRecipe() {
        return alloyRecipe;
    }

    @Nullable
    public Liquid getCmLiquid() {
        return liquid;
    }

    @Nullable
    public Alloy getCmAlloy() {
        return alloy;
    }

    @Nonnull
    private SlimefunItemStack headStack(String name, String type, String skullTexture) {
        String titName = ThemeUtils.toTitleCase(name);
        SlimefunItemStack i = ThemeUtils.themedItemStack(
            "PART_HEAD_" + type + name,
            skullTexture,
            ThemeItemType.PART,
            getColor() + titName + ThemeUtils.ITEM_PART + " " + ThemeUtils.toTitleCase(type) + " Head",
            ThemeUtils.PASSIVE + "A tool head made of " + titName + "."
        );
        Pdc.setString(i, Keys.PART_MATERIAL.toString(), name);
        Pdc.setString(i, Keys.PART_CLASS.toString(), Ids.HEAD);
        Pdc.setString(i, Keys.PART_TYPE.toString(), type);
        return i;
    }

    @Nonnull
    private SlimefunItemStack bindingStack(String name) {
        String titName = ThemeUtils.toTitleCase(name);
        SlimefunItemStack i = ThemeUtils.themedItemStack(
            "PART_BINDING_" + name,
            SkullTextures.PART_BINDING,
            ThemeItemType.PART,
            getColor() + titName + ThemeUtils.ITEM_PART + " Binding",
            ThemeUtils.PASSIVE + "A binding made of " + titName + "."
        );

        // Write onto the stack itself so PDC survives SlimefunItemStack / Paper meta copies.
        Pdc.setString(i, Keys.PART_MATERIAL.toString(), name);
        Pdc.setString(i, Keys.PART_CLASS.toString(), Ids.BINDING);
        return i;
    }

    @Nonnull
    private SlimefunItemStack rodStack(String name) {
        String titName = ThemeUtils.toTitleCase(name);
        SlimefunItemStack i = ThemeUtils.themedItemStack(
            "PART_ROD_" + name,
            SkullTextures.PART_TOOL_ROD,
            ThemeItemType.PART,
            getColor() + titName + ThemeUtils.ITEM_PART + " Rod",
            ThemeUtils.PASSIVE + "A tool rod made of " + titName + "."
        );
        Pdc.setString(i, Keys.PART_MATERIAL.toString(), name);
        Pdc.setString(i, Keys.PART_CLASS.toString(), Ids.ROD);
        return i;
    }

    @Nonnull
    private SlimefunItemStack platesStack(String name, String type, String skullTexture) {
        String titName = ThemeUtils.toTitleCase(name);
        SlimefunItemStack i = ThemeUtils.themedItemStack(
            "PART_PLATES_" + type + name,
            skullTexture,
            ThemeItemType.PART,
            getColor() + titName + ThemeUtils.ITEM_PART + " " + ThemeUtils.toTitleCase(type) + " Plates",
            ThemeUtils.PASSIVE + "A set of armour plates made of " + titName + "."
        );
        Pdc.setString(i, Keys.PART_MATERIAL.toString(), name);
        Pdc.setString(i, Keys.PART_CLASS.toString(), Ids.PLATE);
        Pdc.setString(i, Keys.PART_TYPE.toString(), type);
        return i;
    }

    @Nonnull
    private SlimefunItemStack gambesonStack(String name) {
        String titName = ThemeUtils.toTitleCase(name);
        SlimefunItemStack i = ThemeUtils.themedItemStack(
            "PART_GAMBESON_" + name,
            SkullTextures.PART_GAMBESON,
            ThemeItemType.PART,
            getColor() + titName + ThemeUtils.ITEM_PART + " Gambeson",
            ThemeUtils.PASSIVE + "A gambeson made of " + titName + "."
        );

        Pdc.setString(i, Keys.PART_MATERIAL.toString(), name);
        Pdc.setString(i, Keys.PART_CLASS.toString(), Ids.GAMBESON);
        return i;
    }

    @Nonnull
    private SlimefunItemStack linksStack(String name) {
        String titName = ThemeUtils.toTitleCase(name);
        SlimefunItemStack i = ThemeUtils.themedItemStack(
            "PART_LINKS_" + name,
            SkullTextures.PART_LINKS,
            ThemeItemType.PART,
            getColor() + titName + ThemeUtils.ITEM_PART + " Mail Links",
            ThemeUtils.PASSIVE + "A set of mail links made of " + titName + "."
        );
        Pdc.setString(i, Keys.PART_MATERIAL.toString(), name);
        Pdc.setString(i, Keys.PART_CLASS.toString(), Ids.LINKS);
        return i;
    }

    @Nonnull
    private SlimefunItemStack repairStack(String name) {
        String titName = ThemeUtils.toTitleCase(name);
        SlimefunItemStack i = ThemeUtils.themedItemStack(
            "PART_REPAIR_KIT_" + name,
            MaterialCompat.safe(XMaterial.CHEST_MINECART),
            ThemeItemType.PART,
            getColor() + titName + ThemeUtils.ITEM_PART + " Repair Kit",
            ThemeUtils.PASSIVE + "A kit that is able to repair items",
            "made out of " + titName + "."
        );
        Pdc.setString(i, Keys.PART_MATERIAL.toString(), name);
        Pdc.setString(i, Keys.PART_CLASS.toString(), Ids.REPAIR);
        return i;
    }

    private ItemStack[] basicRecipe(ItemStack i, ItemStack i2) {
        return new ItemStack[]{
            null, null, null,
            i, null, i2,
            null, null, null
        };
    }

    private ItemStack[] bindingRecipe(ItemStack i) {
        return new ItemStack[]{
            i, null, i,
            null, i, null,
            i, null, i
        };
    }

    private ItemStack[] gambesonRecipe(ItemStack i) {
        return new ItemStack[]{
            null, i, i,
            i, null, i,
            i, i, null
        };
    }

    /**
     * Runs an event based on the type of event the listener is requesting and the tool part.
     * If an event does not exist, nothing happens.
     *
     * @param type   "The type of event that will be triggered. Different cmEventMap can fire based on the listener (tick event) raising
     * @param part   "The tool part to be tested against this material type"
     * @param friend "The EventFriend to be carried through the cmEventMap to the settle phase"
     */
    @ParametersAreNonnullByDefault
    public void runEvent(TraitEventType type, TraitPartType part, EventFriend friend) {
        switch (part) {
            case HEAD:
                if (this.traitToolHead != null) {
                    this.traitToolHead.run(type, friend);
                }
                break;
            case BINDER:
                if (this.traitToolBinder != null) {
                    this.traitToolBinder.run(type, friend);
                }
                break;
            case ROD:
                if (this.traitToolRod != null) {
                    this.traitToolRod.run(type, friend);
                }
                break;
            case PLATES:
                if (this.traitArmorPlates != null) {
                    this.traitArmorPlates.run(type, friend);
                }
                break;
            case GAMBESON:
                if (this.traitArmorGambeson != null) {
                    this.traitArmorGambeson.run(type, friend);
                }
                break;
            case LINKS:
                if (this.traitArmorLinks != null) {
                    this.traitArmorLinks.run(type, friend);
                }
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + part);
        }
    }
}



