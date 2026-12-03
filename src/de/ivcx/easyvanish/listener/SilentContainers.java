package de.ivcx.easyvanish.listener;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Chest;
import org.bukkit.block.Container;
import org.bukkit.block.DoubleChest;
import org.bukkit.block.Lockable;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import de.ivcx.easyvanish.Main;
import de.ivcx.easyvanish.Msg;
import net.kyori.adventure.text.Component;

/**
 * Silent containers for vanished players. Paper has no API to open a real container without
 * ContainerOpenersCounter (lid, sound, sculk vibration, trapped chest signal), so the player gets a
 * virtual copy. Every change is written through to the real container (before each click, one tick after it and on
 * close), only while the real container is still exactly as last written, so it never lags more than a tick. Hoppers
 * are blocked meanwhile; anyone else opening, breaking, exploding or pushing it closes the copy first.
 * Ender chests are per player: the player's own ender chest is opened directly (no lid animation via API).
 */
public class SilentContainers implements Listener {

	/** Holder of a virtual copy; remembers what the real container looked like when it was opened. */
	static class Holder implements InventoryHolder {
		final Block block;
		final Material material;
		final List<Block> blocks;
		final Player player;
		/** Real contents as of the last write-through. */
		ItemStack[] snap;
		Inventory inv;
		Holder(Player player, Block block, List<Block> blocks, ItemStack[] snap) {
			this.player = player; this.block = block; this.material = block.getType(); this.blocks = blocks; this.snap = snap;
		}
		public Inventory getInventory() { return inv; }
	}

	private final List<Holder> open = new ArrayList<>();

	private static boolean enabled() {
		return Main.getInstance().getConfig().getBoolean("Vanish.Settings.SilentContainers");
	}

	/** Blocks (both halves for double chests) behind a real container inventory. */
	private static List<Block> blocks(Inventory inv) {
		InventoryHolder h = inv.getHolder(false);
		if (h instanceof DoubleChest d) {
			List<Block> l = new ArrayList<>();
			if (d.getLeftSide(false) instanceof BlockState s) l.add(s.getBlock());
			if (d.getRightSide(false) instanceof BlockState s) l.add(s.getBlock());
			return l;
		}
		return h instanceof BlockState s ? List.of(s.getBlock()) : List.of();
	}

	private boolean locked(List<Block> bl) {
		if (open.isEmpty() || bl.isEmpty()) return false;
		for (Holder h : open) for (Block b : bl) if (h.blocks.contains(b)) return true;
		return false;
	}

	/** Current real inventory of the opened container, or null if it was broken/replaced. */
	private static Inventory real(Holder h) {
		if (h.block.getType() != h.material) return null;
		return h.block.getState(false) instanceof Container c ? c.getInventory() : null;
	}

