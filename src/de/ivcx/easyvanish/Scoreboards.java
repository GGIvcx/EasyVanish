package de.ivcx.easyvanish;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Team;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.model.user.User;
import java.util.function.Predicate;

import net.luckperms.api.node.Node;
import net.luckperms.api.node.NodeType;
import net.luckperms.api.node.types.SuffixNode;

public class Scoreboards {

	public static boolean hasLuckPerms() {
		return Bukkit.getPluginManager().isPluginEnabled("LuckPerms");
	}

	public static boolean useLuckPerms() {
		return hasLuckPerms() && Main.getInstance().getConfig().getBoolean("Vanish.Settings.UseLuckPerms");
	}

	public static void addSuffix(Player player) {
		if (!Main.getInstance().getConfig().getBoolean("Vanish.Settings.EnableSuffix")) return;
		if (useLuckPerms()) LP.addSuffix(player);
		else addTeamSuffix(player);
	}

	// removes in both modes so a mode switch never leaves a stale suffix
	public static void removeSuffix(Player player) {
		if (hasLuckPerms()) LP.removeSuffix(player);
		removeTeamSuffix(player);
	}

	private static String teamName(Player player) {
		return "ev_" + player.getUniqueId().toString().substring(0, 8);
	}

	private static void addTeamSuffix(Player player) {
		var board = Bukkit.getScoreboardManager().getMainScoreboard();
		Team team = board.getTeam(teamName(player));
		if (team == null) team = board.registerNewTeam(teamName(player));
		team.suffix(Component.text(" ").append(LegacyComponentSerializer.legacyAmpersand().deserialize(Main.getInstance().getConfig().getString("Vanish.User.Suffix"))));
		team.addEntry(player.getName());
	}

	private static void removeTeamSuffix(Player player) {
		Team team = Bukkit.getScoreboardManager().getMainScoreboard().getTeam(teamName(player));
		if (team != null) team.unregister();
	}

	// LuckPerms is optional: all net.luckperms types live here so this class is never loaded without it (NoClassDefFoundError)
	private static final class LP {

		private static final Predicate<Node> VANISH_SUFFIX = NodeType.SUFFIX.predicate(n -> n.getPriority() == 100);

		static void addSuffix(Player player) {

			// LuckPerms meta is a legacy string
			String suffix = " " + Main.getInstance().getConfig().getString("Vanish.User.Suffix").replaceAll("&([0-9a-fk-orA-FK-OR])", "\u00a7$1");

			User user = Bukkit.getServicesManager().load(LuckPerms.class).getUserManager().getUser(player.getUniqueId());
			if (user == null) {
				return;
			}

			SuffixNode suffixNode = SuffixNode.builder(suffix, 100).build();

			// transient: not persisted
			user.transientData().clear(VANISH_SUFFIX);
			user.transientData().add(suffixNode);
		}

		static void removeSuffix(Player player) {
			User user = Bukkit.getServicesManager().load(LuckPerms.class).getUserManager().getUser(player.getUniqueId());
			if (user == null) {
				return;
			}

			user.transientData().clear(VANISH_SUFFIX);
		}

	}

}
