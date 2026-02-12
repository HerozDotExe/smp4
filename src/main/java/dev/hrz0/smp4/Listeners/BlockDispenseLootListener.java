package dev.hrz0.smp4.Listeners;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDispenseLootEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.logging.Logger;

public class BlockDispenseLootListener implements Listener {
    private final Logger logger;

    public BlockDispenseLootListener(Logger logger) {
        this.logger = logger;
    }

    @EventHandler
    public void onBlockDropItem(BlockDispenseLootEvent event) {
        logger.info(String.format("Vault: %s Heavy Core: %s", event.getBlock().getType().equals(Material.VAULT), event.getDispensedLoot().contains(ItemStack.of(Material.HEAVY_CORE))));
        if (event.getBlock().getType().equals(Material.VAULT)) {

            List<ItemStack> loot = event.getDispensedLoot();

            if (loot.contains(ItemStack.of(Material.HEAVY_CORE))) {
                loot.remove(ItemStack.of(Material.HEAVY_CORE));

                if (Math.random() > 0.5) {
                    logger.info("Replaced an heavy core with an enchanted golden apple.");
                    loot.add(ItemStack.of(Material.ENCHANTED_GOLDEN_APPLE));
                } else {

                    for (Player p : Bukkit.getOnlinePlayers()) {
                        p.sendMessage("Replaced an heavy core with a wind burst book.");
                    }
                    ItemStack book = ItemStack.of(Material.ENCHANTED_BOOK);
                    ItemMeta meta = book.getItemMeta();
                    meta.addEnchant(Enchantment.WIND_BURST, (int) ((Math.random() * (3 - 1)) + 1), false); // ALWAYS ONE ?
                    book.setItemMeta(meta);
                    loot.add(book);
                }
                event.setDispensedLoot(loot);
            }
        }
    }
}
