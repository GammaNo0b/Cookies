
package me.gamma.cookies.object.block.machine;


import java.util.List;

import org.bukkit.block.Block;
import org.bukkit.persistence.PersistentDataHolder;

import me.gamma.cookies.init.Blocks;
import me.gamma.cookies.object.recipe.machine.FluidRecipe;
import me.gamma.cookies.object.tile.machine.AbstractFluidCraftingMachine;



public abstract class AbstractFluidCraftingMachineBlock<B extends AbstractFluidCraftingMachineBlock<B, T>, T extends AbstractFluidCraftingMachine<T, B>> extends AbstractFluidProcessingMachineBlock<B, T> {

	public AbstractFluidCraftingMachineBlock(MachineTier tier) {
		super(tier);
	}


	/**
	 * Returns the list of fluid recipes for the given block.
	 * 
	 * @param block the block position
	 * @return the list of recipes
	 */
	public List<FluidRecipe> getFluidRecipes(Block block) {
		return this.getAllFluidRecipes();
	}


	/**
	 * Returns the list of all fluid recipes machines this block can offer.
	 * 
	 * @return the list of recipes
	 */
	public abstract List<FluidRecipe> getAllFluidRecipes();


	/**
	 * Returns the slot to store the recipe book button.
	 * 
	 * @return the slot
	 */
	public int getRecipesSlot() {
		return MachineConstants.RECIPES_SLOT;
	}


	/**
	 * Checks if the given {@link PersistentDataHolder} is a crafting machine.
	 * 
	 * @param holder the holder
	 * @return if the holder is a crafting machine
	 */
	public static boolean isFluidCraftingMachine(PersistentDataHolder holder) {
		return Blocks.getCustomBlockFromHolder(holder) instanceof AbstractFluidCraftingMachineBlock;
	}

}
