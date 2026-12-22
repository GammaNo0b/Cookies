
package me.gamma.cookies.object.recipe.machine;


import org.bukkit.inventory.ItemStack;

import me.gamma.cookies.object.fluid.Fluid;



public record FluidToItemRecipe(String identifier, Fluid input, ItemStack result, int duration) {

	public boolean check(Fluid[] ingredients) {
		return FluidRecipe.checkInputs(new Fluid[] { this.input }, ingredients);
	}


	public void removeIngredients(Fluid[] ingredients) {
		FluidRecipe.removeIngredients(new Fluid[] { this.input }, ingredients);
	}

}
