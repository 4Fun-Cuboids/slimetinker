package io.github.sefiraat.slimetinker.commands;

import io.github.mooy1.infinitylib.common.StackUtils;
import io.github.sefiraat.slimetinker.compat.Pdc;
import io.github.sefiraat.slimetinker.itemgroups.ItemGroups;
import io.github.sefiraat.slimetinker.items.Guide;
import io.github.sefiraat.slimetinker.items.Parts;
import io.github.sefiraat.slimetinker.items.templates.ArmourDefinition;
import io.github.sefiraat.slimetinker.items.templates.ArmourTemplate;
import io.github.sefiraat.slimetinker.items.templates.PartTemplate;
import io.github.sefiraat.slimetinker.items.templates.RepairkitTemplate;
import io.github.sefiraat.slimetinker.items.templates.ToolDefinition;
import io.github.sefiraat.slimetinker.items.templates.ToolTemplate;
import io.github.sefiraat.slimetinker.items.templates.ToolTemplateExplosive;
import io.github.sefiraat.slimetinker.items.tinkermaterials.TinkerMaterialManager;
import io.github.sefiraat.slimetinker.utils.Ids;
import io.github.sefiraat.slimetinker.utils.ItemUtils;
import io.github.sefiraat.slimetinker.utils.Keys;
import io.github.sefiraat.slimetinker.utils.MaterialCompat;
import io.github.sefiraat.slimetinker.utils.ThemeUtils;
import io.github.thebusybiscuit.slimefun5.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun5.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun5.libraries.dough.items.CustomItemStack;
import io.github.thebusybiscuit.slimefun5.libraries.xseries.XMaterial;
import io.github.thebusybiscuit.slimefun5.utils.ChestMenuUtils;
import me.mrCookieSlime.CSCoreLibPlugin.general.Inventory.ChestMenu;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Admin cheat browser similar to {@code /sf cheat}, but click always gives a
 * formed Tinker stack (PDC via template {@code getItem()}/{@code getStack()}).
 */
public final class CheatMenu {

    private static final int[] HEADER = {0, 1, 2, 3, 4, 5, 6, 7, 8};
    private static final int[] FOOTER = {45, 46, 47, 48, 49, 50, 51, 52, 53};
    private static final int[] CONTENT = {
        9, 10, 11, 12, 13, 14, 15, 16, 17,
        18, 19, 20, 21, 22, 23, 24, 25, 26,
        27, 28, 29, 30, 31, 32, 33, 34, 35,
        36, 37, 38, 39, 40, 41, 42, 43, 44
    };

    private static final int SLOT_BACK = 0;
    private static final int SLOT_PREV = 46;
    private static final int SLOT_INFO = 49;
    private static final int SLOT_NEXT = 52;

    private CheatMenu() {
    }

