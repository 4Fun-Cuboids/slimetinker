package io.github.sefiraat.slimetinker.items.templates;

import io.github.sefiraat.slimetinker.compat.Pdc;
import io.github.sefiraat.slimetinker.items.tinkermaterials.TinkerMaterial;
import io.github.sefiraat.slimetinker.items.tinkermaterials.TinkerMaterialManager;
import io.github.sefiraat.slimetinker.utils.Ids;
import io.github.sefiraat.slimetinker.utils.Keys;
import io.github.sefiraat.slimetinker.utils.ThemeUtils;
import io.github.thebusybiscuit.slimefun5.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun5.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun5.api.recipes.RecipeType;
import io.github.thebusybiscuit.slimefun5.implementation.items.blocks.UnplaceableBlock;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class PartTemplate extends UnplaceableBlock {

    private final String name;
    @Nullable
    private final String partClass;
    @Nullable
    private final String partType;
    private String materialType;

    public PartTemplate(ItemGroup itemGroup, SlimefunItemStack item, RecipeType recipeType, ItemStack[] recipe, String name) {
        this(itemGroup, item, recipeType, recipe, name, null, null);
    }

    public PartTemplate(
        ItemGroup itemGroup,
        SlimefunItemStack item,
        RecipeType recipeType,
        ItemStack[] recipe,
        String name,
        @Nullable String partClass,
        @Nullable String partType
    ) {
        super(itemGroup, item, recipeType, recipe);
        this.name = name;
        this.partClass = partClass;
        this.partType = partType;
    }

    /**
     * /sf cheat and getById clones call this. Return a formed part (default IRON / STRING)
     * so cheat items work on Tool/Armour tables.
     */
    @Override
    @Nonnull
    public ItemStack getItem() {
        if (partClass == null) {
            return super.getItem();
        }
        String mat = resolveCheatMaterial();
        ChatColor color = ChatColor.WHITE;
        TinkerMaterial tm = TinkerMaterialManager.getById(mat);
        if (tm != null) {
            color = tm.getColor();
        }
        return getStack(mat, partClass, partType, color);
    }

    @Nonnull
    private String resolveCheatMaterial() {
        if (materialType != null) {
            return materialType;
        }
        if (Ids.BINDING.equals(partClass) || Ids.GAMBESON.equals(partClass)) {
            return Ids.STRING;
        }
        return Ids.IRON;
    }

    public String getName(String material) {
        return ThemeUtils.toTitleCase(material) + ThemeUtils.ITEM_PART + " " + name;
    }

    public List<String> getLore(String material, ChatColor color) {
        List<String> list = new ArrayList<>();
        list.add("");
        list.add(ThemeUtils.PASSIVE + "A tool part. Useless on it's own but can");
        list.add(ThemeUtils.PASSIVE + "be made into something greater at the");
        list.add(ThemeUtils.PASSIVE + "Tinker's table.");
        list.add("");
        list.add(ThemeUtils.CLICK_INFO + "Material : " + color + ThemeUtils.toTitleCase(material));
        return list;
    }

    public ItemStack getStack(String material, String partClass, @Nullable String partType, ChatColor color) {
        // super.getItem() = raw template (avoids recursion with overridden getItem()).
        ItemStack itemStack = super.getItem().clone();
        ItemMeta im = itemStack.getItemMeta();
        im.setLore(getLore(material, color));
        im.setDisplayName(color + getName(material));
        itemStack.setItemMeta(im);
        Pdc.setString(itemStack, Keys.PART_MATERIAL.toString(), material);
        Pdc.setString(itemStack, Keys.PART_CLASS.toString(), partClass);
        if (partType != null) {
            Pdc.setString(itemStack, Keys.PART_TYPE.toString(), partType);
        }
        return itemStack;
    }

    public String getName() {
        return name;
    }

    public String getMaterialType() {
        return materialType;
    }

    public void setMaterialType(String materialType) {
        this.materialType = materialType;
    }
}
