package io.github.sefiraat.slimetinker.utils;

import io.github.sefiraat.slimetinker.items.BaseItem;
import io.github.sefiraat.slimetinker.utils.enums.ThemeItemType;
import io.github.thebusybiscuit.slimefun5.api.items.SlimefunItemStack;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.meta.ItemMeta;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@SuppressWarnings("SpellCheckingInspection")
public final class ThemeUtils {

    /**
     * First-seen English name/lore per Slimefun id from {@code themedItemStack} calls.
     * Used to dump {@code languages/en/items.yml} (admin flag / dump command).
     */
    private static final Map<String, CapturedText> CAPTURED_EN = new LinkedHashMap<>();

    private ThemeUtils() {
        throw new UnsupportedOperationException("Utility Class");
    }

    public static final class CapturedText {
        public final String name;
        public final List<String> lore;

        CapturedText(String name, List<String> lore) {
            this.name = name;
            this.lore = Collections.unmodifiableList(new ArrayList<>(lore));
        }
    }

    @Nonnull
    public static Map<String, CapturedText> getCapturedEnglish() {
        return Collections.unmodifiableMap(CAPTURED_EN);
    }

    private static void capture(@Nonnull String id, @Nonnull ThemeItemType type, @Nonnull String name, @Nonnull List<String> loreLines) {
        if (CAPTURED_EN.containsKey(id)) {
            return;
        }
        String colouredName = toAmpersand(itemTypeColor(type) + name);
        List<String> lore = new ArrayList<>();
        for (String s : loreLines) {
            lore.add(toAmpersand(PASSIVE + s));
        }
        lore.add("");
        lore.add(toAmpersand(itemTypeDescriptor(type)));
        CAPTURED_EN.put(id, new CapturedText(colouredName, lore));
    }

