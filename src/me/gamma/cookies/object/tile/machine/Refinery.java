
package me.gamma.cookies.object.tile.machine;


import org.bukkit.Material;
import org.bukkit.block.Block;

import me.gamma.cookies.object.block.machine.RefineryBlock;



public class Refinery extends AbstractFluidCraftingMachine<Refinery, RefineryBlock> {

	public Refinery(RefineryBlock customBlock, Block block) {
		super(customBlock, block);
	}


	@Override
	protected Material getProgressMaterial(double progress) {
		return progress < 0.75D ? Material.BUCKET : Material.WATER_BUCKET;
	}


	@Override
	public Refinery castTileEntity() {
		return this;
	}

}
