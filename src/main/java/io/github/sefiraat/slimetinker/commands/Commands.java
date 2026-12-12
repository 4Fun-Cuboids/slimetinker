package io.github.sefiraat.slimetinker.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Description;
import co.aikar.commands.annotation.Optional;
import co.aikar.commands.annotation.Subcommand;
import io.github.mooy1.infinitylib.common.StackUtils;
import io.github.sefiraat.slimetinker.compat.Pdc;
import io.github.sefiraat.slimetinker.items.Guide;
import io.github.sefiraat.slimetinker.items.Parts;
import io.github.sefiraat.slimetinker.items.templates.ArmourDefinition;
import io.github.sefiraat.slimetinker.items.templates.ArmourTemplate;
import io.github.sefiraat.slimetinker.items.templates.PartTemplate;
import io.github.sefiraat.slimetinker.items.templates.RepairkitTemplate;
import io.github.sefiraat.slimetinker.items.templates.ToolDefinition;
import io.github.sefiraat.slimetinker.items.templates.ToolTemplate;
import io.github.sefiraat.slimetinker.items.templates.ToolTemplateExplosive;
import io.github.sefiraat.slimetinker.items.tinkermaterials.TinkerMaterial;
import io.github.sefiraat.slimetinker.items.tinkermaterials.TinkerMaterialManager;
import io.github.sefiraat.slimetinker.utils.Experience;
import io.github.sefiraat.slimetinker.utils.Ids;
import io.github.sefiraat.slimetinker.utils.ItemUtils;
import io.github.sefiraat.slimetinker.utils.Keys;
import io.github.sefiraat.slimetinker.utils.ThemeUtils;
import io.github.thebusybiscuit.slimefun5.api.items.SlimefunItem;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

@CommandAlias("SlimeTinker|st|tinker")
public class Commands extends BaseCommand {

    @Default
    public void onDefault(CommandSender sender) {
        if (sender instanceof Player) {
            sender.sendMessage(ThemeUtils.ERROR + "Please provide a valid subcommand.");
            sender.sendMessage(ThemeUtils.PASSIVE + "/st cheat  — GUI (like /sf cheat, but with PDC)");
            sender.sendMessage(ThemeUtils.PASSIVE + "/st cheat <id> [amount]");
            sender.sendMessage(ThemeUtils.PASSIVE + "/st cheat tool|parts|armour …");
            sender.sendMessage(ThemeUtils.PASSIVE + "/st inspect");
        }
    }

    /**
     * Replacement for /sf cheat for Tinker items. SF cheat clones the raw template
     * SlimefunItemStack (no PDC); this always goes through template getItem()/getStack().
     */
    @Subcommand("Cheat")
    @CommandPermission("SlimeTinker.Admin")
    @Description("Open cheat GUI or give a usable SlimeTinker item with PDC")
    public class Cheat extends BaseCommand {

        @Default
        @CommandCompletion("@TINKER_ITEM_IDS")
        @Description("Open GUI, or give by Slimefun id when provided")
        public void openOrGive(CommandSender sender, @Optional String id, @Optional Integer amount) {
            if (!(sender instanceof Player)) {
                sender.sendMessage(ThemeUtils.ERROR + "This can only be done as a player.");
                return;
            }
            Player p = (Player) sender;
            if (id == null || id.isEmpty()) {
                CheatMenu.openMain(p);
                return;
            }
            int qty = amount == null ? 1 : Math.max(1, Math.min(64, amount));
            SlimefunItem sf = SlimefunItem.getById(id.toUpperCase());
            if (sf == null) {
                p.sendMessage(ThemeUtils.ERROR + "Unknown Slimefun id: " + id);
                p.sendMessage(ThemeUtils.PASSIVE + "Or use /st cheat with no args for the GUI.");
                return;
            }
            ItemStack stack = CheatMenu.formedStack(sf);
            if (stack == null || stack.getType().isAir()) {
                p.sendMessage(ThemeUtils.ERROR + "Could not build a stack for " + sf.getId());
                return;
            }
            stack.setAmount(qty);
            p.getInventory().addItem(stack);
            p.sendMessage(ThemeUtils.SUCCESS + "Gave " + qty + "x " + sf.getId()
                + " (formed" + (isTinkerFormable(sf) ? " + PDC" : "") + ")");
        }

