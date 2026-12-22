
package me.gamma.cookies.object.fluid;


import java.util.HashMap;
import java.util.Map;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import me.gamma.cookies.init.Items;
import me.gamma.cookies.object.item.AbstractCustomItem;
import me.gamma.cookies.util.ItemUtils;



public class UniversalMatter {

	private static final Map<Material, Integer> vanillaValues = new HashMap<>();
	private static final Map<AbstractCustomItem, Integer> customValues = new HashMap<>();

	public static void init() {

	}


	public static int getUniversalMatterValue(ItemStack stack) {
		if(ItemUtils.isEmpty(stack))
			return 0;

		if(ItemUtils.isCustomItem(stack)) {
			AbstractCustomItem item = Items.getCustomItemFromStack(stack);
			if(item == null)
				return 0;

			return customValues.getOrDefault(item, 0);
		}

		return vanillaValues.getOrDefault(stack.getType(), 0);
	}
	
	public static interface MatterConversion {
		
	}

}
