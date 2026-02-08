package dev.hrz0.smp4.Listeners;

import io.papermc.paper.event.block.VaultChangeStateEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class VaultChangeStateListener implements Listener {
    @EventHandler
    public void onVaultChangeState(VaultChangeStateEvent event) {
        event.setCancelled(true);
    }
}
