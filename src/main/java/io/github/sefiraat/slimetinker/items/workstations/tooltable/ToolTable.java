package io.github.sefiraat.slimetinker.items.workstations.tooltable;

import io.github.mooy1.infinitylib.machines.TickingMenuBlock;
import io.github.sefiraat.slimetinker.items.Guide;
import io.github.sefiraat.slimetinker.items.templates.ToolDefinition;
import io.github.sefiraat.slimetinker.utils.GUIItems;
import io.github.sefiraat.slimetinker.utils.Ids;
import io.github.sefiraat.slimetinker.utils.ItemUtils;
import io.github.sefiraat.slimetinker.utils.Keys;
import io.github.sefiraat.slimetinker.utils.ThemeUtils;
import io.github.thebusybiscuit.slimefun5.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun5.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun5.api.recipes.RecipeType;
import io.github.sefiraat.slimetinker.compat.Pdc;
import io.github.thebusybiscuit.slimefun5.utils.ChestMenuUtils;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenu;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenuPreset;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Breedable;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import javax.annotation.Nonnull;

public class ToolTable extends TickingMenuBlock {

    protected static final int PREVIEW_SLOT = 38;
    protected static final int CRAFT_BUTTON = 40;
    protected static final int OUTPUT_SLOT = 42;
    private static final int[] BACKGROUND_SLOTS = {0, 8, 9, 17, 18, 26, 27, 31, 35, 36, 44, 45, 49, 53};
    private static final int[] BACKGROUND_INPUTS = {1, 3, 5, 7, 10, 12, 14, 16, 19, 20, 21, 22, 23, 24, 25};
    private static final int[] BACKGROUND_PREVIEW = {28, 29, 30, 37, 39, 46, 47, 48};
    private static final int[] BACKGROUND_OUTPUT = {32, 33, 34, 41, 43, 50, 51, 52};
    private static final int MARKER_ROD = 2;
    private static final int MARKER_BINDER = 4;
    private static final int MARKER_HEAD = 6;
    private static final int INPUT_ROD = 11;
    private static final int INPUT_BINDING = 13;
    private static final int INPUT_HEAD = 15;

    public ToolTable(ItemGroup itemGroup, SlimefunItemStack item, RecipeType recipeType, ItemStack[] recipe) {
        super(itemGroup, item, recipeType, recipe);
    }

    @Override
    protected void tick(@Nonnull Block block, @Nonnull BlockMenu blockMenu) {
        previewCraft(blockMenu);
    }

    protected void previewCraft(@Nonnull BlockMenu blockMenu) {
        if (blockMenu.hasViewer()) {
            ItemStack head = blockMenu.getItemInSlot(INPUT_HEAD);
            ItemStack binding = blockMenu.getItemInSlot(INPUT_BINDING);
            ItemStack rod = blockMenu.getItemInSlot(INPUT_ROD);
            if (head == null || binding == null || rod == null) { // Missing one or more items
                clearPreview(blockMenu);
                return;
            }
            if (!validateClass(head, Ids.HEAD) || !validateBinder(binding) || !validateClass(rod, Ids.ROD)) { // One or more items are not the correct part
                clearPreview(blockMenu);
                return;
            }

            // All items are valid, lets preview the item!
            blockMenu.replaceExistingItem(PREVIEW_SLOT, getTool(head, binding, rod));
        }
    }

    protected void clearPreview(BlockMenu blockMenu) {
        blockMenu.replaceExistingItem(PREVIEW_SLOT, GUIItems.MENU_PREVIEW);
    }