    public static void openMain(@Nonnull Player player) {
        ChestMenu menu = baseMenu("SlimeTinker Cheat");
        paintChrome(menu);

        menu.replaceExistingItem(SLOT_BACK, ChestMenuUtils.getBackground());
        menu.addMenuClickHandler(SLOT_BACK, (p, s, i, a) -> false);

        menu.replaceExistingItem(SLOT_INFO, CustomItemStack.create(
            MaterialCompat.safe(XMaterial.BOOK),
            ThemeUtils.CLICK_INFO + "SlimeTinker Cheat",
            ThemeUtils.PASSIVE + "Click categories to browse.",
            ThemeUtils.PASSIVE + "Click an item to receive a",
            ThemeUtils.PASSIVE + "formed stack with PDC tags.",
            "",
            ThemeUtils.PASSIVE + "Unlike /sf cheat — usable on tables."
        ));
        menu.addMenuClickHandler(SLOT_INFO, (p, s, i, a) -> false);

        // Row 2 — quick kits
        putCategory(menu, 10, MaterialCompat.safe(XMaterial.IRON_PICKAXE),
            ThemeUtils.MAIN + "Quick: Iron Pick",
            new String[]{String.valueOf(ThemeUtils.PASSIVE) + "Gives finished Iron-String-Iron pickaxe"},
            p -> giveFinishedTool(p, Ids.PICKAXE));
        putCategory(menu, 11, MaterialCompat.safe(XMaterial.IRON_SWORD),
            ThemeUtils.MAIN + "Quick: Iron Sword",
            new String[]{String.valueOf(ThemeUtils.PASSIVE) + "Gives finished Iron-String-Iron sword"},
            p -> giveFinishedTool(p, Ids.SWORD));
        putCategory(menu, 12, MaterialCompat.safe(XMaterial.IRON_CHESTPLATE),
            ThemeUtils.MAIN + "Quick: Iron Chest",
            new String[]{String.valueOf(ThemeUtils.PASSIVE) + "Gives finished Iron-String-Iron chestplate"},
            p -> giveFinishedArmour(p, Ids.CHESTPLATE));
        putCategory(menu, 13, MaterialCompat.safe(XMaterial.TRIPWIRE_HOOK),
            ThemeUtils.MAIN + "Quick: Pick Parts",
            new String[]{String.valueOf(ThemeUtils.PASSIVE) + "Head + Binding + Rod (Iron/String/Iron)"},
            p -> givePickParts(p));

        // Row 3 — finished templates (hidden SF items)
        putCategory(menu, 19, MaterialCompat.safe(XMaterial.DIAMOND_PICKAXE),
            ThemeUtils.MAIN + "Finished Tools",
            new String[]{String.valueOf(ThemeUtils.PASSIVE) + "Iron-String-Iron tools (all types)"},
            CheatMenu::openFinishedTools);
        putCategory(menu, 20, MaterialCompat.safe(XMaterial.DIAMOND_CHESTPLATE),
            ThemeUtils.MAIN + "Finished Armour",
            new String[]{String.valueOf(ThemeUtils.PASSIVE) + "Iron-String-Iron armour set"},
            CheatMenu::openFinishedArmour);

        // Row 4 — SF item groups (formed getItem on click)
        putGroup(menu, player, 28, ItemGroups.PART_DICT, "Part Dictionary");
        putGroup(menu, player, 29, ItemGroups.CASTS, "Casts");
        putGroup(menu, player, 30, ItemGroups.WORKSTATIONS, "Workstations");
        putGroup(menu, player, 31, ItemGroups.MATERIALS, "Materials");
        putGroup(menu, player, 32, ItemGroups.MODIFICATIONS, "Mods");
        putGroup(menu, player, 33, ItemGroups.MOLTEN_METALS, "Molten");
        putGroup(menu, player, 34, ItemGroups.ALLOYS, "Alloys");

        menu.open(player);
    }

    private static void openFinishedTools(@Nonnull Player player) {
        List<SlimefunItem> items = Arrays.asList(
            Guide.PICKAXE, Guide.SHOVEL, Guide.AXE, Guide.HOE, Guide.SWORD,
            Guide.EXP_PICKAXE, Guide.EXP_SHOVEL, Guide.EXP_AXE, Guide.EXP_HOE, Guide.EXP_SWORD
        );
        openItemPage(player, "Finished Tools", items, 1, true);
    }

    private static void openFinishedArmour(@Nonnull Player player) {
        List<SlimefunItem> items = Arrays.asList(Guide.HELM, Guide.CHEST, Guide.LEG, Guide.BOOT);
        openItemPage(player, "Finished Armour", items, 1, true);
    }

    private static void openGroup(@Nonnull Player player, @Nonnull ItemGroup group, @Nonnull String title, int page) {
        List<SlimefunItem> items = new ArrayList<>();
        for (SlimefunItem item : group.getItems()) {
            if (item != null && !item.isDisabled()) {
                items.add(item);
            }
        }
        openItemPage(player, title, items, page, false);
    }

