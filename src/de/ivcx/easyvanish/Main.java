package de.ivcx.easyvanish;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import de.ivcx.easyvanish.commands.CMDvanish;
import de.ivcx.easyvanish.commands.CMDvlist;
import de.ivcx.easyvanish.commands.CMDvsettings;
import de.ivcx.easyvanish.listener.Events;
import de.ivcx.easyvanish.listener.SilentContainers;
import net.kyori.adventure.text.Component;

public class Main extends JavaPlugin{

	private static Main instance;
	private BukkitTask actionBarTask;
	private boolean colorToggle = false;
	private SilentContainers silentContainers;

	public static ArrayList<String> Vanished = new ArrayList<>();
	
	public void onEnable() {
		instance = this;
		migrateOldFolder();
		saveDefaultConfig();

		SaveArray.loadVanished();

		getCommand("v").setExecutor(new CMDvanish());
		getCommand("vanish").setExecutor(new CMDvanish());
		getCommand("vlist").setExecutor(new CMDvlist());
		getCommand("vsettings").setExecutor(new CMDvsettings());

		getServer().getPluginManager().registerEvents(new Events(), this);
		silentContainers = new SilentContainers();
		getServer().getPluginManager().registerEvents(silentContainers, this);

		initConfig();
		if (!Scoreboards.hasLuckPerms() && getConfig().getBoolean("Vanish.Settings.UseLuckPerms")) {
			getLogger().info("LuckPerms not found - the suffix is set via scoreboard.");
		}
		startActionBarRotation();

		for (Player t : Bukkit.getOnlinePlayers()) {
			if (Vanished.contains(t.getName())) {
				Vanish.hidePlayer(t);
			}
		}
	}
	
	public void onDisable() {
		if (silentContainers != null) silentContainers.closeAll();
		SaveArray.saveVanished();
		// stale flag must not survive a reload (onEnable re-sets it)
		for (Player t : Bukkit.getOnlinePlayers()) {
			t.removeMetadata("vanished", this);
			Scoreboards.removeSuffix(t);
		}

		if (actionBarTask != null) {
			actionBarTask.cancel();
		}
	}
	
	public static Main getInstance() {
		return instance;
	}

	private void migrateOldFolder() {
		File oldDir = new File(getDataFolder().getParentFile(), "Vanish");
		for (String f : new String[] {"config.yml", "vanished.yml"}) {
			File src = new File(oldDir, f), dst = new File(getDataFolder(), f);
			if (!src.exists() || dst.exists()) continue;
			try {
				getDataFolder().mkdirs();
				Files.copy(src.toPath(), dst.toPath());
				getLogger().info(f + " was migrated from plugins/Vanish.");
			} catch (IOException e) {
				getLogger().warning(f + " could not be migrated from plugins/Vanish: " + e.getMessage());
			}
		}
	}

	public void initConfig(){
		this.reloadConfig();
		var cfg = getConfig();
		String px = cfg.getString("Vanish.System.Prefix");
		if (px != null) {
			boolean old = px.matches("(?s).*[&\u00a7][0-9a-fk-orA-FK-OR].*") || px.strip().equals("<gold>Vanish</gold> <dark_gray>┃</dark_gray>");
			if (!old && !cfg.contains("prefix", true)) cfg.set("prefix", px.endsWith(" ") ? px : px + " ");
			cfg.set("Vanish.System.Prefix", null);
		}
		if ("&8[&eV&8]".equals(cfg.getString("Vanish.User.Suffix"))) cfg.set("Vanish.User.Suffix", "&8[&6V&8]");
		if ("Du bist unsichtbar!".equals(cfg.getString("Vanish.User.ActionBarMessage"))) cfg.set("Vanish.User.ActionBarMessage", "You are vanished!");
		String[][] perms = {{"Use", "Vanish.use", "easysystems.vanish.use"}, {"UseOnOthers", "Vanish.others", "easysystems.vanish.others"}, {"SeeVanished", "Vanish.seeOthers", "easysystems.vanish.see"}};
		for (String[] m : perms) if (m[1].equals(cfg.getString("Vanish.Permissions." + m[0]))) cfg.set("Vanish.Permissions." + m[0], m[2]);
		this.getConfig().addDefault("prefix", "<gold>EasyVanish</gold> <dark_gray>┃</dark_gray> ");
		this.getConfig().addDefault("Vanish.User.Suffix", "&8[&6V&8]");
		this.getConfig().addDefault("Vanish.User.ActionBarMessage", "You are vanished!");
		this.getConfig().addDefault("Vanish.Settings.EnableParticles", true);
		this.getConfig().addDefault("Vanish.Settings.EnableSuffix", true);
		this.getConfig().addDefault("Vanish.Settings.UseLuckPerms", false);
		this.getConfig().addDefault("Vanish.Settings.EnableActionBar", true);
		this.getConfig().addDefault("Vanish.Settings.EnableItemPickup", false);
		this.getConfig().addDefault("Vanish.Settings.EnableMobTarget", false);
		this.getConfig().addDefault("Vanish.Settings.HideAdvancements", true);
		this.getConfig().addDefault("Vanish.Settings.HideFromServerList", true);
		this.getConfig().addDefault("Vanish.Settings.SilentContainers", true);
		this.getConfig().addDefault("Vanish.Permissions.Use", "easysystems.vanish.use");
		this.getConfig().addDefault("Vanish.Permissions.UseOnOthers", "easysystems.vanish.others");
		this.getConfig().addDefault("Vanish.Permissions.SeeVanished", "easysystems.vanish.see");
		this.getConfig().addDefault("Vanish.Permissions.Settings", "easysystems.vanish.settings");
		this.getConfig().options().copyDefaults(true);
		this.saveConfig();
		// ';' = any of (hides the command from players without rights)
		String use = getConfig().getString("Vanish.Permissions.Use");
		String others = getConfig().getString("Vanish.Permissions.UseOnOthers");
		getCommand("v").setPermission(use + ";" + others);
		getCommand("vanish").setPermission(use + ";" + others);
		getCommand("vlist").setPermission(getConfig().getString("Vanish.Permissions.SeeVanished"));
		getCommand("vsettings").setPermission(getConfig().getString("Vanish.Permissions.Settings"));
		for (String c : new String[] {"v", "vanish", "vlist", "vsettings"}) getCommand(c).permissionMessage(Msg.parse(getConfig().getString("prefix") + "<red>You don't have permission to do that."));
		getLogger().info("config.yml (re)loaded successfully.");
    }

	private void startActionBarRotation() {
		actionBarTask = Bukkit.getScheduler().runTaskTimer(this, () -> {
			if (!getConfig().getBoolean("Vanish.Settings.EnableActionBar")) return;
			String messageString = this.getConfig().getString("Vanish.User.ActionBarMessage");

			String color = colorToggle ? "green" : "dark_green";
			colorToggle = !colorToggle;

			Component bar = Msg.parse("<" + color + ">" + messageString);

			for (String playerName : Vanished) {
				Player player = Bukkit.getPlayer(playerName);
				if (player != null && player.isOnline()) {
					player.sendActionBar(bar);
				}
			}
		}, 0L, 20L);
	}
}