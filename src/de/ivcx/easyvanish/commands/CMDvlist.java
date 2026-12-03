package de.ivcx.easyvanish.commands;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import de.ivcx.easyvanish.Main;
import de.ivcx.easyvanish.Msg;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

public class CMDvlist implements CommandExecutor{

	/** Marks the vlist GUI so Events can recognise and cancel clicks in it. */
	public static class Holder implements InventoryHolder {
		public Inventory getInventory() { return null; }
	}

	private static ItemStack item(Material m, Component name) {
		ItemStack i = new ItemStack(m);
		ItemMeta meta = i.getItemMeta();
		meta.displayName(name);
		i.setItemMeta(meta);
		return i;
	}

	public boolean onCommand (CommandSender sender, Command cmd, String labels, String[] args) {
		if (!(sender instanceof Player p)) {
			if (Main.Vanished.isEmpty()) {
				Msg.send(sender, "<gray>Keine Spieler sind unsichtbar.");
				return true;
			}
			Msg.send(sender, "<gray>Unsichtbare Spieler <dark_gray>(</dark_gray><yellow><n></yellow><dark_gray>)</dark_gray>:", Placeholder.unparsed("n", String.valueOf(Main.Vanished.size())));
			for (String name : Main.Vanished) Msg.send(sender, "<dark_gray>»</dark_gray> <yellow><name>", Placeholder.unparsed("name", name));
			return true;
		}
		int n = Main.Vanished.size();
		// 7 heads per row + 2 border rows, 3..6 rows; ponytail: more than 28 vanished players are not shown
		int rows = Math.max(3, Math.min(6, (n + 6) / 7 + 2));
		Inventory inv = Bukkit.createInventory(new Holder(), rows * 9, Msg.parse("<dark_gray>Unsichtbare Spieler <gray>(" + n + ")"));

		ItemStack pane = item(Material.GRAY_STAINED_GLASS_PANE, Component.empty());
		for (int i = 0; i < inv.getSize(); i++) inv.setItem(i, pane);

		if (n == 0) {
			inv.setItem(rows / 2 * 9 + 4, item(Material.BARRIER, Msg.parse("<!italic><red>Keine Spieler sind unsichtbar")));
		}
		// heads per row centred: odd count contiguous around column 4, even count with the centre column free
		java.util.Iterator<String> it = Main.Vanished.iterator();
		for (int row = 1; row < rows - 1 && it.hasNext(); row++) {
			int k = Math.min(7, Main.Vanished.size() - (row - 1) * 7);
			for (int j = 0; j < k && it.hasNext(); j++) {
				int col = k % 2 == 1 ? 4 - k / 2 + j : (j < k / 2 ? 4 - k / 2 + j : 5 + j - k / 2);
				String name = it.next();
				ItemStack head = new ItemStack(Material.PLAYER_HEAD);
				SkullMeta meta = (SkullMeta) head.getItemMeta();
				// IfCached: never blocks the main thread on a Mojang lookup for offline names
				org.bukkit.OfflinePlayer owner = Bukkit.getOfflinePlayerIfCached(name);
				if (owner != null) meta.setOwningPlayer(owner);
				meta.displayName(Msg.parse("<!italic><gold><name>", Placeholder.unparsed("name", name)));
				head.setItemMeta(meta);
				inv.setItem(row * 9 + col, head);
			}
		}
		inv.setItem(rows * 9 - 5, item(Material.BARRIER, Msg.parse("<!italic><red>Schließen")));
		p.openInventory(inv);
		return true;
	}
}
