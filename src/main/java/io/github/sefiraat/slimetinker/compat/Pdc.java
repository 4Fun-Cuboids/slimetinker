package io.github.sefiraat.slimetinker.compat;

import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;

import io.github.sefiraat.slimetinker.SlimeTinker;
import io.github.thebusybiscuit.slimefun5.api.items.SlimefunItemStack;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataHolder;
import org.bukkit.persistence.PersistentDataType;

/**
 * Paper-safe PDC facade.
 * <p>
 * Uses Bukkit {@link PersistentDataContainer} directly on modern Paper. dough's
 * {@code VersionedPdc} builds keys via {@code NamespacedKey.fromString}; Paper 26+
 * rejects upper-case segments like {@code ST_Class}, so writes were silently skipped
 * and Tool/Armour tables rejected every part.
 * <p>
 * All keys are normalised to {@code [a-z0-9_-./]} before use.
 * <p>
 * Slimefun 5 {@link SlimefunItemStack} is a wrapper (not an {@link ItemStack});
 * writes go through {@code editMeta}, reads through {@code getItemMeta}.
 */
public final class Pdc {

    private Pdc() {}

    private static String normalize(String k) {
        return k == null ? null : k.toLowerCase(Locale.ROOT);
    }

    private static NamespacedKey bukkitKey(String k) {
        String normalized = normalize(k);
        if (normalized == null || normalized.isEmpty()) {
            return null;
        }
        NamespacedKey key = NamespacedKey.fromString(normalized);
        if (key != null) {
            return key;
        }
        // Bare key → slimetinker namespace (never minecraft:)
        int colon = normalized.indexOf(':');
        if (colon < 0) {
            return new NamespacedKey("slimetinker", normalized);
        }
        return null;
    }

    /**
     * Resolve ItemMeta for ItemStack / SlimefunItemStack. Other holder types return null
     * (use {@link #container} / PersistentDataHolder path instead).
     */
    private static ItemMeta metaOf(Object h) {
        if (h instanceof SlimefunItemStack sfis) {
            return sfis.getItemMeta();
        }
        if (h instanceof ItemStack stack) {
            return stack.getItemMeta();
        }
        return null;
    }

    private static PersistentDataContainer container(Object holder) {
        if (holder instanceof ItemMeta meta) {
            return meta.getPersistentDataContainer();
        }
        if (holder instanceof PersistentDataHolder pdh) {
            return pdh.getPersistentDataContainer();
        }
        ItemMeta meta = metaOf(holder);
        if (meta != null) {
            return meta.getPersistentDataContainer();
        }
        return null;
    }

    /**
     * SlimefunItemStack writes via editMeta (updates internal delegate).
     * ItemStack.getItemMeta() returns a copy — writes must be applied back via setItemMeta.
     */
    private static void write(Object holder, Consumer<PersistentDataContainer> writer) {
        if (holder instanceof SlimefunItemStack sfis) {
            boolean ok = sfis.editMeta(meta -> writer.accept(meta.getPersistentDataContainer()));
            if (!ok) {
                SlimeTinker plugin = SlimeTinker.getInstance();
                if (plugin != null) {
                    plugin.getLogger().warning("Pdc.write: SlimefunItemStack.editMeta failed for " + sfis.getItemId());
                }
            }
            return;
        }
        if (holder instanceof ItemStack stack) {
            ItemMeta meta = stack.getItemMeta();
            if (meta == null) {
                return;
            }
            writer.accept(meta.getPersistentDataContainer());
            stack.setItemMeta(meta);
            return;
        }
        PersistentDataContainer pdc = container(holder);
        if (pdc != null) {
            writer.accept(pdc);
        }
    }