        @Subcommand("Tool")
        @CommandCompletion("@ITEM_CLASS_TOOL @PART_MATERIALS_HEAD @PART_MATERIALS_BINDER @PART_MATERIALS_ROD")
        @Description("Finished tool — defaults Iron-String-Iron when materials omitted")
        public void tool(
            CommandSender sender,
            String type,
            @Optional String headMat,
            @Optional String binderMat,
            @Optional String rodMat
        ) {
            String head = headMat != null ? headMat : Ids.IRON;
            String binder = binderMat != null ? binderMat : Ids.STRING;
            String rod = rodMat != null ? rodMat : Ids.IRON;
            // Reuse GenerateItem.tool path via Commands outer helpers.
            Commands.this.giveTool(sender, type, head, binder, rod);
        }

        @Subcommand("Parts")
        @CommandCompletion("@ITEM_CLASS_TOOL @PART_MATERIALS_HEAD @PART_MATERIALS_BINDER @PART_MATERIALS_ROD")
        @Description("Head + binding + rod with PDC — defaults Iron / String / Iron")
        public void parts(
            CommandSender sender,
            String type,
            @Optional String headMat,
            @Optional String binderMat,
            @Optional String rodMat
        ) {
            String head = headMat != null ? headMat : Ids.IRON;
            String binder = binderMat != null ? binderMat : Ids.STRING;
            String rod = rodMat != null ? rodMat : Ids.IRON;
            Commands.this.giveParts(sender, type, head, binder, rod);
        }

        @Subcommand("Armour")
        @CommandCompletion("@ITEM_CLASS_ARMOUR @PART_MATERIALS_PLATE @PART_MATERIALS_GAMBESON @PART_MATERIALS_LINKS")
        @Description("Finished armour — defaults Iron-String-Iron when materials omitted")
        public void armour(
            CommandSender sender,
            String type,
            @Optional String plateMat,
            @Optional String gambesonMat,
            @Optional String linksMat
        ) {
            String plate = plateMat != null ? plateMat : Ids.IRON;
            String gambeson = gambesonMat != null ? gambesonMat : Ids.STRING;
            String links = linksMat != null ? linksMat : Ids.IRON;
            Commands.this.giveArmour(sender, type, plate, gambeson, links);
        }
    }

    @Subcommand("AddExp")
    @CommandPermission("SlimeTinker.Admin")
    @CommandCompletion("<amount>")
    @Description("Adds EXP to the held item")
    public void addExp(CommandSender sender, int amount) {
        if (sender instanceof Player) {
            Player p = (Player) sender;
            ItemStack i = p.getInventory().getItemInHand();
            if (ItemUtils.isTool(i) || ItemUtils.isArmour(i)) {
                Experience.addExp(i, amount, p, false);
            }
        } else {
            sender.sendMessage(ThemeUtils.ERROR + "This can only be done as a player.");
        }
    }

