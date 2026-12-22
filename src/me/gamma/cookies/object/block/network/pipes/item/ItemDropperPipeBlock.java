
package me.gamma.cookies.object.block.network.pipes.item;


import org.bukkit.block.Block;

import me.gamma.cookies.object.block.network.pipes.PipeBlock;
import me.gamma.cookies.object.list.HeadTextures;
import me.gamma.cookies.object.tile.network.pipes.item.ItemDropperPipe;
import me.gamma.cookies.object.tile.network.pipes.item.ItemPacket;



public class ItemDropperPipeBlock extends PipeBlock<ItemPacket, ItemDropperPipeBlock, ItemDropperPipe> {

	@Override
	public String getIdentifier() {
		return "item_dropper_pipe";
	}


	@Override
	public String getBlockTexture() {
		return HeadTextures.ITEM_DROPPER_PIPE;
	}


	@Override
	public ItemDropperPipeBlock castCustomBlock() {
		return this;
	}


	@Override
	public ItemDropperPipe createNewTileEntity(Block block) {
		return new ItemDropperPipe(this, block);
	}

}
