package de.ivcx.easyvanish.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import de.ivcx.easyvanish.Main;
import de.ivcx.easyvanish.Msg;
import de.ivcx.easyvanish.Vanish;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

public class CMDvanish implements CommandExecutor{
	
	public boolean onCommand (CommandSender sender, Command cmd, String labels, String[] args) {
		if(cmd.getName().equalsIgnoreCase("v")||cmd.getName().equalsIgnoreCase("vanish")) {
			if (sender instanceof Player) {
				Player p = (Player)sender;
				if(args.length == 0){
					if (!p.hasPermission(Main.getInstance().getConfig().getString("Vanish.Permissions.Use"))) {Msg.noPermission(p); return true;}
					Vanish.toggleVanish(p, p);
				} else if(args.length == 1){
					if (!p.hasPermission(Main.getInstance().getConfig().getString("Vanish.Permissions.UseOnOthers"))) {Msg.noPermission(p); return true;}
						if(args[0].equalsIgnoreCase("help") || args[0].equalsIgnoreCase("?")) {
							Msg.send(p, "<gray><yellow>/vanish</yellow> toggles your own vanish.");
							Msg.send(p, "<gray><yellow>/vanish <player></yellow> toggles another player.");
						} else {
							Player target = Bukkit.getPlayer(args[0]);
							if(target != null){
								Vanish.toggleVanish(p, target);
							} else {Msg.error(p, "<red>Player <yellow><name></yellow> was not found.", Placeholder.unparsed("name", args[0]));}
						}
				} else { 
					Msg.error(p, "<red>Usage: <yellow>/vanish [player]");
				}
				 
			} else {
				Msg.send(sender, "<red>This command is for players only.");
			}
		}
		return true;
	}
}
