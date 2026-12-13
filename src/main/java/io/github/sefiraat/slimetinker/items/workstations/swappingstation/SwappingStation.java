package io.github.sefiraat.slimetinker.items.workstations.swappingstation;

import com.google.common.base.Preconditions;
import io.github.mooy1.infinitylib.machines.MenuBlock;
import io.github.sefiraat.slimetinker.utils.GUIItems;
import io.github.sefiraat.slimetinker.utils.Ids;
import io.github.sefiraat.slimetinker.utils.ItemUtils;
import io.github.sefiraat.slimetinker.utils.Keys;
import io.github.sefiraat.slimetinker.utils.ThemeUtils;
import io.github.thebusybiscuit.slimefun5.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun5.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun5.api.recipes.RecipeType;
import io.github.thebusybiscuit.slimefun5.implementation.Slimefun;
import io.github.sefiraat.slimetinker.compat.Pdc;
import io.github.thebusybiscuit.slimefun5.utils.ChestMenuUtils;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenu;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenuPreset;
import org.bukkit.Location;
import io.github.thebusybiscuit.slimefun5.libraries.keys.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import javax.annotation.Nonnull;
import io.github.sefiraat.slimetinker.i18n.Messages;

public class SwappingStation extends MenuBlock {

    protected static final int CRAFT_BUTTON = 14;
    protected static final int OUTPUT_SLOT = 16;
    private static final int[] BACKGROUND_SLOTS = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 11, 13, 15, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26};
    private static final int INPUT_ITEM = 10;
    private static final int INPUT_PART = 12;

    public SwappingStation(ItemGroup itemGroup, SlimefunItemStack item, RecipeType recipeType, ItemStack[] recipe) {
        super(itemGroup, item, recipeType, recipe);
    }

    protected void craft(BlockMenu blockMenu, Player player) {
        ItemStack item = blockMenu.getItemInSlot(INPUT_ITEM);
        ItemStack part = blockMenu.getItemInSlot(INPUT_PART);

        if (item == null) {
            Messages.send(player, ThemeUtils.WARNING, "swapping.input-tool", "Input a tool into the first slot.");
            return;
        }

        if (item.getAmount() > 1) {
            Messages.send(player, ThemeUtils.WARNING, "modification.nope-nerd", "Nope - nerd");
            return;
        }

        if (part == null) {
            Messages.send(player, ThemeUtils.WARNING, "swapping.input-part", "Input a replacement part into the second slot.");
            return;
        }

        String partClass = ItemUtils.getPartClass(part);
        String partType = ItemUtils.getPartType(part);
        String partMaterial = ItemUtils.getPartMaterial(part);

        if (ItemUtils.isTool(item)) {
            if (partClass != null && ItemUtils.partIsTool(partClass)) {
                swapTool(blockMenu, player, item, partClass, partType, partMaterial);
            } else {
                Messages.send(player, ThemeUtils.WARNING, "swapping.part-not-swappable", "This part cannot be swapped onto this tool.");
            }
        } else if (ItemUtils.isArmour(item)) {
            if (partClass != null && ItemUtils.partIsArmour(partClass)) {
                swapArmour(blockMenu, player, item, partClass, partType, partMaterial);
            } else {
                Messages.send(player, ThemeUtils.WARNING, "swapping.part-not-swappable", "This part cannot be swapped onto this tool.");
            }
        } else {
            Messages.send(player, ThemeUtils.WARNING, "repair.not-tinkers-item", "The item in the first slot isn't a Tinker's item.");
        }
    }

    private void swapTool(BlockMenu blockMenu,
                          Player player,
                          ItemStack item,
                          String partClass,
                          String partType,
                          String partMaterial
    ) {
        // The part is a head part but the type is either null or not matching the tool (Axe head part for shovel etc.)
        if (partClass.equals(Ids.HEAD) && (partType != null && !partType.equals(ItemUtils.getToolTypeName(item)))) {
            Messages.send(player, ThemeUtils.WARNING, "swapping.head-not-swappable", "This head type cannot be swapped onto this tool.");
            return;
        }

        ItemStack newTool = item.clone();
        ItemMeta newToolMeta = newTool.getItemMeta();

        checkAndChangeExplosiveness(newTool, newToolMeta, partMaterial, partClass);

        switch (partClass) {
            case Ids.HEAD:
                Pdc.setString(newToolMeta, Keys.TOOL_INFO_HEAD_MATERIAL.toString(), partMaterial);
                break;
            case Ids.BINDING:
                Pdc.setString(newToolMeta, Keys.TOOL_INFO_BINDER_MATERIAL.toString(), partMaterial);
                break;
            case Ids.ROD:
                Pdc.setString(newToolMeta, Keys.TOOL_INFO_ROD_MATERIAL.toString(), partMaterial);
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + partClass);
        }

        newTool.setItemMeta(newToolMeta);

        ItemUtils.rebuildTinkerLore(newTool);
        ItemUtils.rebuildTinkerName(newTool);

        if (!blockMenu.fits(newTool, OUTPUT_SLOT)) {
            Messages.send(player, ThemeUtils.WARNING, "modification.clear-output", "Clear the output slot first");
            return;
        }
        blockMenu.pushItem(newTool, OUTPUT_SLOT);
        blockMenu.consumeItem(INPUT_ITEM);
        blockMenu.consumeItem(INPUT_PART);
    }

    private void swapArmour(BlockMenu blockMenu,
                            Player player,
                            ItemStack item,
                            String partClass,
                            String partType,
                            String partMaterial
    ) {
        // The part is a plate part but the type is either null or not matching the armour (Helm plates for boots etc..)
        if (partClass.equals(Ids.PLATE) && (partType != null && !partType.equals(ItemUtils.getArmourTypeName(item)))) {
            Messages.send(player, ThemeUtils.WARNING, "swapping.plate-not-swappable", "This plate type cannot be swapped onto this armour.");
            return;
        }

        ItemStack newArmour = item.clone();
        ItemMeta newArmourMeta = newArmour.getItemMeta();

        switch (partClass) {
            case Ids.PLATE:
                Pdc.setString(newArmourMeta, Keys.ARMOUR_INFO_PLATE_MATERIAL.toString(), partMaterial);
                break;
            case Ids.GAMBESON:
                Pdc.setString(newArmourMeta, Keys.ARMOUR_INFO_GAMBESON_MATERIAL.toString(), partMaterial);
                break;
            case Ids.LINKS:
                Pdc.setString(newArmourMeta, Keys.ARMOUR_INFO_LINKS_MATERIAL.toString(), partMaterial);
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + partClass);
        }

        newArmour.setItemMeta(newArmourMeta);

        ItemUtils.rebuildTinkerLore(newArmour);
        ItemUtils.rebuildTinkerName(newArmour);

        if (!blockMenu.fits(newArmour, OUTPUT_SLOT)) {
            Messages.send(player, ThemeUtils.WARNING, "modification.clear-output", "Clear the output slot first");
            return;
        }
        blockMenu.pushItem(newArmour, OUTPUT_SLOT);
        blockMenu.consumeItem(INPUT_ITEM);
        blockMenu.consumeItem(INPUT_PART);
    }

    private void checkAndChangeExplosiveness(ItemStack newTool, ItemMeta im, String partMaterial, String partClass) {
        Preconditions.checkNotNull(Slimefun.instance(), "Slimefun is null, that's... not great?");
        String sfIDKey = new NamespacedKey(Slimefun.instance(), "slimefun_item").toString();
        String sID = Pdc.getString(im, sfIDKey);

        if (sID == null) {
            // Not a Slimefun tool: guessing an id here would turn it into a non-existent item.
            return;
        }

        if (isExplosivePart(partMaterial, partClass) && !ItemUtils.isToolExplosive(newTool)) {
            // Part IS explosive but the tool is NOT - we need to make it explosive!
            sID = sID + "_EXP";
            Pdc.setString(im, sfIDKey, sID);
        } else if (!isExplosivePart(partMaterial, partClass) && ItemUtils.isToolExplosive(newTool)) {
            // Part is NOT explosive but the tool IS - strip the explosive variant.
            sID = sID.replace("_EXP", "");
            Pdc.setString(im, sfIDKey, sID);
        }
    }

    @Override
    protected void setup(BlockMenuPreset blockMenuPreset) {
        blockMenuPreset.drawBackground(ChestMenuUtils.getBackground(), BACKGROUND_SLOTS);
        blockMenuPreset.addItem(CRAFT_BUTTON, GUIItems.MENU_CRAFT_SWAP);
        blockMenuPreset.addMenuClickHandler(CRAFT_BUTTON, (player, i, itemStack, clickAction) -> false);
    }

    @Override
    protected int[] getInputSlots() {
        return new int[0];
    }

    @Override
    protected int[] getOutputSlots() {
        return new int[0];
    }

    @Override
    protected void onBreak(@Nonnull BlockBreakEvent event, @Nonnull BlockMenu blockMenu) {
        super.onBreak(event, blockMenu);
        Location location = blockMenu.getLocation();
        blockMenu.dropItems(location, INPUT_ITEM);
        blockMenu.dropItems(location, INPUT_PART);
        blockMenu.dropItems(location, OUTPUT_SLOT);
    }

    @Override
    protected void onNewInstance(@Nonnull BlockMenu blockMenu, @Nonnull Block b) {
        super.onNewInstance(blockMenu, b);
        blockMenu.addMenuClickHandler(CRAFT_BUTTON, (player, i, itemStack, clickAction) -> {
            craft(blockMenu, player);
            return false;
        });
    }

    private boolean isExplosivePart(String material, String part) {
        return (
            (material.equals(Ids.REINFORCED_ALLOY) && part.equals(Ids.HEAD)) ||
                (material.equals(Ids.HARDENED_METAL) && part.equals(Ids.ROD)) ||
                (material.equals(Ids.INFINITY_SINGULARITY) && part.equals(Ids.HEAD)) ||
                (material.equals(Ids.OSMIUM) && part.equals(Ids.HEAD))
        );
    }

}

