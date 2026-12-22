
package me.gamma.cookies.object.block;


import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import me.gamma.cookies.object.list.HeadTextures;
import me.gamma.cookies.object.tile.Chute;



public class ChuteBlock extends AbstractCustomTileBlock<ChuteBlock, Chute> {

	@Override
	public String getIdentifier() {
		return "chute";
	}


	@Override
	public String getBlockTexture() {
		return HeadTextures.CHUTE;
	}


	@Override
	public boolean onBlockRightClick(Player player, Block block, ItemStack stack, PlayerInteractEvent event) {
		if(!super.onBlockRightClick(player, block, stack, event))
			return false;

		Chute chute = this.getTileEntity(block);
		if(chute == null)
			return true;

		chute.removeItem(player);

		return true;
	}


	@Override
	public ChuteBlock castCustomBlock() {
		return this;
	}


	@Override
	public Chute createNewTileEntity(Block block) {
		return new Chute(this, block);
	}

}
