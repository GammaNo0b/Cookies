
package me.gamma.cookies.object.tile.network.pipes.item;


import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.inventory.ItemStack;

import me.gamma.cookies.object.block.network.pipes.item.ItemDropperPipeBlock;
import me.gamma.cookies.object.tile.network.pipes.Pipe;



public class ItemDropperPipe extends Pipe<ItemPacket, ItemDropperPipe, ItemDropperPipeBlock> {

	public ItemDropperPipe(ItemDropperPipeBlock customBlock, Block block) {
		super(customBlock, block);
	}


	@Override
	protected ItemPacket createPacket() {
		return new ItemPacket();
	}


	@Override
	protected BlockFace handlePacket(ItemPacket packet, BlockFace face) {
		ItemStack stack = packet.getStack();
		return BlockFace.SELF;
	}


	@Override
	public ItemDropperPipe castTileEntity() {
		return this;
	}

}
