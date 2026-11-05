package de.ivcx.easyvanish.listener;

import com.destroystokyo.paper.event.player.PlayerAdvancementCriterionGrantEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import com.destroystokyo.paper.event.server.PaperServerListPingEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import de.ivcx.easyvanish.Main;
import de.ivcx.easyvanish.Msg;
import de.ivcx.easyvanish.Vanish;
import de.ivcx.easyvanish.commands.CMDvlist;
import de.ivcx.easyvanish.commands.CMDvsettings;

public class Events implements Listener{
	
	@EventHandler
	public void onPing(PaperServerListPingEvent e) {
		if (!Main.getInstance().getConfig().getBoolean("Vanish.Settings.HideFromServerList")) return;
		e.getListedPlayers().removeIf(pi -> Main.Vanished.contains(pi.name()));
		int n = 0;
		for (Player p : Bukkit.getOnlinePlayers()) if (Main.Vanished.contains(p.getName())) n++;
		e.setNumPlayers(Math.max(0, e.getNumPlayers() - n));
	}

	@EventHandler
	public void onJoin(PlayerJoinEvent e) {
		//e.getPlayer().setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
		Player p = e.getPlayer();
		
		//logik wenn der spieler der joint vanish ist
		if(Main.Vanished.contains(p.getName())) {
			e.joinMessage(null);
			Msg.send(p, "<red>Du bist noch immer unsichtbar!");
		}
		
		//logik für andere spieler die im vanish sind beim join
		for (Player all : Bukkit.getOnlinePlayers()) {
			if (Main.Vanished.contains(all.getName())) {
				Vanish.hidePlayer(all);
			}
		}
	}
	
	@EventHandler
	public void onQuit(PlayerQuitEvent e) {
		Player p = e.getPlayer();
		if(Main.Vanished.contains(p.getName())) {
			e.quitMessage(null);
			
		}
		
	}  
	@EventHandler
	public void onPickup(EntityPickupItemEvent e) {
		if(Main.getInstance().getConfig().getBoolean("Vanish.Settings.EnableItemPickup") == false && Main.Vanished.contains(e.getEntity().getName())) {
			e.setCancelled(true);
		}
	}
	
	@EventHandler
	public void onTarget(EntityTargetLivingEntityEvent e) {
		if(Main.getInstance().getConfig().getBoolean("Vanish.Settings.EnableMobTarget") == false && e.getTarget() != null && Main.Vanished.contains(e.getTarget().getName())) {
			e.setTarget(null);
		}
	}

	@EventHandler
	public void onAdvancement(PlayerAdvancementCriterionGrantEvent e) {
		if (Main.getInstance().getConfig().getBoolean("Vanish.Settings.HideAdvancements") && Main.Vanished.contains(e.getPlayer().getName())) {
			e.setCancelled(true);
		}
	}

	@EventHandler
	public void onVlistClick(InventoryClickEvent e) {
		if (e.getView().getTopInventory().getHolder() instanceof CMDvlist.Holder) {
			e.setCancelled(true);
			var item = e.getCurrentItem();
			if (item != null && item.getType() == org.bukkit.Material.BARRIER && e.getRawSlot() == e.getView().getTopInventory().getSize() - 5) {
				Player p = (Player) e.getWhoClicked();
				p.playSound(p.getLocation(), org.bukkit.Sound.UI_BUTTON_CLICK, 1f, 1f);
				p.closeInventory();
			}
		}
	}

	@EventHandler
	public void onVlistDrag(InventoryDragEvent e) {
		if (e.getView().getTopInventory().getHolder() instanceof CMDvlist.Holder) {
			e.setCancelled(true);
		}
	}

	@EventHandler
	public void onSettingsClick(InventoryClickEvent e) {
		if (e.getView().getTopInventory().getHolder() instanceof CMDvsettings.Holder) {
			e.setCancelled(true);
			if (e.getClickedInventory() == e.getView().getTopInventory()) CMDvsettings.click((Player) e.getWhoClicked(), e.getView().getTopInventory(), e.getRawSlot());
		}
	}

	@EventHandler
	public void onSettingsDrag(InventoryDragEvent e) {
		if (e.getView().getTopInventory().getHolder() instanceof CMDvsettings.Holder) {
			e.setCancelled(true);
		}
	}
}
