package de.ivcx.easyvanish;

import org.bukkit.Bukkit;
import org.bukkit.Effect;
import org.bukkit.entity.Player;

import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

public class Vanish {
	
	//control logic for show and hide functions
	public static void toggleVanish (Player sender, Player target) {
		Player t = (Player)target;
		Player s = (Player)sender;
		if(Main.Vanished.contains(t.getName())) {
			Main.Vanished.remove(t.getName());
			Msg.success(s, "<green>Du hast <yellow><name></yellow> wieder sichtbar gemacht.", Placeholder.unparsed("name", t.getName()));
			showPlayer(t);
		} else {
			Main.Vanished.add(t.getName());
			Msg.success(s, "<green>Du hast <yellow><name></yellow> unsichtbar gemacht.", Placeholder.unparsed("name", t.getName()));
			hidePlayer(t);
		}
		if(Main.getInstance().getConfig().getBoolean("Vanish.Settings.EnableParticles") == true) {playVisuals(t);}
		SaveArray.saveVanished();
	}
	
	public static void showPlayer (Player player) {
		Player t = (Player)player;
		t.removeMetadata("vanished", Main.getInstance());
		for (Player all : Bukkit.getOnlinePlayers()) {
			all.showPlayer(t); // deliberately the deprecated no-plugin overload: stable null key, survives /plm reload (plugin overload is keyed per instance)
		}
		Scoreboards.removeSuffix(t); // always remove, even if EnableSuffix was turned off meanwhile
		
	}
	
	public static void hidePlayer (Player player) {
		Player t = (Player)player;
		t.setMetadata("vanished", new org.bukkit.metadata.FixedMetadataValue(Main.getInstance(), true));
		for (Player all : Bukkit.getOnlinePlayers()) {
			if (all.hasPermission(Main.getInstance().getConfig().getString("Vanish.Permissions.SeeVanished"))) {
				all.showPlayer(t);
			} else {
				all.hidePlayer(t);
			}
		}
		Scoreboards.addSuffix(t); // checks EnableSuffix itself
		
		
		
	}
	
	//helper classes
	private static void playVisuals (Player player) {
		Player t = (Player)player;
		for(int i=0;i<=5;i++){
			t.getWorld().playEffect(t.getLocation(), Effect.ENDER_SIGNAL, 0);
		}
	}
	
	
	
	
	

}
