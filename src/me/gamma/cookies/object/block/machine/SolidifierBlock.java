
package me.gamma.cookies.object.block.machine;


import java.util.ArrayList;
import java.util.List;

import org.bukkit.block.Block;

import me.gamma.cookies.init.Items;
import me.gamma.cookies.object.fluid.Fluid;
import me.gamma.cookies.object.fluid.FluidType;
import me.gamma.cookies.object.recipe.machine.FluidToItemRecipe;
import me.gamma.cookies.object.tile.machine.Solidifier;



public class SolidifierBlock extends AbstractItemGenerationMachineBlock<SolidifierBlock, Solidifier> {

	public SolidifierBlock(MachineTier tier) {
		super(tier);
	}


	@Override
	public String getTitle() {
		return this.tier.getName() + " Solidifier";
	}


	@Override
	public String getMachineRegistryName() {
		return "solidifier";
	}


	public List<FluidToItemRecipe> getAllMachineRecipes() {
		List<FluidToItemRecipe> recipes = new ArrayList<>();

		recipes.add(new FluidToItemRecipe("latex_to_rubber", new Fluid(FluidType.LATEX, 100), Items.RUBBER.get(), 200));
		if(this.tier.getTier() > MachineTier.BASIC.getTier()) {

			recipes.add(new FluidToItemRecipe("polyethylene_to_plastic", new Fluid(FluidType.POLYETHYLENE, 100), Items.PLASTIC_SHEET.get(), 200));
			if(this.tier.getTier() > MachineTier.ADVANCED.getTier()) {

				if(this.tier.getTier() > MachineTier.IMPROVED.getTier()) {

				}
			}
		}

		return recipes;
	}


	@Override
	public SolidifierBlock castCustomBlock() {
		return this;
	}


	@Override
	public Solidifier createNewTileEntity(Block block) {
		return new Solidifier(this, block);
	}

}
