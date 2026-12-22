
package me.gamma.cookies.object.tile.machine;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;

import me.gamma.cookies.object.block.machine.AbstractFluidCraftingMachineBlock;
import me.gamma.cookies.object.fluid.Fluid;
import me.gamma.cookies.object.recipe.machine.FluidRecipe;
import me.gamma.cookies.util.FluidUtils;
import me.gamma.cookies.util.ItemBuilder;
import me.gamma.cookies.util.PersistentDataUtils;
import me.gamma.cookies.util.collection.PersistentDataObject;



public abstract class AbstractFluidCraftingMachine<T extends AbstractFluidCraftingMachine<T, B>, B extends AbstractFluidCraftingMachineBlock<B, T>> extends AbstractFluidProcessingMachine<T, B> {

	private static final String KEY_RESULTS = "results";
	private static final String KEY_LAST_RECIPE = "lastrecipe";

	protected final Map<String, FluidRecipe> recipes = new HashMap<>();

	private FluidRecipe lastRecipe = null;
	private final List<Fluid> results = new ArrayList<>();

	public AbstractFluidCraftingMachine(B customBlock, Block block) {
		super(customBlock, block);

		for(FluidRecipe recipe : customBlock.getFluidRecipes(block))
			this.recipes.put(recipe.identifier(), recipe);
	}


	@Override
	public boolean load(Chunk chunk, PersistentDataObject data) {
		if(!super.load(chunk, data))
			return false;

		List<PersistentDataObject> robjs = data.getObjectList(KEY_RESULTS);
		if(robjs != null) {
			for(PersistentDataObject robj : robjs) {
				Fluid fluid = PersistentDataUtils.loadFluid(robj);
				if(!FluidUtils.isEmpty(fluid))
					this.results.add(fluid);
			}
		}

		String lastRecipeStr = data.getString(KEY_LAST_RECIPE);
		this.lastRecipe = this.recipes.get(lastRecipeStr);

		return true;
	}


	@Override
	public boolean save(Chunk chunk, PersistentDataObject data) {
		if(!super.save(chunk, data))
			return false;

		List<PersistentDataObject> robjs = new ArrayList<>();
		if(!this.results.isEmpty()) {
			for(Fluid fluid : this.results) {
				if(!FluidUtils.isEmpty(fluid)) {
					PersistentDataObject robj = new PersistentDataObject(data.getAdapterContext());
					PersistentDataUtils.saveFluid(robj, fluid);
					robjs.add(robj);
				}
			}
		}
		data.setObjectList(KEY_RESULTS, robjs);

		if(this.lastRecipe != null)
			data.setString(KEY_LAST_RECIPE, this.lastRecipe.identifier());

		return true;
	}


	@Override
	public void setupInventory(Inventory inventory) {
		super.setupInventory(inventory);
		inventory.setItem(this.customBlock.getRecipesSlot(), new ItemBuilder(Material.KNOWLEDGE_BOOK).setName("§bMachine Recipes").build());
	}


	@Override
	public boolean onMainInventoryInteract(Player player, Inventory gui, InventoryClickEvent event) {
		if(!super.onMainInventoryInteract(player, gui, event))
			return false;

		int slot = event.getSlot();
		if(slot == this.customBlock.getRecipesSlot()) {
			// History.add(player, new StaticInventoryTask(gui));
			// FluidRecipeBook.openBook(player, this.customBlock);
		}

		return true;
	}


	private int checkRecipe(FluidRecipe recipe) {
		if(!recipe.check(this.inputTanks))
			return 0;

		this.consumeFluidInputs(List.of(recipe.inputs()));

		this.results.clear();
		for(Fluid output : recipe.outputs())
			if(!FluidUtils.isEmpty(output))
				this.results.add(output);

		return recipe.duration();
	}


	@Override
	protected int createNextProcess() {
		super.createNextProcess();

		if(this.lastRecipe != null) {
			int duration = this.checkRecipe(this.lastRecipe);
			if(duration > 0)
				return duration;
		}

		for(FluidRecipe recipe : this.recipes.values()) {
			int duration = this.checkRecipe(recipe);
			if(duration > 0) {
				this.lastRecipe = recipe;
				return duration;
			}
		}

		return 0;
	}


	@Override
	protected boolean finishProcess() {
		super.finishProcess();

		while(!this.storeOutputs(this.results))
			if(!this.tryPushFluid())
				return false;

		while(this.tryPushFluid());

		this.results.removeIf(FluidUtils::isEmpty);

		return true;
	}

}
