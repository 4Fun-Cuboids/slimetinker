package io.github.sefiraat.slimetinker.items.templates;

import io.github.sefiraat.slimetinker.compat.Pdc;
import io.github.sefiraat.slimetinker.items.tinkermaterials.TinkerMaterial;
import io.github.sefiraat.slimetinker.items.tinkermaterials.TinkerMaterialManager;
import io.github.sefiraat.slimetinker.utils.Ids;
import io.github.sefiraat.slimetinker.utils.Keys;
import io.github.sefiraat.slimetinker.utils.MaterialCompat;
import io.github.sefiraat.slimetinker.utils.ThemeUtils;
import io.github.thebusybiscuit.slimefun5.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun5.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun5.api.recipes.RecipeType;
import io.github.thebusybiscuit.slimefun5.implementation.items.blocks.UnplaceableBlock;
import io.github.thebusybiscuit.slimefun5.libraries.xseries.XMaterial;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;

public class RepairkitTemplate extends UnplaceableBlock {

    private final String name;
    private String materialType;

    public RepairkitTemplate(
        ItemGroup itemGroup,
        SlimefunItemStack item,
        RecipeType recipeType,
        ItemStack[] recipe,
        String name
    ) {
        super(itemGroup, item, recipeType, recipe);
        this.name = name;
    }

    @Override
    @Nonnull
    public ItemStack getItem() {
        String mat = materialType != null ? materialType : Ids.IRON;
        ChatColor color = ChatColor.WHITE;
        TinkerMaterial tm = TinkerMaterialManager.getById(mat);
        if (tm != null) {
            color = tm.getColor();
        }
        return getStack(mat, Ids.REPAIR, color);
    }

    public static boolean isRepairKit(ItemStack itemStack) {
        ItemMeta im = itemStack.getItemMeta();
        String value = Pdc.getString(im, Keys.PART_CLASS.toString());
        return value != null && value.equals(Ids.REPAIR);
    }

    public String getName(String material) {
        return ThemeUtils.toTitleCase(material) + ThemeUtils.ITEM_PART + " " + name;
    }

    public List<String> getLore(String material, ChatColor color) {
        List<String> list = new ArrayList<>();
        list.add("");
        list.add(ThemeUtils.PASSIVE + "A repair kit. Used in the Repair Bench");
        list.add(ThemeUtils.PASSIVE + "to mend tools with a matching head-metal.");
        list.add("");
        list.add(ThemeUtils.CLICK_INFO + "Material : " + color + ThemeUtils.toTitleCase(material));
        return list;
    }

    public ItemStack getStack(String material, String partClass, ChatColor color) {
        ItemStack itemStack = super.getItem().clone();
        itemStack.setType(MaterialCompat.safe(XMaterial.CHEST_MINECART));
        ItemMeta im = itemStack.getItemMeta();
        im.setLore(getLore(material, color));
        im.setDisplayName(color + getName(material));
        itemStack.setItemMeta(im);
        Pdc.setString(itemStack, Keys.PART_MATERIAL.toString(), material);
        Pdc.setString(itemStack, Keys.PART_CLASS.toString(), partClass);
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