    /** Converts § colour codes (incl. hex §x§R…) to {@code &} form for items.yml. */
    @Nonnull
    public static String toAmpersand(@Nonnull String input) {
        StringBuilder out = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c == ChatColor.COLOR_CHAR && i + 1 < input.length()) {
                out.append('&').append(input.charAt(i + 1));
                i++;
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    @Nullable
    public static String dumpCapturedEnglishYaml() {
        if (CAPTURED_EN.isEmpty()) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("# English item names for SlimeTinker (captured from ThemeUtils.themedItemStack)\n");
        for (Map.Entry<String, CapturedText> e : CAPTURED_EN.entrySet()) {
            sb.append(e.getKey()).append(":\n");
            sb.append("  name: \"").append(escapeYaml(e.getValue().name)).append("\"\n");
            if (!e.getValue().lore.isEmpty()) {
                sb.append("  lore:\n");
                for (String line : e.getValue().lore) {
                    sb.append("    - \"").append(escapeYaml(line)).append("\"\n");
                }
            }
        }
        return sb.toString();
    }

    private static String escapeYaml(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    public static final ChatColor WARNING = ChatColor.YELLOW;
    public static final ChatColor ERROR = ChatColor.RED;
    public static final ChatColor NOTICE = ChatColor.WHITE;
    public static final ChatColor PASSIVE = ChatColor.GRAY;
    public static final ChatColor SUCCESS = ChatColor.GREEN;

    public static final ChatColor MAIN = ColorCompat.of("#21588f");
    public static final ChatColor GUI_HEAD = ColorCompat.of("#03fcdf");
    public static final ChatColor CLICK_INFO = ColorCompat.of("#e4ed32");
    public static final ChatColor ITEM_TYPEDESC = ColorCompat.of("#f0ea4f");
    public static final ChatColor ITEM_CRAFTING = ColorCompat.of("#dbcea9");
    public static final ChatColor ITEM_MACHINE = ColorCompat.of("#3295a8");
    public static final ChatColor ITEM_RARE_DROP = ColorCompat.of("#bf307f");
    public static final ChatColor ITEM_BASE = ColorCompat.of("#9e9e9e");
    public static final ChatColor ITEM_CHEST = ColorCompat.of("#b89b1c");
    public static final ChatColor ITEM_MOLTEN_METAL = ColorCompat.of("#a60a0a");
    public static final ChatColor ITEM_LIQUID = ColorCompat.of("#65dbb4");
    public static final ChatColor ITEM_CAST = ColorCompat.of("#ffe138");
    public static final ChatColor ITEM_PART = ColorCompat.of("#42c8f5");
    public static final ChatColor ITEM_TOOL = ColorCompat.of("#c2fc03");
    public static final ChatColor ITEM_ARMOUR = ColorCompat.of("#c2fc03");
    public static final ChatColor ITEM_INFO = ColorCompat.of("#21588f");
    public static final ChatColor ITEM_MOD = ColorCompat.of("#bf307f");
    public static final ChatColor ITEM_PROP = ColorCompat.of("#bf307f");
    public static final ChatColor ITEM_MULTIBLOCK = ColorCompat.of("#3295a8");
    public static final ChatColor ADD_INFINITY = ColorCompat.of("#7ecee0");
    public static final ChatColor ADD_SLIMEFUN_WARFARE = ColorCompat.of("#c1db4d");
    public static final ChatColor ADD_DYNATECH = ColorCompat.of("#60d1cd");
    public static final ChatColor ADD_LITEXPANSION = ColorCompat.of("#8a8a8a");
    public static final ChatColor ADD_TRANSCENDENCE = ColorCompat.of("#c242f5");
    public static final ChatColor ADD_NETWORKS = ColorCompat.of("#05ad08");
    public static final ChatColor GUIDE = ColorCompat.of("#444444");

    public static final String LORE_TYPE_CRAFT = ITEM_TYPEDESC + "Crafting Material";
    public static final String LORE_TYPE_MACHINE = ITEM_TYPEDESC + "Machine";
    public static final String LORE_TYPE_DROP = ITEM_TYPEDESC + "Drop";
    public static final String LORE_TYPE_BASE = ITEM_TYPEDESC + "Base Resource";
    public static final String LORE_TYPE_CHEST = ITEM_TYPEDESC + "Chest";
    public static final String LORE_MOLTEN_METAL = ITEM_TYPEDESC + "Molten Metal";
    public static final String LORE_LIQUID = ITEM_TYPEDESC + "TinkerMaterial";
    public static final String LORE_CAST = ITEM_TYPEDESC + "Cast";
    public static final String LORE_PART = ITEM_TYPEDESC + "Part";
    public static final String LORE_TOOL = ITEM_TYPEDESC + "Tinker's Tool";
    public static final String LORE_ARMOUR = ITEM_TYPEDESC + "Tinker's Armour";
    public static final String LORE_INFO = ITEM_TYPEDESC + "Info";
    public static final String LORE_MOD = ITEM_TYPEDESC + "Modification";
    public static final String LORE_PROP = ITEM_TYPEDESC + "Material Trait";
    public static final String LORE_MULTIBLOCK = ITEM_TYPEDESC + "Mutliblock";

    /**
     * Paper 26.x / modern ItemMeta may return null from {@link ItemMeta#getLore()}
     * when no lore is present (older Bukkit often returned an empty list).
     */
    @Nonnull
    private static List<String> mutableLore(ItemMeta im) {
        List<String> lore = im.getLore();
        return lore != null ? new ArrayList<>(lore) : new ArrayList<>();
    }

    @Nonnull
    @ParametersAreNonnullByDefault
    public static SlimefunItemStack themedItemStack(String id,
                                                    String skull,
                                                    ThemeItemType type,
                                                    String name,
                                                    String... loreLines
    ) {
        capture(id, type, name, List.of(loreLines));
        BaseItem itemStack = new BaseItem(
            id,
            skull,
            itemTypeColor(type) + name,
            ""
        );
        ItemMeta im = itemStack.getItemMeta();
        List<String> lore = mutableLore(im);
        for (String s : loreLines) {
            lore.add(ThemeUtils.PASSIVE + s);
        }
        lore.add("");
        lore.add(itemTypeDescriptor(type));
        im.setLore(lore);
        itemStack.setItemMeta(im);
        return itemStack;
    }

    @Nonnull
    @ParametersAreNonnullByDefault
    public static SlimefunItemStack themedItemStack(String id,
                                                    Material material,
                                                    ThemeItemType type,
                                                    String name,
                                                    String... loreLines
    ) {
        capture(id, type, name, List.of(loreLines));
        BaseItem itemStack = new BaseItem(
            id,
            material,
            itemTypeColor(type) + name,
            ""
        );
        ItemMeta im = itemStack.getItemMeta();
        List<String> lore = mutableLore(im);
        for (String s : loreLines) {
            lore.add(ThemeUtils.PASSIVE + s);
        }
        lore.add("");
        lore.add(itemTypeDescriptor(type));
        im.setLore(lore);
        itemStack.setItemMeta(im);
        return itemStack;
    }

    @Nonnull
    @ParametersAreNonnullByDefault
    public static SlimefunItemStack themedItemStack(String id,
                                                    String skull,
                                                    ThemeItemType type,
                                                    String name,
                                                    List<String> loreLines
    ) {
        capture(id, type, name, loreLines);
        BaseItem itemStack = new BaseItem(
            id,
            skull,
            itemTypeColor(type) + name,
            ""
        );
        ItemMeta im = itemStack.getItemMeta();
        List<String> lore = mutableLore(im);
        for (String s : loreLines) {
            lore.add(ThemeUtils.PASSIVE + s);
        }
        lore.add("");
        lore.add(itemTypeDescriptor(type));
        im.setLore(lore);
        itemStack.setItemMeta(im);
        return itemStack;
    }

    @Nonnull
    @ParametersAreNonnullByDefault
    public static SlimefunItemStack themedItemStack(String id,
                                                    Material material,
                                                    ThemeItemType type,
                                                    String name,
                                                    List<String> loreLines
    ) {
        capture(id, type, name, loreLines);
        BaseItem itemStack = new BaseItem(
            id,
            material,
            itemTypeColor(type) + name,
            ""
        );
        ItemMeta im = itemStack.getItemMeta();
        List<String> lore = mutableLore(im);
        for (String s : loreLines) {
            lore.add(ThemeUtils.PASSIVE + s);
        }
        lore.add("");
        lore.add(itemTypeDescriptor(type));
        im.setLore(lore);
        itemStack.setItemMeta(im);
        return itemStack;
    }

    @Nonnull
    public static ChatColor itemTypeColor(@Nonnull ThemeItemType type) {
        switch (type) {
            case DROP:
                return ITEM_RARE_DROP;
            case CHEST:
                return ITEM_CHEST;
            case MACHINE:
                return ITEM_MACHINE;
            case CRAFTING:
                return ITEM_CRAFTING;
            case MOLTEN_METAL:
                return ITEM_MOLTEN_METAL;
            case LIQUID:
                return ITEM_LIQUID;
            case CAST:
                return ITEM_CAST;
            case PART:
                return ITEM_PART;
            case TOOL:
                return ITEM_TOOL;
            case ARMOUR:
                return ITEM_ARMOUR;
            case INFO:
                return ITEM_INFO;
            case MOD:
                return ITEM_MOD;
            case PROP:
                return ITEM_PROP;
            case MULT:
                return ITEM_MULTIBLOCK;
            default:
                return ITEM_BASE;
        }
    }

    @Nonnull
    public static String itemTypeDescriptor(@Nonnull ThemeItemType type) {
        switch (type) {
            case DROP:
                return LORE_TYPE_DROP;
            case CHEST:
                return LORE_TYPE_CHEST;
            case MACHINE:
                return LORE_TYPE_MACHINE;
            case CRAFTING:
                return LORE_TYPE_CRAFT;
            case MOLTEN_METAL:
                return LORE_MOLTEN_METAL;
            case LIQUID:
                return LORE_LIQUID;
            case CAST:
                return LORE_CAST;
            case PART:
                return LORE_PART;
            case TOOL:
                return LORE_TOOL;
            case ARMOUR:
                return LORE_ARMOUR;
            case INFO:
                return LORE_INFO;
            case MOD:
                return LORE_MOD;
            case PROP:
                return LORE_PROP;
            case MULT:
                return LORE_MULTIBLOCK;
            default:
                return LORE_TYPE_BASE;
        }
    }

    @Nonnull
    public static String toTitleCase(@Nonnull String string) {
        return toTitleCase(string, true);
    }

    @Nonnull
    public static String toTitleCase(@Nonnull String string, boolean delimiterToSpace) {
        return toTitleCase(string, delimiterToSpace, " _'-/");
    }

    @Nonnull
    public static String toTitleCase(@Nonnull String string, boolean delimiterToSpace, @Nonnull String delimiters) {
        final StringBuilder builder = new StringBuilder();
        boolean capNext = true;

        for (char character : string.toCharArray()) {
            character = (capNext) ? Character.toUpperCase(character) : Character.toLowerCase(character);
            builder.append(character);
            capNext = (delimiters.indexOf(character) >= 0);
        }

        String built = builder.toString();

        if (delimiterToSpace) {
            final char space = ' ';
            for (char c : delimiters.toCharArray()) {
                built = built.replace(c, space);
            }
        }
        return built;
    }

    @Nonnull
    public static String getLine() {
        return PASSIVE + new String(new char[25]).replace('\0', '-');
    }
}

