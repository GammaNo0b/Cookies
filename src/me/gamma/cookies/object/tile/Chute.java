
package me.gamma.cookies.object.tile;


import java.util.List;

import org.bukkit.Chunk;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.BoundingBox;

import me.gamma.cookies.object.Provider;
import me.gamma.cookies.object.block.ChuteBlock;
import me.gamma.cookies.object.item.ItemConsumer;
import me.gamma.cookies.object.item.ItemProvider;
import me.gamma.cookies.object.item.ItemSupplier;
import me.gamma.cookies.util.ItemUtils;
import me.gamma.cookies.util.PersistentDataUtils;
import me.gamma.cookies.util.collection.Holder;
import me.gamma.cookies.util.collection.PersistentDataObject;



public class Chute extends AbstractCustomTileEntity<Chute, ChuteBlock> implements ItemConsumer, ItemSupplier {

	private static final String KEY_STORED = "stored";
	private static final String KEY_COOLDOWN = "cooldown";

	private static final int COOLDOWN = 10;

	private final ItemProvider itemProvider = ItemProvider.fromHolder(Holder.create(() -> this.stored, s -> { this.stored = s; }));
	private ItemStack stored;
	private int cooldown = 0;

	public Chute(ChuteBlock customBlock, Block block) {
		super(customBlock, block);
	}


	@Override
	public boolean load(Chunk chunk, PersistentDataObject data) {
		if(!super.load(chunk, data))
			return false;

		this.stored = PersistentDataUtils.getItemStack(data, KEY_STORED);
		this.cooldown = data.getInteger(KEY_COOLDOWN, 0);

		return true;
	}


	@Override
	public boolean save(Chunk chunk, PersistentDataObject data) {
		if(!super.save(chunk, data))
			return false;

		PersistentDataUtils.setItemStack(data, KEY_STORED, this.stored);
		data.setInteger(KEY_COOLDOWN, this.cooldown);

		return true;
	}


	@Override
	public byte getItemInputAccessFlags() {
		return 0x3F;
	}


	@Override
	public void setItemInputAccessFlags(byte flags) {}


	@Override
	public byte getItemOutputAccessFlags() {
		return 0x3F;
	}


	@Override
	public void setItemOutputAccessFlags(byte flags) {}


	public void removeItem(Player player) {
		ItemUtils.giveItemToPlayer(player, this.stored);
		this.stored = null;
	}


	@Override
	public boolean isTicking() {
		return true;
	}


	@Override
	public void tick() {
		if(this.cooldown > 0) {
			--this.cooldown;
			return;
		}

		boolean worked = false;

		// push
		if(!ItemUtils.isEmpty(this.stored)) {
			Block down = this.getBlock().getRelative(BlockFace.DOWN);
			ItemConsumer consumer = ItemConsumer.getItemConsumer(down);
			if(consumer != null) {
				int n = this.stored.getAmount();
				this.stored = consumer.addStack(this.stored);
				if(n > this.stored.getAmount())
					worked = true;
			} else if(down.isEmpty()) {
				down.getWorld().dropItem(down.getLocation().add(0.5D, 0.75D, 0.5D), this.stored);
				this.stored = null;
				worked = true;
			}
		}

		// pull
		if(ItemUtils.isEmpty(this.stored)) {
			Block top = this.getBlock().getRelative(BlockFace.UP);
			ItemSupplier supplier = ItemSupplier.getItemSupplier(top);
			if(supplier != null) {
				this.stored = supplier.removeItem();
				if(!ItemUtils.isEmpty(this.stored))
					worked = true;
			} else if(top.isEmpty()) {
				for(Entity entity : top.getWorld().getNearbyEntities(BoundingBox.of(this.getBlock(), top))) {
					if(entity instanceof Item item) {
						this.stored = item.getItemStack();
						item.remove();
						worked = true;
						break;
					}
				}
			}
		}

		if(worked)
			this.cooldown = COOLDOWN;
	}


	@Override
	public List<Provider<ItemStack>> getItemInputs() {
		return List.of(this.itemProvider);
	}


	@Override
	public List<Provider<ItemStack>> getItemOutputs() {
		return List.of(this.itemProvider);
	}


	@Override
	public Chute castTileEntity() {
		return this;
	}

}