    private static void openItemPage(
        @Nonnull Player player,
        @Nonnull String title,
        @Nonnull List<SlimefunItem> items,
        int page,
        boolean backToMainOnly
    ) {
        int pageSize = CONTENT.length;
        int pages = Math.max(1, (items.size() + pageSize - 1) / pageSize);
        int safePage = Math.min(Math.max(1, page), pages);

        ChestMenu menu = baseMenu(title + " (" + safePage + "/" + pages + ")");
        paintChrome(menu);

        menu.replaceExistingItem(SLOT_BACK, ChestMenuUtils.getBackButton(player, "Back to cheat menu"));
        menu.addMenuClickHandler(SLOT_BACK, (p, s, i, a) -> {
            openMain(p);
            return false;
        });

        menu.replaceExistingItem(SLOT_PREV, ChestMenuUtils.getPreviousButton(player, safePage, pages));
        menu.addMenuClickHandler(SLOT_PREV, (p, s, i, a) -> {
            if (safePage > 1) {
                openItemPage(p, title, items, safePage - 1, backToMainOnly);
            }
            return false;
        });

        menu.replaceExistingItem(SLOT_NEXT, ChestMenuUtils.getNextButton(player, safePage, pages));
        menu.addMenuClickHandler(SLOT_NEXT, (p, s, i, a) -> {
            if (safePage < pages) {
                openItemPage(p, title, items, safePage + 1, backToMainOnly);
            }
            return false;
        });

        menu.replaceExistingItem(SLOT_INFO, CustomItemStack.create(
            MaterialCompat.safe(XMaterial.PAPER),
            ThemeUtils.CLICK_INFO + title,
            ThemeUtils.PASSIVE + String.valueOf(items.size()) + " items · page " + safePage + "/" + pages,
            ThemeUtils.PASSIVE + "Left-click: take 1 formed stack"
        ));
        menu.addMenuClickHandler(SLOT_INFO, (p, s, i, a) -> false);

        int start = (safePage - 1) * pageSize;
        for (int i = 0; i < pageSize; i++) {
            int slot = CONTENT[i];
            int index = start + i;
            if (index >= items.size()) {
                menu.replaceExistingItem(slot, null);
                menu.addMenuClickHandler(slot, (p, s, it, a) -> false);
                continue;
            }
            SlimefunItem sf = items.get(index);
            ItemStack display = displayStack(sf);
            menu.replaceExistingItem(slot, display);
            menu.addMenuClickHandler(slot, (p, s, it, a) -> {
                giveFormed(p, sf);
                return false;
            });
        }

        menu.open(player);
    }

    private static void giveFormed(@Nonnull Player player, @Nonnull SlimefunItem sf) {
        ItemStack stack = formedStack(sf);
        if (stack == null || stack.getType().isAir()) {
            player.sendMessage(ThemeUtils.ERROR + "Could not build " + sf.getId());
            return;
        }
        player.getInventory().addItem(stack);
        player.sendMessage(ThemeUtils.SUCCESS + "+ " + sf.getId());
    }

    @Nonnull
    private static ItemStack displayStack(@Nonnull SlimefunItem sf) {
        ItemStack base = formedStack(sf);
        if (base == null) {
            base = sf.getItem() != null ? sf.getItem().clone() : new ItemStack(MaterialCompat.safe(XMaterial.BARRIER));
        } else {
            base = base.clone();
        }
        ItemMeta meta = base.getItemMeta();
        if (meta != null) {
            List<String> lore = meta.hasLore() && meta.getLore() != null
                ? new ArrayList<>(meta.getLore())
                : new ArrayList<>();
            lore.add("");
            lore.add(ThemeUtils.CLICK_INFO + "Click to take · " + sf.getId());
            meta.setLore(lore);
            base.setItemMeta(meta);
        }
        return base;
    }

    @Nullable
    static ItemStack formedStack(@Nonnull SlimefunItem sf) {
        ItemStack raw = sf.getItem();
        if (raw == null) {
            return null;
        }
        if (sf instanceof PartTemplate
            || sf instanceof ToolTemplate
            || sf instanceof ToolTemplateExplosive
            || sf instanceof ArmourTemplate
            || sf instanceof RepairkitTemplate) {
            return raw;
        }
        return raw.clone();
    }

    private static void giveFinishedTool(@Nonnull Player player, @Nonnull String toolType) {
        ToolDefinition def = new ToolDefinition(Ids.HEAD, toolType, Ids.IRON, Ids.STRING, Ids.IRON);
        boolean explosive = ItemUtils.isToolExplosive(Ids.IRON, Ids.IRON);
        ItemStack stack;
        switch (toolType) {
            case Ids.PICKAXE:
                stack = explosive ? Guide.EXP_PICKAXE.getStack(def) : Guide.PICKAXE.getStack(def);
                break;
            case Ids.SHOVEL:
                stack = explosive ? Guide.EXP_SHOVEL.getStack(def) : Guide.SHOVEL.getStack(def);
                break;
            case Ids.AXE:
                stack = explosive ? Guide.EXP_AXE.getStack(def) : Guide.AXE.getStack(def);
                break;
            case Ids.HOE:
                stack = explosive ? Guide.EXP_HOE.getStack(def) : Guide.HOE.getStack(def);
                break;
            case Ids.SWORD:
                stack = explosive ? Guide.EXP_SWORD.getStack(def) : Guide.SWORD.getStack(def);
                break;
            default:
                player.sendMessage(ThemeUtils.ERROR + "Unknown tool type.");
                return;
        }
        player.getInventory().addItem(stack);
        player.sendMessage(ThemeUtils.SUCCESS + "Gave Iron-String-Iron " + toolType);
    }

