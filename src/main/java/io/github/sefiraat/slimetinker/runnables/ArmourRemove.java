package io.github.sefiraat.slimetinker.runnables;

import io.github.sefiraat.slimetinker.SlimeTinker;
import io.github.sefiraat.slimetinker.utils.ItemUtils;
import io.github.sefiraat.slimetinker.utils.ThemeUtils;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.scheduler.BukkitRunnable;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.function.Consumer;
import io.github.sefiraat.slimetinker.i18n.Messages;

public class ArmourRemove extends BukkitRunnable {

    @Override
    public void run() {
        for (Player player : SlimeTinker.getInstance().getServer().getOnlinePlayers()) {
            PlayerInventory inventory = player.getInventory();
            unequipIfBroken(player, inventory.getHelmet(), inventory::setHelmet);
            unequipIfBroken(player, inventory.getChestplate(), inventory::setChestplate);
            unequipIfBroken(player, inventory.getLeggings(), inventory::setLeggings);
            unequipIfBroken(player, inventory.getBoots(), inventory::setBoots);
        }
    }

    /**
     * @implNote Clears the armour slot through {@code equipSlot} rather than emptying the stack: on 1.8 to 1.10 a live
     *           stack set to amount 0 stays equipped, so the broken piece was both worn and handed back (see core's
     *           {@code InventoryCompat#consumeSlot}).
     */
    private void unequipIfBroken(@Nonnull Player player, @Nullable ItemStack itemStack, @Nonnull Consumer<ItemStack> equipSlot) {
        if (!ItemUtils.isArmour(itemStack) || !ItemUtils.isTinkersBroken(itemStack) || !ItemUtils.doesUnequipWhenBroken(itemStack)) {
            return;
        }
        Inventory i = player.getInventory();
        ItemStack newItem = itemStack.clone();
        equipSlot.accept(null);
        if (i.firstEmpty() > -1) {
            i.addItem(newItem);
            Messages.send(player, ThemeUtils.WARNING, "armour.broken-stored", "A piece of armour has broken! It's been placed in your inventory.");
        } else {
            player.getWorld().dropItemNaturally(player.getLocation(), newItem);
            Messages.send(player, ThemeUtils.WARNING, "armour.broken-dropped", "A piece of armour has broken! You had no room for it and it has been dropped.");
        }
    }
}