    @Subcommand("Inspect")
    @CommandPermission("SlimeTinker.Admin")
    @Description("Dumps SF id + PDC tags of the held item (debug craft/parts/tools)")
    public void inspect(CommandSender sender) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ThemeUtils.ERROR + "This can only be done as a player.");
            return;
        }
        Player p = (Player) sender;
        ItemStack i = p.getInventory().getItemInMainHand();
        if (i == null || i.getType().isAir()) {
            p.sendMessage(ThemeUtils.ERROR + "Hold a part/tool in your main hand.");
            return;
        }
        try {
            p.sendMessage(ThemeUtils.NOTICE + "type=" + i.getType() + " sf=" + StackUtils.getIdOrType(i)
                + " tool=" + ItemUtils.isTool(i) + " armour=" + ItemUtils.isArmour(i));
            p.sendMessage(ThemeUtils.NOTICE + "PART_CLASS=" + Pdc.getString(i, Keys.PART_CLASS.toString())
                + " PART_MATERIAL=" + Pdc.getString(i, Keys.PART_MATERIAL.toString())
                + " PART_TYPE=" + Pdc.getString(i, Keys.PART_TYPE.toString()));
            // Finished tools/armour use TOOL_*/ARMOUR_* keys, not PART_*.
            ItemMeta meta = i.getItemMeta();
            if (meta != null) {
                p.sendMessage(ThemeUtils.NOTICE + "TOOL head=" + ItemUtils.getToolHeadMaterial(meta)
                    + " bind=" + ItemUtils.getToolBindingMaterial(meta)
                    + " rod=" + ItemUtils.getToolRodMaterial(meta)
                    + " type=" + ItemUtils.getToolTypeName(meta));
                p.sendMessage(ThemeUtils.NOTICE + "ARMOUR plate=" + ItemUtils.getArmourPlateMaterial(meta)
                    + " gambeson=" + ItemUtils.getArmourGambesonMaterial(meta)
                    + " links=" + ItemUtils.getArmourLinksMaterial(meta)
                    + " type=" + ItemUtils.getArmourTypeName(meta));
                PersistentDataContainer pdc = meta.getPersistentDataContainer();
                StringBuilder keys = new StringBuilder();
                for (org.bukkit.NamespacedKey key : pdc.getKeys()) {
                    if (keys.length() > 0) {
                        keys.append(", ");
                    }
                    keys.append(key).append('=').append(safePdcValue(pdc, key));
                }
                String dump = keys.length() == 0 ? "(none)" : keys.toString();
                // Chat has a soft length limit — split long dumps.
                int max = 200;
                for (int start = 0; start < dump.length(); start += max) {
                    int end = Math.min(start + max, dump.length());
                    p.sendMessage(ThemeUtils.NOTICE + (start == 0 ? "PDC: " : "PDC… ") + dump.substring(start, end));
                }
            }
        } catch (Throwable t) {
            p.sendMessage(ThemeUtils.ERROR + "Inspect failed: " + t.getClass().getSimpleName() + ": " + t.getMessage());
        }
    }

    /** Reads a PDC value without throwing when the stored type is not STRING. */
    private static String safePdcValue(PersistentDataContainer pdc, org.bukkit.NamespacedKey key) {
        try {
            if (pdc.has(key, PersistentDataType.STRING)) {
                return String.valueOf(pdc.get(key, PersistentDataType.STRING));
            }
            if (pdc.has(key, PersistentDataType.INTEGER)) {
                return String.valueOf(pdc.get(key, PersistentDataType.INTEGER));
            }
            if (pdc.has(key, PersistentDataType.LONG)) {
                return String.valueOf(pdc.get(key, PersistentDataType.LONG));
            }
            if (pdc.has(key, PersistentDataType.DOUBLE)) {
                return String.valueOf(pdc.get(key, PersistentDataType.DOUBLE));
            }
            if (pdc.has(key, PersistentDataType.BYTE)) {
                return String.valueOf(pdc.get(key, PersistentDataType.BYTE));
            }
            if (pdc.has(key, PersistentDataType.FLOAT)) {
                return String.valueOf(pdc.get(key, PersistentDataType.FLOAT));
            }
            return "?";
        } catch (Throwable t) {
            return "err:" + t.getClass().getSimpleName();
        }
    }

    @Subcommand("GiveParts")
    @CommandPermission("SlimeTinker.Admin")
    @CommandCompletion("@ITEM_CLASS_TOOL @PART_MATERIALS_HEAD @PART_MATERIALS_BINDER @PART_MATERIALS_ROD")
    @Description("Gives a head + binding + rod with real PDC tags (for Tool Table testing)")
    public void giveParts(CommandSender sender, String type, String headMat, String binderMat, String rodMat) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ThemeUtils.ERROR + "This can only be done as a player.");
            return;
        }
        Player p = (Player) sender;
        String toolType = normalizeToolType(type);
        if (toolType == null) {
            p.sendMessage(ThemeUtils.ERROR + "Unknown tool type. Use PICK, SHOVEL, AXE, HOE or SWORD.");
            return;
        }

        TinkerMaterial headCm = TinkerMaterialManager.getById(headMat.toUpperCase());
        TinkerMaterial binderCm = TinkerMaterialManager.getById(binderMat.toUpperCase());
        TinkerMaterial rodCm = TinkerMaterialManager.getById(rodMat.toUpperCase());
        if (headCm == null || binderCm == null || rodCm == null) {
            p.sendMessage(ThemeUtils.ERROR + "Unknown material id. Example: IRON STRING IRON");
            return;
        }

        ItemStack head = headPart(toolType, headCm);
        ItemStack binding = bindingPart(binderCm);
        ItemStack rod = Parts.TOOL_ROD.getStack(rodCm.getId(), Ids.ROD, null, rodCm.getColor());

        if (head == null || binding == null || rod == null) {
            p.sendMessage(ThemeUtils.ERROR + "Could not build one of the parts for those materials.");
            return;
        }

        p.getInventory().addItem(head, binding, rod);
        p.sendMessage(ThemeUtils.SUCCESS + "Gave parts: " + toolType + " head=" + headCm.getId()
            + " binder=" + binderCm.getId() + " rod=" + rodCm.getId());
        p.sendMessage(ThemeUtils.PASSIVE + "Tool Table order: rod | binding | head");
    }

    @Subcommand("GenerateItem")
    @CommandPermission("SlimeTinker.Admin")
    @Description("Creates a finished SlimeTinker tool or armour piece")
    public class GenerateItem extends BaseCommand {

        @Subcommand("Armour")
        @CommandCompletion("@ITEM_CLASS_ARMOUR @PART_MATERIALS_PLATE @PART_MATERIALS_GAMBESON @PART_MATERIALS_LINKS")
        @Description("Creates a new SlimeTinker armour piece with the given materials")
        public void armour(CommandSender sender, String type, String plateMat, String gambesonMat, String linksMat) {
            giveArmour(sender, type, plateMat, gambesonMat, linksMat);
        }

        @Subcommand("Tool")
        @CommandCompletion("@ITEM_CLASS_TOOL @PART_MATERIALS_HEAD @PART_MATERIALS_BINDER @PART_MATERIALS_ROD")
        @Description("Creates a finished SlimeTinker tool with the given materials")
        public void tool(CommandSender sender, String type, String headMat, String binderMat, String rodMat) {
            giveTool(sender, type, headMat, binderMat, rodMat);
        }
    }

    void giveTool(CommandSender sender, String type, String headMat, String binderMat, String rodMat) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ThemeUtils.ERROR + "This can only be done as a player.");
            return;
        }
        Player p = (Player) sender;
        String toolType = normalizeToolType(type);
        if (toolType == null) {
            p.sendMessage(ThemeUtils.ERROR + "Unknown tool type. Use PICK, SHOVEL, AXE, HOE or SWORD.");
            return;
        }

        String head = headMat.toUpperCase();
        String binder = binderMat.toUpperCase();
        String rod = rodMat.toUpperCase();
        if (TinkerMaterialManager.getById(head) == null
            || TinkerMaterialManager.getById(binder) == null
            || TinkerMaterialManager.getById(rod) == null) {
            p.sendMessage(ThemeUtils.ERROR + "Unknown material id. Example: IRON STRING IRON");
            return;
        }
        ToolDefinition tool = new ToolDefinition(Ids.HEAD, toolType, head, binder, rod);
        boolean explosive = ItemUtils.isToolExplosive(head, rod);
        ItemStack stack = toolStack(toolType, tool, explosive);
        if (stack == null) {
            p.sendMessage(ThemeUtils.ERROR + "Could not build that tool.");
            return;
        }
        p.getInventory().addItem(stack);
        p.sendMessage(ThemeUtils.SUCCESS + "Gave " + (explosive ? "explosive " : "") + toolType
            + " (" + head + "-" + binder + "-" + rod + ")");
    }

    void giveArmour(CommandSender sender, String type, String plateMat, String gambesonMat, String linksMat) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ThemeUtils.ERROR + "This can only be done as a player.");
            return;
        }
        Player p = (Player) sender;
        String armourType = type.toUpperCase();
        String plate = plateMat.toUpperCase();
        String gambeson = gambesonMat.toUpperCase();
        String links = linksMat.toUpperCase();
        if (TinkerMaterialManager.getById(plate) == null
            || TinkerMaterialManager.getById(gambeson) == null
            || TinkerMaterialManager.getById(links) == null) {
            p.sendMessage(ThemeUtils.ERROR + "Unknown material id. Example: IRON STRING IRON");
            return;
        }
        ArmourDefinition armour = new ArmourDefinition(Ids.PLATE, armourType, plate, gambeson, links);
        ItemStack stack;
        switch (armourType) {
            case Ids.HELMET:
                stack = Guide.HELM.getStack(armour);
                break;
            case Ids.CHESTPLATE:
                stack = Guide.CHEST.getStack(armour);
                break;
            case Ids.LEGGINGS:
                stack = Guide.LEG.getStack(armour);
                break;
            case Ids.BOOTS:
                stack = Guide.BOOT.getStack(armour);
                break;
            default:
                p.sendMessage(ThemeUtils.ERROR + "Unknown armour type. Use HELMET, CHESTPLATE, LEGGINGS or BOOTS.");
                return;
        }
        p.getInventory().addItem(stack);
        p.sendMessage(ThemeUtils.SUCCESS + "Gave " + armourType
            + " (" + plate + "-" + gambeson + "-" + links + ")");
    }

    private static boolean isTinkerFormable(SlimefunItem sf) {
        return sf instanceof PartTemplate
            || sf instanceof ToolTemplate
            || sf instanceof ToolTemplateExplosive
            || sf instanceof ArmourTemplate
            || sf instanceof RepairkitTemplate;
    }

    private static String normalizeToolType(String type) {
        if (type == null) {
            return null;
        }
        String t = type.toUpperCase();
        if (t.equals("PICKAXE") || t.equals("PICK")) {
            return Ids.PICKAXE;
        }
        if (t.equals(Ids.SHOVEL) || t.equals(Ids.AXE) || t.equals(Ids.HOE) || t.equals(Ids.SWORD)) {
            return t;
        }
        return null;
    }

    private static ItemStack headPart(String toolType, TinkerMaterial material) {
        ChatColor color = material.getColor();
        String id = material.getId();
        switch (toolType) {
            case Ids.PICKAXE:
                return Parts.PICKAXE_HEAD.getStack(id, Ids.HEAD, Ids.PICKAXE, color);
            case Ids.SHOVEL:
                return Parts.SHOVEL_HEAD.getStack(id, Ids.HEAD, Ids.SHOVEL, color);
            case Ids.AXE:
                return Parts.AXE_HEAD.getStack(id, Ids.HEAD, Ids.AXE, color);
            case Ids.HOE:
                return Parts.HOE_HEAD.getStack(id, Ids.HEAD, Ids.HOE, color);
            case Ids.SWORD:
                return Parts.SWORD_BLADE.getStack(id, Ids.HEAD, Ids.SWORD, color);
            default:
                return null;
        }
    }

    private static ItemStack bindingPart(TinkerMaterial material) {
        // Prefer live registered binder (has SF id + PDC from bindingStack).
        ItemStack fromSf = StackUtils.itemById("PART_BINDING_" + material.getId());
        if (fromSf != null) {
            // Ensure PDC is present even if registration stripped it.
            Pdc.setString(fromSf, Keys.PART_MATERIAL.toString(), material.getId());
            Pdc.setString(fromSf, Keys.PART_CLASS.toString(), Ids.BINDING);
            return fromSf;
        }
        // Fallback: rebuild a part-like skull with PDC only.
        ItemStack fallback = Parts.TOOL_ROD.getItem().clone();
        ItemMeta meta = fallback.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(material.getColor() + ThemeUtils.toTitleCase(material.getId()) + ThemeUtils.ITEM_PART + " Binding");
            fallback.setItemMeta(meta);
        }
        Pdc.setString(fallback, Keys.PART_MATERIAL.toString(), material.getId());
        Pdc.setString(fallback, Keys.PART_CLASS.toString(), Ids.BINDING);
        return fallback;
    }

    private static ItemStack toolStack(String toolType, ToolDefinition tool, boolean explosive) {
        if (explosive) {
            ToolTemplateExplosive tpl;
            switch (toolType) {
                case Ids.PICKAXE:
                    tpl = Guide.EXP_PICKAXE;
                    break;
                case Ids.SHOVEL:
                    tpl = Guide.EXP_SHOVEL;
                    break;
                case Ids.AXE:
                    tpl = Guide.EXP_AXE;
                    break;
                case Ids.HOE:
                    tpl = Guide.EXP_HOE;
                    break;
                case Ids.SWORD:
                    tpl = Guide.EXP_SWORD;
                    break;
                default:
                    return null;
            }
            return tpl.getStack(tool);
        }
        ToolTemplate tpl;
        switch (toolType) {
            case Ids.PICKAXE:
                tpl = Guide.PICKAXE;
                break;
            case Ids.SHOVEL:
                tpl = Guide.SHOVEL;
                break;
            case Ids.AXE:
                tpl = Guide.AXE;
                break;
            case Ids.HOE:
                tpl = Guide.HOE;
                break;
            case Ids.SWORD:
                tpl = Guide.SWORD;
                break;
            default:
                return null;
        }
        return tpl.getStack(tool);
    }
}