    /**
     * Typed read that never throws on mismatched tag types (Paper {@code has} + try/catch).
     */
    private static <T> T read(PersistentDataContainer pdc, NamespacedKey key, PersistentDataType<?, T> type) {
        if (pdc == null || key == null || type == null) {
            return null;
        }
        try {
            if (!pdc.has(key, type)) {
                return null;
            }
            return pdc.get(key, type);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static boolean hasTyped(PersistentDataContainer pdc, NamespacedKey key, PersistentDataType<?, ?> type) {
        if (pdc == null || key == null || type == null) {
            return false;
        }
        try {
            return pdc.has(key, type);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static void setString(Object h, String k, String v) {
        NamespacedKey key = bukkitKey(k);
        if (key == null || v == null) {
            return;
        }
        write(h, pdc -> pdc.set(key, PersistentDataType.STRING, v));
    }

    public static String getString(Object h, String k) {
        NamespacedKey key = bukkitKey(k);
        if (key == null) {
            return null;
        }
        ItemMeta meta = metaOf(h);
        if (meta != null) {
            return read(meta.getPersistentDataContainer(), key, PersistentDataType.STRING);
        }
        return read(container(h), key, PersistentDataType.STRING);
    }

    public static String getString(Object h, String k, String def) {
        String v = getString(h, k);
        return v != null ? v : def;
    }

    public static Optional<String> getOptionalString(Object h, String k) {
        return Optional.ofNullable(getString(h, k));
    }

    public static boolean hasString(Object h, String k) {
        NamespacedKey key = bukkitKey(k);
        if (key == null) {
            return false;
        }
        ItemMeta meta = metaOf(h);
        if (meta != null) {
            return hasTyped(meta.getPersistentDataContainer(), key, PersistentDataType.STRING);
        }
        return hasTyped(container(h), key, PersistentDataType.STRING);
    }

    public static void setInt(Object h, String k, int v) {
        NamespacedKey key = bukkitKey(k);
        if (key == null) {
            return;
        }
        write(h, pdc -> pdc.set(key, PersistentDataType.INTEGER, v));
    }

    public static int getInt(Object h, String k) {
        return getInt(h, k, -1);
    }

    public static int getInt(Object h, String k, int def) {
        NamespacedKey key = bukkitKey(k);
        if (key == null) {
            return def;
        }
        Integer v;
        ItemMeta meta = metaOf(h);
        if (meta != null) {
            v = read(meta.getPersistentDataContainer(), key, PersistentDataType.INTEGER);
        } else {
            v = read(container(h), key, PersistentDataType.INTEGER);
        }
        return v != null ? v : def;
    }

    public static boolean hasInt(Object h, String k) {
        NamespacedKey key = bukkitKey(k);
        if (key == null) {
            return false;
        }
        ItemMeta meta = metaOf(h);
        if (meta != null) {
            return hasTyped(meta.getPersistentDataContainer(), key, PersistentDataType.INTEGER);
        }
        return hasTyped(container(h), key, PersistentDataType.INTEGER);
    }

    public static void setLong(Object h, String k, long v) {
        NamespacedKey key = bukkitKey(k);
        if (key == null) {
            return;
        }
        write(h, pdc -> pdc.set(key, PersistentDataType.LONG, v));
    }

    public static long getLong(Object h, String k) {
        return getLong(h, k, -1L);
    }

    public static long getLong(Object h, String k, long def) {
        NamespacedKey key = bukkitKey(k);
        if (key == null) {
            return def;
        }
        Long v;
        ItemMeta meta = metaOf(h);
        if (meta != null) {
            v = read(meta.getPersistentDataContainer(), key, PersistentDataType.LONG);
        } else {
            v = read(container(h), key, PersistentDataType.LONG);
        }
        return v != null ? v : def;
    }

    public static void setDouble(Object h, String k, double v) {
        NamespacedKey key = bukkitKey(k);
        if (key == null) {
            return;
        }
        write(h, pdc -> pdc.set(key, PersistentDataType.DOUBLE, v));
    }

    public static double getDouble(Object h, String k) {
        return getDouble(h, k, -1D);
    }

    public static double getDouble(Object h, String k, double def) {
        NamespacedKey key = bukkitKey(k);
        if (key == null) {
            return def;
        }
        Double v;
        ItemMeta meta = metaOf(h);
        if (meta != null) {
            v = read(meta.getPersistentDataContainer(), key, PersistentDataType.DOUBLE);
        } else {
            v = read(container(h), key, PersistentDataType.DOUBLE);
        }
        return v != null ? v : def;
    }

    public static void setBoolean(Object h, String k, boolean v) {
        NamespacedKey key = bukkitKey(k);
        if (key == null) {
            return;
        }
        write(h, pdc -> pdc.set(key, PersistentDataType.BYTE, (byte) (v ? 1 : 0)));
    }

    public static boolean getBoolean(Object h, String k) {
        NamespacedKey key = bukkitKey(k);
        if (key == null) {
            return false;
        }
        Byte v;
        ItemMeta meta = metaOf(h);
        if (meta != null) {
            v = read(meta.getPersistentDataContainer(), key, PersistentDataType.BYTE);
        } else {
            v = read(container(h), key, PersistentDataType.BYTE);
        }
        return v != null && v != 0;
    }

    public static void remove(Object h, String k) {
        NamespacedKey key = bukkitKey(k);
        if (key == null) {
            return;
        }
        write(h, pdc -> pdc.remove(key));
    }
}
