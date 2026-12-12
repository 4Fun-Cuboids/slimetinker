package io.github.sefiraat.slimetinker.i18n;

import java.util.List;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import io.github.sefiraat.slimetinker.SlimeTinker;
import io.github.sefiraat.slimetinker.compat.Pdc;
import io.github.sefiraat.slimetinker.utils.ItemUtils;
import io.github.sefiraat.slimetinker.utils.Keys;
import io.github.thebusybiscuit.slimefun5.api.events.PlayerLanguageChangeEvent;
import io.github.thebusybiscuit.slimefun5.core.services.localization.Language;
import io.github.thebusybiscuit.slimefun5.implementation.Slimefun;

/**
 * Re-skins SlimeTinker tools and armour into the holding player's language on the server side.
 * Packet display uses {@link TinkerItemTextResolver}; this listener keeps held stacks consistent
 * when language changes or items are picked up.
 */
public class TinkerTranslationListener implements Listener {

    public TinkerTranslationListener(@Nonnull SlimeTinker plugin) {
        plugin.getServer().getPluginManager().registerEvents(this, plugin);

        try {
            Class.forName("org.bukkit.event.entity.EntityPickupItemEvent");
            plugin.getServer().getPluginManager().registerEvents(new TinkerPickupListener(this), plugin);
        } catch (ClassNotFoundException ignored) {
            // 1.8-1.11
        }

        plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            for (Player p : plugin.getServer().getOnlinePlayers()) {
                sweep(p);
            }
        }, 120L, 80L);
    }

    @EventHandler
    public void onLanguageChange(@Nonnull PlayerLanguageChangeEvent e) {
        Player p = e.getPlayer();
        SlimeTinker.getInstance().getServer().getScheduler().runTask(SlimeTinker.getInstance(), () -> sweep(p));
    }

    private void sweep(@Nonnull Player p) {
        ItemStack[] contents = p.getInventory().getContents();

        for (int slot = 0; slot < contents.length; slot++) {
            if (apply(p, contents[slot])) {
                p.getInventory().setItem(slot, contents[slot]);
            }
        }
    }

    /** Rebuilds a tinker tool/armour name into the player's language. Returns whether the stack changed. */
    public boolean apply(@Nonnull Player p, @Nullable ItemStack stack) {
        if (stack == null) {
            return false;
        }

        try {
            boolean tool = ItemUtils.isTool(stack);
            boolean armour = !tool && ItemUtils.isArmour(stack);
            boolean part = !tool && !armour && ItemUtils.getPartClass(stack) != null;

            if (!tool && !armour && !part) {
                return false;
            }

            ItemMeta meta = stack.getItemMeta();

            if (meta == null) {
                return false;
            }

            String language = languageOf(p);
            String target = tool
                ? TinkerNameComposer.composeTool(meta, language)
                : armour
                    ? TinkerNameComposer.composeArmour(meta, language)
                    : TinkerNameComposer.composePart(meta, language);
            String english = tool
                ? TinkerNameComposer.composeTool(meta, null)
                : armour
                    ? TinkerNameComposer.composeArmour(meta, null)
                    : TinkerNameComposer.composePart(meta, null);

            if (target == null || english == null) {
                return false;
            }

            String current = meta.hasDisplayName() ? meta.getDisplayName() : null;
            boolean managed = "Y".equals(Pdc.getString(meta, Keys.TOOL_I18N_MANAGED.toString()));

            if (!managed && !english.equals(current)) {
                return false;
            }

            boolean changed = false;

            if (!target.equals(current)) {
                meta.setDisplayName(target);
                changed = true;
            }

            if (tool || armour) {
                List<String> targetLore = tool
                    ? ItemUtils.buildToolLore(meta, stack, language)
                    : ItemUtils.buildArmourLore(meta, stack, language);

                if (!targetLore.equals(meta.getLore())) {
                    meta.setLore(targetLore);
                    changed = true;
                }
            }

            if (changed) {
                Pdc.setString(meta, Keys.TOOL_I18N_MANAGED.toString(), "Y");
                stack.setItemMeta(meta);
                return true;
            }

            return false;
        } catch (Exception | LinkageError ignored) {
            return false;
        }
    }

    @Nullable
    private String languageOf(@Nonnull Player p) {
        Language language = Slimefun.getLocalization().getLanguage(p);
        return language != null ? language.getId() : null;
    }
}