    private static void giveFinishedArmour(@Nonnull Player player, @Nonnull String armourType) {
        ArmourDefinition def = new ArmourDefinition(Ids.PLATE, armourType, Ids.IRON, Ids.STRING, Ids.IRON);
        ItemStack stack;
        switch (armourType) {
            case Ids.HELMET:
                stack = Guide.HELM.getStack(def);
                break;
            case Ids.CHESTPLATE:
                stack = Guide.CHEST.getStack(def);
                break;
            case Ids.LEGGINGS:
                stack = Guide.LEG.getStack(def);
                break;
            case Ids.BOOTS:
                stack = Guide.BOOT.getStack(def);
                break;
            default:
                player.sendMessage(ThemeUtils.ERROR + "Unknown armour type.");
                return;
        }
        player.getInventory().addItem(stack);
        player.sendMessage(ThemeUtils.SUCCESS + "Gave Iron-String-Iron " + armourType);
    }

    private static void givePickParts(@Nonnull Player player) {
        ChatColor iron = TinkerMaterialManager.getById(Ids.IRON).getColor();
        ChatColor string = TinkerMaterialManager.getById(Ids.STRING).getColor();
        ItemStack head = Parts.PICKAXE_HEAD.getStack(Ids.IRON, Ids.HEAD, Ids.PICKAXE, iron);
        ItemStack bind = StackUtils.itemById("PART_BINDING_STRING");
        if (bind != null) {
            Pdc.setString(bind, Keys.PART_MATERIAL.toString(), Ids.STRING);
            Pdc.setString(bind, Keys.PART_CLASS.toString(), Ids.BINDING);
        } else {
            bind = Parts.TOOL_ROD.getStack(Ids.STRING, Ids.BINDING, null, string);
        }
        ItemStack rod = Parts.TOOL_ROD.getStack(Ids.IRON, Ids.ROD, null, iron);
        player.getInventory().addItem(head, bind, rod);
        player.sendMessage(ThemeUtils.SUCCESS + "Gave pick parts (Iron / String / Iron)");
        player.sendMessage(ThemeUtils.PASSIVE + "Tool Table order: rod | binding | head");
    }

    private static void putGroup(
        @Nonnull ChestMenu menu,
        @Nonnull Player viewer,
        int slot,
        @Nonnull ItemGroup group,
        @Nonnull String label
    ) {
        ItemStack icon = group.getItem(viewer);
        if (icon == null) {
            icon = new ItemStack(MaterialCompat.safe(XMaterial.CHEST));
        } else {
            icon = icon.clone();
        }
        ItemMeta meta = icon.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ThemeUtils.MAIN + label);
            meta.setLore(Arrays.asList(
                ThemeUtils.PASSIVE + "Browse " + String.valueOf(group.getItems().size()) + " items",
                ThemeUtils.CLICK_INFO + "Click to open"
            ));
            icon.setItemMeta(meta);
        }
        final String title = label;
        menu.replaceExistingItem(slot, icon);
        menu.addMenuClickHandler(slot, (p, s, i, a) -> {
            openGroup(p, group, title, 1);
            return false;
        });
    }

    private interface PlayerAction {
        void run(Player player);
    }

    private static void putCategory(
        @Nonnull ChestMenu menu,
        int slot,
        @Nonnull Material material,
        @Nonnull String name,
        @Nonnull String[] lore,
        @Nonnull PlayerAction action
    ) {
        List<String> loreList = new ArrayList<>(Arrays.asList(lore));
        loreList.add(ThemeUtils.CLICK_INFO + "Click");
        ItemStack icon = CustomItemStack.create(material, name, loreList.toArray(new String[0]));
        menu.replaceExistingItem(slot, icon);
        menu.addMenuClickHandler(slot, (p, s, i, a) -> {
            action.run(p);
            return false;
        });
    }

    @Nonnull
    private static ChestMenu baseMenu(@Nonnull String title) {
        ChestMenu menu = new ChestMenu(ThemeUtils.MAIN + title);
        menu.setEmptySlotsClickable(false);
        menu.setPlayerInventoryClickable(false);
        return menu;
    }

    private static void paintChrome(@Nonnull ChestMenu menu) {
        for (int slot : HEADER) {
            menu.addItem(slot, ChestMenuUtils.getBackground(), (p, s, i, a) -> false);
        }
        for (int slot : FOOTER) {
            menu.addItem(slot, ChestMenuUtils.getBackground(), (p, s, i, a) -> false);
        }
        for (int slot : CONTENT) {
            menu.addItem(slot, null, (p, s, i, a) -> false);
        }
    }
}
