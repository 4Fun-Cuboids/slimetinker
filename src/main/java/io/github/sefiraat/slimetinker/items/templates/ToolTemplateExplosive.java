package io.github.sefiraat.slimetinker.items.templates;

import io.github.sefiraat.slimetinker.compat.Pdc;
import io.github.sefiraat.slimetinker.items.tinkermaterials.TinkerMaterialManager;
import io.github.sefiraat.slimetinker.utils.Experience;
import io.github.sefiraat.slimetinker.utils.Ids;
import io.github.sefiraat.slimetinker.utils.ItemUtils;
import io.github.sefiraat.slimetinker.utils.Keys;
import io.github.sefiraat.slimetinker.utils.MaterialCompat;
import io.github.sefiraat.slimetinker.utils.ThemeUtils;
import io.github.thebusybiscuit.slimefun5.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun5.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun5.api.recipes.RecipeType;
import io.github.thebusybiscuit.slimefun5.implementation.items.tools.ExplosiveTool;
import io.github.thebusybiscuit.slimefun5.libraries.xseries.XMaterial;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import javax.annotation.Nonnull;
import java.text.MessageFormat;

public class ToolTemplateExplosive extends ExplosiveTool {

    private final String toolType;

    public ToolTemplateExplosive(ItemGroup itemGroup, SlimefunItemStack item, RecipeType recipeType, ItemStack[] recipe) {
        this(itemGroup, item, recipeType, recipe, Ids.PICKAXE);
    }

    public ToolTemplateExplosive(
        ItemGroup itemGroup,
        SlimefunItemStack item,
        RecipeType recipeType,
        ItemStack[] recipe,
        String toolType
    ) {
        super(itemGroup, item, recipeType, recipe);
        this.toolType = toolType;
    }

    @Override
    @Nonnull
    public ItemStack getItem() {
        return getStack(new ToolDefinition(Ids.HEAD, toolType, Ids.IRON, Ids.STRING, Ids.IRON));
    }

    public static boolean isTool(ItemStack itemStack) {
        return itemStack.hasItemMeta()
            && Pdc.hasString(itemStack.getItemMeta(), Keys.TOOL_INFO_IS_TOOL.toString());
    }

    public String getName(ToolDefinition toolDefinition) {
        return MessageFormat.format(
            "{0}{1}-{2}{3}-{4}{5} {6}{7}",
            TinkerMaterialManager.getById(toolDefinition.getHeadMaterial()).getColor(),
            ThemeUtils.toTitleCase(toolDefinition.getHeadMaterial()),
            TinkerMaterialManager.getById(toolDefinition.getBinderMaterial()).getColor(),
            ThemeUtils.toTitleCase(toolDefinition.getBinderMaterial()),
            TinkerMaterialManager.getById(toolDefinition.getRodMaterial()).getColor(),
            ThemeUtils.toTitleCase(toolDefinition.getRodMaterial()),
            ChatColor.WHITE,
            ThemeUtils.toTitleCase(toolDefinition.getPartType())
        );
    }

    public Material getMaterial(ToolDefinition toolDefinition) {
        switch (toolDefinition.getPartType()) {
            case Ids.SHOVEL:
                return MaterialCompat.safe(XMaterial.STONE_SHOVEL);
            case Ids.PICKAXE:
                return MaterialCompat.safe(XMaterial.STONE_PICKAXE);
            case Ids.AXE:
                return MaterialCompat.safe(XMaterial.STONE_AXE);
            case Ids.HOE:
                return MaterialCompat.safe(XMaterial.STONE_HOE);
            case Ids.SWORD:
                return MaterialCompat.safe(XMaterial.STONE_SWORD);
            default:
                throw new IllegalStateException("Unexpected value: " + toolDefinition.getClassType());
        }
    }

    public ItemStack getStack(ToolDefinition toolDefinition) {
        ItemStack itemStack = super.getItem().clone();

        itemStack.setType(getMaterial(toolDefinition));
        ItemMeta im = itemStack.getItemMeta();
        assert im != null;
        Experience.setupExpNew(im);
        Pdc.setString(im, Keys.TOOL_INFO_IS_TOOL.toString(), "Y");
        Pdc.setString(im, Keys.TOOL_INFO_HEAD_TYPE.toString(), toolDefinition.getClassType());
        Pdc.setString(im, Keys.TOOL_INFO_TOOL_TYPE.toString(), toolDefinition.getPartType());
        Pdc.setString(im, Keys.TOOL_INFO_HEAD_MATERIAL.toString(), toolDefinition.getHeadMaterial());
        Pdc.setString(im, Keys.TOOL_INFO_BINDER_MATERIAL.toString(), toolDefinition.getBinderMaterial());
        Pdc.setString(im, Keys.TOOL_INFO_ROD_MATERIAL.toString(), toolDefinition.getRodMaterial());
        im.setDisplayName(getName(toolDefinition));
        itemStack.setItemMeta(im);
        ItemUtils.rebuildTinkerLore(itemStack);
        return itemStack;
    }

    @Override
    public boolean isDamageable() {
        return false;
    }
}
