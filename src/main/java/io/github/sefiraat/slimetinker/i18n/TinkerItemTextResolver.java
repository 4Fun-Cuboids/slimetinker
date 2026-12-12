package io.github.sefiraat.slimetinker.i18n;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import io.github.sefiraat.slimetinker.utils.ItemUtils;
import io.github.thebusybiscuit.slimefun5.core.services.localization.ItemTextBlocks;
import io.github.thebusybiscuit.slimefun5.core.services.localization.ItemTextResolver;

/**
 * Packet-path display for composed Tinker tools / armour / parts.
 * <p>
 * Must stay Netty-safe: only reads the supplied stack copy + static registries.
 * Lore goes in the <b>description</b> block — {@code LoreComposer.renderBlock} only
 * prepends {@code DESCRIPTION_COLOR} (white) when a line does not already start with
 * {@code §}, and Tinker lore lines always carry their own colour codes, so layout is preserved.
 */
public final class TinkerItemTextResolver implements ItemTextResolver {

    @Override
    @Nullable
    public ItemTextBlocks resolve(@Nullable ItemStack item, @Nonnull String itemId, @Nonnull String language) {
        try {
            if (item == null) {
                return null;
            }

            boolean tool = ItemUtils.isTool(item);
            boolean armour = !tool && ItemUtils.isArmour(item);
            boolean part = !tool && !armour && ItemUtils.getPartClass(item) != null;

            if (!tool && !armour && !part) {
                return null;
            }

            ItemMeta meta = item.getItemMeta();
            if (meta == null) {
                return null;
            }

            String name = tool
                ? TinkerNameComposer.composeTool(meta, language)
                : armour
                    ? TinkerNameComposer.composeArmour(meta, language)
                    : TinkerNameComposer.composePart(meta, language);

            if (name == null) {
                // Fall back to English composition for parts with unknown type keys.
                name = tool
                    ? TinkerNameComposer.composeTool(meta, null)
                    : armour
                        ? TinkerNameComposer.composeArmour(meta, null)
                        : TinkerNameComposer.composePart(meta, null);
            }
            if (name == null) {
                return null;
            }

            List<String> lore;
            if (tool || armour) {
                ItemStack clone = item.clone();
                ItemUtils.rebuildTinkerLore(clone, language);
                ItemMeta clonedMeta = clone.getItemMeta();
                List<String> rebuilt = clonedMeta != null ? clonedMeta.getLore() : null;
                lore = rebuilt != null ? new ArrayList<>(rebuilt) : Collections.emptyList();
            } else {
                List<String> existing = meta.getLore();
                lore = existing != null ? new ArrayList<>(existing) : Collections.emptyList();
            }

            return ItemTextBlocks.of(name, null, lore, null, null);
        } catch (Throwable ignored) {
            // Never throw on the Netty thread.
            return null;
        }
    }
}
