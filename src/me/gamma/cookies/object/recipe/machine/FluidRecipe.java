
package me.gamma.cookies.object.recipe.machine;


import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import me.gamma.cookies.object.fluid.Fluid;
import me.gamma.cookies.object.fluid.FluidType;
import me.gamma.cookies.util.FluidUtils;
import me.gamma.cookies.util.collection.MapUtils;



public record FluidRecipe(String identifier, Fluid[] inputs, Fluid[] outputs, int duration) {

	public FluidRecipe(String identifier, Fluid input, Fluid output, int duration) {
		this(identifier, new Fluid[] { input }, new Fluid[] { output }, duration);
	}


	public FluidRecipe(String identifier, Fluid[] inputs, Fluid output, int duration) {
		this(identifier, inputs, new Fluid[] { output }, duration);
	}


	public FluidRecipe(String identifier, Fluid input, Fluid[] outputs, int duration) {
		this(identifier, new Fluid[] { input }, outputs, duration);
	}


	public boolean check(Fluid[] ingredients) {
		return checkInputs(this.inputs, ingredients);
	}


	/**
	 * Checks if the inputs are present in the ingredients.
	 * 
	 * @param inputs      the inputs of the recipe
	 * @param ingredients the available ingredients
	 * @return if enough present
	 */
	public static boolean checkInputs(Fluid[] inputs, Fluid[] ingredients) {
		Map<FluidType, Integer> map = MapUtils.countList(List.of(inputs), Fluid::getType, Fluid::getMillibuckets);
		for(Fluid ingredient : ingredients)
			if(!FluidUtils.isEmpty(ingredient))
				if(map.merge(ingredient.getType(), -ingredient.getMillibuckets(), Integer::sum) < 0)
					return false;
		return true;
	}


	public void removeIngredients(Fluid[] ingredients) {
		removeIngredients(this.inputs, ingredients);
	}
	
	public static void removeIngredients(Fluid[] inputs, Fluid[] ingredients) {
		Map<FluidType, List<Fluid>> ingredientsByType = new HashMap<>();
		for(Fluid ingredient : ingredients)
			if(!FluidUtils.isEmpty(ingredient))
				ingredientsByType.merge(ingredient.getType(), List.of(ingredient), (l1, l2) -> {
					l1.addAll(l2);
					return l1;
				});

		for(Fluid input : inputs) {
			if(FluidUtils.isEmpty(input))
				continue;

			int amount = input.getMillibuckets();
			for(Fluid ingredient : ingredientsByType.getOrDefault(input.getType(), Collections.emptyList())) {
				if(FluidUtils.isEmpty(ingredient))
					continue;

				if(ingredient.getMillibuckets() >= amount) {
					ingredient.addMillibuckets(-amount);
					break;
				} else {
					amount -= ingredient.getMillibuckets();
					ingredient.setMillibuckets(0);
				}
			}
		}
	}

}
