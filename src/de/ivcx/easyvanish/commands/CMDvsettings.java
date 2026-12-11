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
		{"Vanish.Settings.EnableParticles", "Particles", Material.BLAZE_POWDER,
			"Ender particles when a player", "vanishes or reappears."},
		{"Vanish.Settings.EnableSuffix", "Suffix", Material.NAME_TAG,
			"Adds the configured suffix", "to vanished players."},
		{"Vanish.Settings.UseLuckPerms", "LuckPerms suffix", Material.WRITABLE_BOOK,
			"Sets the suffix via LuckPerms", "instead of a scoreboard team."},
		{"Vanish.Settings.EnableActionBar", "Action bar", Material.OAK_SIGN,
			"Shows vanished players the", "action bar text from the config."},
		{"Vanish.Settings.EnableItemPickup", "Item pickup", Material.HOPPER,
			"Vanished players can pick up", "items from the ground."},
		{"Vanish.Settings.EnableMobTarget", "Mob targeting", Material.ZOMBIE_HEAD,
			"Mobs can target and attack", "vanished players."},
		{"Vanish.Settings.HideAdvancements", "Hide advancements", Material.KNOWLEDGE_BOOK,
			"Vanished players get no advancements", "and no chat announcements."},
		{"Vanish.Settings.HideFromServerList", "Hide from server list", Material.COMPASS,
			"Hides vanished players in the", "server list and player count."},
		{"Vanish.Settings.SilentContainers", "Silent containers", Material.CHEST,
			"Vanished players open chests etc.", "without animation, sound or vibration."},
	};
	private static final int SIZE = 54, CLOSE = 49;
	private static final int[] SLOTS = {9, 11, 13, 15, 17, 28, 30, 32, 34};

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
		Inventory inv = Bukkit.createInventory(new Holder(), SIZE, Msg.parse("<dark_gray>Settings"));
		fill(inv);
		p.openInventory(inv);
	}

	private static void fill(Inventory inv) {
		ItemStack pane = item(Material.GRAY_STAINED_GLASS_PANE, Component.empty(), null);
		for (int i = 0; i < SIZE; i++) inv.setItem(i, pane);
		for (int i = 0; i < SETTINGS.length; i++) {
			String key = (String) SETTINGS[i][0];
			boolean on = Main.getInstance().getConfig().getBoolean(key);
			String status = on ? "<green>Enabled" : "<red>Disabled";
			List<Component> lore = new ArrayList<>();
			for (int l = 3; l < SETTINGS[i].length; l++) lore.add(Msg.parse("<!italic><gray>" + SETTINGS[i][l]));
			lore.add(Component.empty());
			lore.add(Msg.parse("<!italic><gray>Status: " + status));
			lore.add(Msg.parse("<!italic><dark_gray>» <yellow>Click to " + (on ? "disable" : "enable")));
			ItemStack icon = item((Material) SETTINGS[i][2], Msg.parse("<!italic><gold>" + SETTINGS[i][1]), lore);
			if (on) { ItemMeta m = icon.getItemMeta(); m.setEnchantmentGlintOverride(true); icon.setItemMeta(m); }
			inv.setItem(slot(i), icon);
			inv.setItem(slot(i) + 9, item(on ? Material.LIME_DYE : Material.GRAY_DYE,
				Msg.parse("<!italic>" + status), lore.subList(lore.size() - 1, lore.size())));
		}
		inv.setItem(CLOSE, item(Material.BARRIER, Msg.parse("<!italic><red>Close"), null));
	}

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
			if (key.endsWith("EnableSuffix") || key.endsWith("UseLuckPerms")) for (Player t : Bukkit.getOnlinePlayers()) {
				if (!Main.Vanished.contains(t.getName())) continue;
				Scoreboards.removeSuffix(t);
				Scoreboards.addSuffix(t); // no-op while EnableSuffix is off
			}
			if (key.endsWith("UseLuckPerms") && cfg.getBoolean(key) && !Scoreboards.hasLuckPerms())
				Msg.error(p, "<red>LuckPerms is not installed - the suffix is set via scoreboard.");
			fill(inv);
		}
	}

	public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
		if (!(sender instanceof Player p)) {
			Msg.error(sender, "This command is for players only.");
			return true;
		}
		open(p);
		return true;
	}
}