    protected ItemStack getTool(@Nonnull ItemStack head, @Nonnull ItemStack binding, @Nonnull ItemStack rod) {

        ItemMeta hm = head.getItemMeta();
        ItemMeta bm = binding.getItemMeta();
        ItemMeta rm = rod.getItemMeta();

        ItemStack tool;

        ToolDefinition toolDefinition = new ToolDefinition(
            Pdc.getString(hm, Keys.PART_CLASS.toString()),
            Pdc.getString(hm, Keys.PART_TYPE.toString()),
            Pdc.getString(hm, Keys.PART_MATERIAL.toString()),
            Pdc.getString(bm, Keys.PART_MATERIAL.toString()),
            Pdc.getString(rm, Keys.PART_MATERIAL.toString())
        );

        if (
            toolDefinition.getHeadMaterial().equals(Ids.REINFORCED_ALLOY) ||
                toolDefinition.getRodMaterial().equals(Ids.HARDENED_METAL) ||
                toolDefinition.getHeadMaterial().equals(Ids.INFINITY_SINGULARITY) ||
                toolDefinition.getHeadMaterial().equals(Ids.OSMIUM)
        ) { // Reinforced Head/Hard Rod tools are explosive
            switch (toolDefinition.getPartType()) {
                case Ids.SHOVEL:
                    tool = Guide.EXP_SHOVEL.getStack(toolDefinition);
                    break;
                case Ids.PICKAXE:
                    tool = Guide.EXP_PICKAXE.getStack(toolDefinition);
                    break;
                case Ids.AXE:
                    tool = Guide.EXP_AXE.getStack(toolDefinition);
                    break;
                case Ids.HOE:
                    tool = Guide.EXP_HOE.getStack(toolDefinition);
                    break;
                case Ids.SWORD:
                    tool = Guide.EXP_SWORD.getStack(toolDefinition);
                    break;
                default:
                    throw new IllegalStateException("Unexpected value: " + toolDefinition.getClassType());
            }
        } else {
            switch (toolDefinition.getPartType()) {
                case Ids.SHOVEL:
                    tool = Guide.SHOVEL.getStack(toolDefinition);
                    break;
                case Ids.PICKAXE:
                    tool = Guide.PICKAXE.getStack(toolDefinition);
                    break;
                case Ids.AXE:
                    tool = Guide.AXE.getStack(toolDefinition);
                    break;
                case Ids.HOE:
                    tool = Guide.HOE.getStack(toolDefinition);
                    break;
                case Ids.SWORD:
                    tool = Guide.SWORD.getStack(toolDefinition);
                    break;
                default:
                    throw new IllegalStateException("Unexpected value: " + toolDefinition.getClassType());
            }

        }

        return tool;
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    protected boolean validateClass(ItemStack itemStack, String classType) {
        if (itemStack == null || !itemStack.hasItemMeta()) { // No item
            return false;
        }
        String type = Pdc.getString(itemStack, Keys.PART_CLASS.toString());
        if (type == null) {
            type = Pdc.getString(itemStack.getItemMeta(), Keys.PART_CLASS.toString());
        }
        return classType.equals(type);
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    protected boolean validateBinder(ItemStack itemStack) {
        if (itemStack == null || !itemStack.hasItemMeta()) { // No item
            return false;
        }
        String partClass = Pdc.getString(itemStack, Keys.PART_CLASS.toString());
        if (partClass == null) {
            partClass = Pdc.getString(itemStack.getItemMeta(), Keys.PART_CLASS.toString());
        }
        if (Ids.BINDING.equals(partClass)) {
            return true;
        }
        String name = ItemUtils.getItemName(itemStack);
        if (name != null && name.startsWith("PART_BINDING_")) {
            return true;
        }
        String id = io.github.mooy1.infinitylib.common.StackUtils.getIdOrType(itemStack);
        return id != null && id.startsWith("PART_BINDING_");
    }

    /** Debug line for craft failures: SF id + PART_CLASS/PART_MATERIAL/PART_TYPE from PDC. */
    private static String describePart(ItemStack item) {
        if (item == null) {
            return "[empty]";
        }
        String id = io.github.mooy1.infinitylib.common.StackUtils.getIdOrType(item);
        String partClass = Pdc.getString(item, Keys.PART_CLASS.toString());
        String mat = Pdc.getString(item, Keys.PART_MATERIAL.toString());
        String type = Pdc.getString(item, Keys.PART_TYPE.toString());
        return "[id=" + id + " class=" + partClass + " mat=" + mat + " type=" + type + "]";
    }

    protected void craft(BlockMenu blockMenu, Player player) {

        ItemStack head = blockMenu.getItemInSlot(INPUT_HEAD);
        ItemStack binding = blockMenu.getItemInSlot(INPUT_BINDING);
        ItemStack rod = blockMenu.getItemInSlot(INPUT_ROD);

        if (head == null || binding == null || rod == null) { // Missing one or more items
            player.sendMessage(ThemeUtils.ERROR + "Not all items present");
            return;
        }
        boolean headOk = validateClass(head, Ids.HEAD);
        boolean bindOk = validateBinder(binding);
        boolean rodOk = validateClass(rod, Ids.ROD);
        if (!headOk || !bindOk || !rodOk) {
            player.sendMessage(ThemeUtils.WARNING + "One or more items are either not Tinker's parts or in the wrong slot?");
            player.sendMessage(ThemeUtils.WARNING + "Rod(left): " + (rodOk ? "OK" : "FAIL") + " " + describePart(rod));
            player.sendMessage(ThemeUtils.WARNING + "Bind(mid): " + (bindOk ? "OK" : "FAIL") + " " + describePart(binding));
            player.sendMessage(ThemeUtils.WARNING + "Head(right): " + (headOk ? "OK" : "FAIL") + " " + describePart(head));
            return;
        }

        ItemStack tool = getTool(head, binding, rod).clone();
        if (!blockMenu.fits(tool, OUTPUT_SLOT)) {
            player.sendMessage(ThemeUtils.WARNING + "Clear the output slot first");
            return;
        }
        blockMenu.pushItem(tool, OUTPUT_SLOT);
        blockMenu.getItemInSlot(INPUT_HEAD).setAmount(blockMenu.getItemInSlot(INPUT_HEAD).getAmount() - 1);
        blockMenu.getItemInSlot(INPUT_BINDING).setAmount(blockMenu.getItemInSlot(INPUT_BINDING).getAmount() - 1);
        blockMenu.getItemInSlot(INPUT_ROD).setAmount(blockMenu.getItemInSlot(INPUT_ROD).getAmount() - 1);
    }

    @Override
    protected void setup(BlockMenuPreset blockMenuPreset) {

        blockMenuPreset.drawBackground(ChestMenuUtils.getBackground(), BACKGROUND_SLOTS);
        blockMenuPreset.drawBackground(GUIItems.MENU_BACKGROUND_INPUT, BACKGROUND_INPUTS);
        blockMenuPreset.drawBackground(GUIItems.MENU_BACKGROUND_OUTPUT, BACKGROUND_OUTPUT);
        blockMenuPreset.drawBackground(GUIItems.MENU_BACKGROUND_PREVIEW, BACKGROUND_PREVIEW);

        blockMenuPreset.addItem(CRAFT_BUTTON, GUIItems.MENU_CRAFT_TOOL_TABLE);
        blockMenuPreset.addItem(MARKER_ROD, GUIItems.MENU_MARKER_ROD);
        blockMenuPreset.addItem(MARKER_BINDER, GUIItems.MENU_MARKER_BINDER);
        blockMenuPreset.addItem(MARKER_HEAD, GUIItems.MENU_MARKER_HEAD);
        blockMenuPreset.addItem(PREVIEW_SLOT, GUIItems.MENU_PREVIEW);

        blockMenuPreset.addMenuClickHandler(CRAFT_BUTTON, (player, i, itemStack, clickAction) -> false);
        blockMenuPreset.addMenuClickHandler(MARKER_ROD, (player, i, itemStack, clickAction) -> false);
        blockMenuPreset.addMenuClickHandler(MARKER_BINDER, (player, i, itemStack, clickAction) -> false);
        blockMenuPreset.addMenuClickHandler(MARKER_HEAD, (player, i, itemStack, clickAction) -> false);
        blockMenuPreset.addMenuClickHandler(PREVIEW_SLOT, (player, i, itemStack, clickAction) -> false);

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
    protected void onBreak(@Nonnull BlockBreakEvent e, @Nonnull BlockMenu menu) {
        super.onBreak(e, menu);
        Location location = menu.getLocation();
        menu.dropItems(location, INPUT_HEAD);
        menu.dropItems(location, INPUT_BINDING);
        menu.dropItems(location, INPUT_ROD);
        menu.dropItems(location, OUTPUT_SLOT);
    }

    @Override
    protected void onNewInstance(@Nonnull BlockMenu blockMenu, @Nonnull Block b) {
        super.onNewInstance(blockMenu, b);
        blockMenu.addMenuClickHandler(CRAFT_BUTTON, (player, i, itemStack, clickAction) -> {
            craft(blockMenu, player);
            return false;
        });
    }

}