	private static boolean isContainer(Material m) {
		return m == Material.CHEST || m == Material.TRAPPED_CHEST || m == Material.BARREL
			|| m == Material.ENDER_CHEST || Tag.SHULKER_BOXES.isTagged(m);
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void onInteract(PlayerInteractEvent e) {
		Block b = e.getClickedBlock();
		if (e.getAction() != Action.RIGHT_CLICK_BLOCK || b == null || !isContainer(b.getType())) return;
		Player p = e.getPlayer();
		if (!Main.Vanished.contains(p.getName()) || !enabled() || e.useInteractedBlock() == Event.Result.DENY) return;
		// Spectators already open silently in vanilla; sneaking with an item in hand means "place a block"
		if (p.getGameMode() == GameMode.SPECTATOR) return;
		if (p.isSneaking() && (!p.getInventory().getItemInMainHand().isEmpty() || !p.getInventory().getItemInOffHand().isEmpty())) return;

		Material m = b.getType();
		if (m == Material.ENDER_CHEST) {
			e.setCancelled(true); // the off-hand pass is cancelled too
			if (e.getHand() == org.bukkit.inventory.EquipmentSlot.HAND) p.openInventory(p.getEnderChest());
			return;
		}
		if (!(b.getState(false) instanceof Container c)) return;
		// Locked (key needed) or blocked chests: leave to vanilla, which handles/denies them
		if (c instanceof Lockable l && l.isLocked()) return;
		Inventory real = c.getInventory();
		List<Block> bl = blocks(real);
		if (bl.isEmpty()) bl = List.of(b);
		if (c instanceof Chest) for (Block x : bl) if (x.getRelative(0, 1, 0).getType().isOccluding()) return;

		e.setCancelled(true);
		if (e.getHand() != org.bukkit.inventory.EquipmentSlot.HAND) return;
		if (!real.getViewers().isEmpty() || locked(bl)) {
			Msg.error(p, "<red>Dieser Behälter ist gerade in Benutzung.");
			return;
		}
		ItemStack[] snap = clone(real.getContents());
		Holder h = new Holder(p, b, bl, snap);
		Component title = c.customName() != null ? c.customName() : Component.translatable(
			m == Material.BARREL ? "container.barrel" : Tag.SHULKER_BOXES.isTagged(m) ? "container.shulkerBox"
			: real.getSize() > 27 ? "container.chestDouble" : "container.chest");
		h.inv = m == Material.BARREL ? org.bukkit.Bukkit.createInventory(h, InventoryType.BARREL, title)
			: Tag.SHULKER_BOXES.isTagged(m) ? org.bukkit.Bukkit.createInventory(h, InventoryType.SHULKER_BOX, title)
			: org.bukkit.Bukkit.createInventory(h, real.getSize(), title);
		h.inv.setContents(clone(snap.clone()));
		open.add(h);
		if (p.openInventory(h.inv) == null) open.remove(h); // open cancelled by another plugin
	}

	/** Writes the copy into the real container if that is still exactly as last synced. False = real container changed/gone. */
	private boolean sync(Holder h) {
		if (!open.contains(h)) return false;
		Inventory r = real(h);
		if (r == null || !Arrays.equals(r.getContents(), h.snap)) return false;
		// Shulker boxes must not nest (the shulker menu already refuses them; this is the safety net)
		if (Tag.SHULKER_BOXES.isTagged(h.material)) {
			List<ItemStack> back = new ArrayList<>();
			for (int i = 0; i < h.inv.getSize(); i++) {
				ItemStack it = h.inv.getItem(i);
				if (it != null && Tag.SHULKER_BOXES.isTagged(it.getType())) { back.add(it.clone()); h.inv.setItem(i, null); }
			}
			give(h.player, back);
		}
		r.setContents(h.inv.getContents());
		h.snap = clone(r.getContents());
		return true;
	}

	private static ItemStack[] clone(ItemStack[] a) {
		for (int i = 0; i < a.length; i++) if (a[i] != null) a[i] = a[i].clone();
		return a;
	}

	private static int count(ItemStack[] a, ItemStack t) {
		int n = 0;
		for (ItemStack x : a) if (x != null && x.isSimilar(t)) n += x.getAmount();
		return n;
	}

	/** Net items in c beyond snap (counted per item kind, not per slot), i.e. what was put in since the last sync. */
	static List<ItemStack> added(ItemStack[] snap, ItemStack[] c) {
		List<ItemStack> kinds = new ArrayList<>(), out = new ArrayList<>();
		for (ItemStack it : c) if (it != null && !it.isEmpty() && kinds.stream().noneMatch(it::isSimilar)) kinds.add(it);
		for (ItemStack t : kinds) {
			for (int d = count(c, t) - count(snap, t); d > 0; ) {
				ItemStack s = t.clone();
				s.setAmount(Math.min(d, t.getMaxStackSize()));
				d -= s.getAmount();
				out.add(s);
			}
		}
		return out;
	}

	private static void give(Player p, List<ItemStack> items) {
		for (ItemStack it : items) {
			if (p.isDead()) { p.getWorld().dropItem(p.getLocation(), it); continue; }
			for (ItemStack left : p.getInventory().addItem(it).values()) p.getWorld().dropItem(p.getLocation(), left);
		}
	}

	private void later(Runnable r) {
		org.bukkit.Bukkit.getScheduler().runTask(Main.getInstance(), r);
	}

	/**
	 * Before every click the previous state is written through, and once more one tick after it. If the real container
	 * changed behind our back (should not happen, see the release handlers), the click is refused and the copy closed.
	 */
	private void guard(Holder h, org.bukkit.event.Cancellable e) {
		if (!open.contains(h)) { e.setCancelled(true); return; }
		if (sync(h)) {
			later(() -> { if (open.contains(h) && !sync(h)) h.player.closeInventory(); });
			return;
		}
		e.setCancelled(true);
		later(() -> {
			if (!open.contains(h)) return;
			h.player.closeInventory();
			Msg.error(h.player, "<red>Der Behälter wurde verändert und wird geschlossen.");
		});
	}

	@EventHandler(priority = EventPriority.LOWEST)
	public void onClick(InventoryClickEvent e) {
		if (e.getView().getTopInventory().getHolder(false) instanceof Holder h) guard(h, e);
	}

	@EventHandler(priority = EventPriority.LOWEST)
	public void onDrag(InventoryDragEvent e) {
		if (e.getView().getTopInventory().getHolder(false) instanceof Holder h) guard(h, e);
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onClose(InventoryCloseEvent e) {
		if (!(e.getInventory().getHolder(false) instanceof Holder h) || !open.contains(h)) return;
		// Normal case: final write-through. If the real container changed/broke meanwhile, everything up to the
		// last sync is already in it; only hand back what was put into the copy since then (net, per item kind)
		List<ItemStack> back = sync(h) ? List.of() : added(h.snap, e.getInventory().getContents());
		open.remove(h);
		give(h.player, back);
	}

	/** Closes (and thereby writes back) every copy of these blocks, so others see the real contents. */
	private void release(List<Block> bl) {
		if (open.isEmpty() || bl.isEmpty()) return;
		for (Holder h : new ArrayList<>(open)) for (Block b : bl) if (h.blocks.contains(b)) { h.player.closeInventory(); break; }
	}

	/** Called from Main.onDisable so copies are written back before the listener goes away. */
	public void closeAll() {
		for (Holder h : new ArrayList<>(open)) h.player.closeInventory();
	}

	// Someone else opens, breaks, blows up or pushes the container: close the copy first instead of blocking them,
	// which would reveal that somebody invisible is using it
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onOpen(InventoryOpenEvent e) {
		if (!(e.getInventory().getHolder(false) instanceof Holder)) release(blocks(e.getInventory()));
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onBreak(BlockBreakEvent e) { release(List.of(e.getBlock())); }

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onExplode(EntityExplodeEvent e) { release(e.blockList()); }

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onBlockExplode(BlockExplodeEvent e) { release(e.blockList()); }

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPistonExtend(BlockPistonExtendEvent e) { release(e.getBlocks()); }

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPistonRetract(BlockPistonRetractEvent e) { release(e.getBlocks()); }

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onEntityChange(EntityChangeBlockEvent e) { release(List.of(e.getBlock())); }

	// Hoppers, droppers, hopper minecarts: blocked while a copy is open (otherwise every transfer would close it)
	@EventHandler(ignoreCancelled = true)
	public void onMove(InventoryMoveItemEvent e) {
		if (open.isEmpty()) return;
		if (locked(blocks(e.getSource())) || locked(blocks(e.getDestination()))) e.setCancelled(true);
	}
}
