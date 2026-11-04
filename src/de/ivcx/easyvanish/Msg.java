package de.ivcx.easyvanish;

import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

public class Msg {

	private static final MiniMessage MM = MiniMessage.miniMessage();

	public static Component parse(String mm, TagResolver... r) {
		return MM.deserialize(mm, r);
	}

	/** Prefix (from config, MiniMessage) + message. */
	public static void send(CommandSender to, String mm, TagResolver... r) {
		to.sendMessage(MM.deserialize(Main.getInstance().getConfig().getString("prefix") + mm, r));
	}

	public static void success(CommandSender to, String mm, TagResolver... r) {
		send(to, mm, r);
		sound(to, Sound.ENTITY_EXPERIENCE_ORB_PICKUP);
	}

	public static void error(CommandSender to, String mm, TagResolver... r) {
		send(to, mm, r);
		sound(to, Sound.ENTITY_VILLAGER_NO);
	}

	public static void noPermission(CommandSender to) {
		error(to, "<red>Dafür hast du keine Berechtigung.");
	}

	private static void sound(CommandSender to, Sound s) {
		if (to instanceof Player p) p.playSound(p.getLocation(), s, 1f, 1f);
	}
}
