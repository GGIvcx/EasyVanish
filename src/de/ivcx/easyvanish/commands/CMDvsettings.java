package de.ivcx.easyvanish.commands;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import de.ivcx.easyvanish.Main;
import de.ivcx.easyvanish.Msg;
import de.ivcx.easyvanish.Scoreboards;
import net.kyori.adventure.text.Component;

public class CMDvsettings implements CommandExecutor {

	/** Marks the settings GUI so Events can recognise and cancel clicks in it. */
	public static class Holder implements InventoryHolder {
		public Inventory getInventory() { return null; }
	}

	// ponytail: all current settings are booleans; add numeric (+/-) handling here if one is introduced
	// {config key, label, icon, description lines (MiniMessage)}
	private static final Object[][] SETTINGS = {
		{"Vanish.Settings.EnableParticles", "Partikel", Material.BLAZE_POWDER,
			"Ender-Partikel beim Unsichtbar- und", "Sichtbarwerden eines Spielers."},
		{"Vanish.Settings.EnableSuffix", "Suffix", Material.NAME_TAG,
			"Hängt unsichtbaren Spielern den", "LuckPerms-Suffix aus der Config an."},
		{"Vanish.Settings.EnableActionBar", "Actionbar", Material.OAK_SIGN,
			"Zeigt unsichtbaren Spielern den", "Actionbar-Hinweis aus der Config."},
		{"Vanish.Settings.EnableItemPickup", "Items aufheben", Material.HOPPER,
			"Unsichtbare Spieler können Items", "vom Boden aufheben."},
		{"Vanish.Settings.EnableMobTarget", "Mob-Angriffe", Material.ZOMBIE_HEAD,
			"Mobs können unsichtbare Spieler", "anvisieren und angreifen."},
		{"Vanish.Settings.HideAdvancements", "Fortschritte verbergen", Material.KNOWLEDGE_BOOK,
			"Unsichtbare Spieler erhalten keine", "Fortschritte und Chat-Meldungen."},
		{"Vanish.Settings.HideFromServerList", "Serverliste verbergen", Material.COMPASS,
			"Verbirgt unsichtbare Spieler in der", "Serverliste und der Spielerzahl."},
		{"Vanish.Settings.SilentContainers", "Stille Container", Material.CHEST,
			"Unsichtbare Spieler öffnen Kisten und", "Co. ohne Animation, Ton und Vibration."},
	};
	// two groups of 4 icons at columns 1, 3, 5, 7 (rows 1 and 3, glass border, mirror-symmetric), status directly below; close at 49
	private static final int SIZE = 54, CLOSE = 49;
	/** Icon slot of setting i; the status item sits at slot + 9. */
	private static final int[] SLOTS = {10, 12, 14, 16, 28, 30, 32, 34};

	private static int slot(int i) { return SLOTS[i]; }

	private static ItemStack item(Material m, Component name, List<Component> lore) {
		ItemStack i = new ItemStack(m);
		ItemMeta meta = i.getItemMeta();
		meta.displayName(name);
		if (lore != null) meta.lore(lore);
		i.setItemMeta(meta);
		return i;
	}

	public static void open(Player p) {
		Inventory inv = Bukkit.createInventory(new Holder(), SIZE, Msg.parse("<dark_gray>Einstellungen"));
		fill(inv);
		p.openInventory(inv);
	}

	private static void fill(Inventory inv) {
		ItemStack pane = item(Material.GRAY_STAINED_GLASS_PANE, Component.empty(), null);
		for (int i = 0; i < SIZE; i++) inv.setItem(i, pane);
		for (int i = 0; i < SETTINGS.length; i++) {
			String key = (String) SETTINGS[i][0];
			boolean on = Main.getInstance().getConfig().getBoolean(key);
			String status = on ? "<green>Aktiviert" : "<red>Deaktiviert";
			List<Component> lore = new ArrayList<>();
			for (int l = 3; l < SETTINGS[i].length; l++) lore.add(Msg.parse("<!italic><gray>" + SETTINGS[i][l]));
			lore.add(Component.empty());
			lore.add(Msg.parse("<!italic><gray>Status: " + status));
			lore.add(Msg.parse("<!italic><dark_gray>» <yellow>Klicken zum " + (on ? "Deaktivieren" : "Aktivieren")));
			ItemStack icon = item((Material) SETTINGS[i][2], Msg.parse("<!italic><gold>" + SETTINGS[i][1]), lore);
			if (on) { ItemMeta m = icon.getItemMeta(); m.setEnchantmentGlintOverride(true); icon.setItemMeta(m); }
			inv.setItem(slot(i), icon);
			inv.setItem(slot(i) + 9, item(on ? Material.LIME_DYE : Material.GRAY_DYE,
				Msg.parse("<!italic>" + status), lore.subList(lore.size() - 1, lore.size())));
		}
		inv.setItem(CLOSE, item(Material.BARRIER, Msg.parse("<!italic><red>Schließen"), null));
	}

	/** Called from Events for every click in the GUI (already cancelled). */
	public static void click(Player p, Inventory inv, int slot) {
		if (!p.hasPermission(Main.getInstance().getConfig().getString("Vanish.Permissions.Settings"))) {
			p.closeInventory();
			Msg.noPermission(p);
			return;
		}
		int i = -1;
		for (int k = 0; k < SLOTS.length; k++) if (slot == SLOTS[k] || slot == SLOTS[k] + 9) i = k;
		if (slot == CLOSE) {
			p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 1f, 1f);
			p.closeInventory();
		} else if (i >= 0 && i < SETTINGS.length) {
			p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 1f, 1f);
			var cfg = Main.getInstance().getConfig();
			String key = (String) SETTINGS[i][0];
			cfg.set(key, !cfg.getBoolean(key));
			Main.getInstance().saveConfig();
			// Apply suffix change live to players who are already vanished
			if (key.endsWith("EnableSuffix")) for (Player t : Bukkit.getOnlinePlayers()) {
				if (!Main.Vanished.contains(t.getName())) continue;
				if (cfg.getBoolean(key)) Scoreboards.addSuffix(t); else Scoreboards.removeSuffix(t);
			}
			fill(inv);
		}
	}

	public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
		if (!(sender instanceof Player p)) {
			Msg.error(sender, "Dieser Befehl ist nur für Spieler.");
			return true;
		}
		open(p);
		return true;
	}
}
