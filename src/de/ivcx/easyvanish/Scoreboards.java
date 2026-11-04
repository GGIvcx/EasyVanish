package de.ivcx.easyvanish;

import org.bukkit.entity.Player;

import net.luckperms.api.model.user.User;
import java.util.function.Predicate;

import net.luckperms.api.node.Node;
import net.luckperms.api.node.NodeType;
import net.luckperms.api.node.types.SuffixNode;

public class Scoreboards {

	private static final Predicate<Node> VANISH_SUFFIX = NodeType.SUFFIX.predicate(n -> n.getPriority() == 100);

	public static void addSuffix(Player player) {
		
		if (Main.getInstance().getConfig().getBoolean("Vanish.Settings.EnableSuffix") == false) {
			return;
		}
		
		// Get suffix from config
		// Allowed legacy exception: LuckPerms meta is a legacy string, so & codes become section codes as before
		String suffix = " " + Main.getInstance().getConfig().getString("Vanish.User.Suffix").replaceAll("&([0-9a-fk-orA-FK-OR])", "\u00a7$1");

		// Get LuckPerms user
		User user = Main.getLuckPerms().getUserManager().getUser(player.getUniqueId());
		if (user == null) {
			return;
		}

		// Create suffix node with priority 100
		SuffixNode suffixNode = SuffixNode.builder(suffix, 100).build();

		// Transient: not persisted, replaces any old text at priority 100
		user.transientData().clear(VANISH_SUFFIX);
		user.transientData().add(suffixNode);
	}

	public static void removeSuffix(Player player) {
		User user = Main.getLuckPerms().getUserManager().getUser(player.getUniqueId());
		if (user == null) {
			return;
		}

		user.transientData().clear(VANISH_SUFFIX);
	}

}
