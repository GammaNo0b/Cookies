
package me.gamma.cookies.object.tile.machine;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;

import me.gamma.cookies.object.block.machine.AbstractFluidGeneratingMachineBlock.TankGui;
import me.gamma.cookies.object.block.machine.SolidifierBlock;
import me.gamma.cookies.object.fluid.Fluid;
import me.gamma.cookies.object.fluid.FluidConsumer;
import me.gamma.cookies.object.fluid.FluidProvider;
import me.gamma.cookies.object.fluid.FluidType;
import me.gamma.cookies.object.gui.BlockFaceConfig.Config;
import me.gamma.cookies.object.recipe.machine.FluidToItemRecipe;
import me.gamma.cookies.util.ItemUtils;
import me.gamma.cookies.util.PersistentDataUtils;
import me.gamma.cookies.util.collection.PersistentDataObject;



public class Solidifier extends AbstractItemGenerationMachine<Solidifier, SolidifierBlock> implements FluidConsumer {

	private static final String KEY_TANK = "tank";
	private static final String KEY_RESULT = "results";
	private static final String KEY_LAST_RECIPE = "lastrecipe";

	private static final int TANK_CAPACITY = 4000;

	private byte fluidInputAccessFlags = 0x3F;

	private Fluid tank = new Fluid(FluidType.EMPTY);

	protected final Map<String, FluidToItemRecipe> recipes = new HashMap<>();

	private FluidToItemRecipe lastRecipe = null;
	private ItemStack result = null;

	public Solidifier(SolidifierBlock customBlock, Block block) {
		super(customBlock, block);

		for(FluidToItemRecipe recipe : customBlock.getAllMachineRecipes())
			this.recipes.put(recipe.identifier(), recipe);
	}


	@Override
	public boolean load(Chunk chunk, PersistentDataObject data) {
		if(!super.load(chunk, data))
			return false;

		FluidConsumer.super.load(chunk, data);

		PersistentDataUtils.getFluid(data, KEY_TANK, this.tank);

		this.result = PersistentDataUtils.getItemStack(data, KEY_RESULT);

		String lastRecipeStr = data.getString(KEY_LAST_RECIPE);
		this.lastRecipe = this.recipes.get(lastRecipeStr);

		return true;
	}


	@Override
	public boolean save(Chunk chunk, PersistentDataObject data) {
		if(!super.save(chunk, data))
			return false;

		FluidConsumer.super.save(chunk, data);

		PersistentDataUtils.setFluid(data, KEY_TANK, this.tank);

		PersistentDataUtils.setItemStack(data, KEY_RESULT, this.result);

		if(this.lastRecipe != null)
			data.setString(KEY_LAST_RECIPE, this.lastRecipe.identifier());

		return true;
	}


	@Override
	public void listBlockFaceProperties(List<Config> configs) {
		configs.add(this.createFluidInputBlockFaceConfig());
		super.listBlockFaceProperties(configs);
	}


	@Override
	protected Material getProgressMaterial(double progress) {
		return Material.BUCKET;
	}


	@Override
	public List<FluidProvider> getFluidInputs() {
		return List.of(FluidProvider.fromFluid(this.tank));
	}


	@Override
	public byte getFluidInputAccessFlags() {
		return this.fluidInputAccessFlags;
	}


	@Override
	public void setFluidInputAccessFlags(byte flags) {
		this.fluidInputAccessFlags = flags;
	}


	@Override
	public int[] getOutputSlots() {
		return new int[] { 15, 16, 24, 25, 33, 34, 42, 43 };
	}


	@Override
	public void tick() {
		this.tryPullFluid();
		super.tick();
	}


	protected void updateTank() {
		AbstractFluidGeneratingMachine.updateTank(this.getInventory(), new TankGui(1, 2, 1, 4), this.tank, TANK_CAPACITY);
	}


	private int checkRecipe(FluidToItemRecipe recipe) {
		if(!recipe.check(new Fluid[] { this.tank }))
			return 0;

		this.consumeFluidInputs(List.of(recipe.input()));
		this.result = recipe.result();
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

		for(FluidToItemRecipe recipe : this.recipes.values()) {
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

		List<ItemStack> singleton = new ArrayList<>(1);
		singleton.add(this.result);
		while(!this.storeItemOutputs(singleton))
			if(!this.tryPushItems())
				return false;

		if(singleton.isEmpty()) {
			this.result = null;
			return true;
		}

		this.result = singleton.get(0);
		if(ItemUtils.isEmpty(this.result)) {
			this.result = null;
			return true;
		}

		return false;
	}


	@Override
	public Solidifier castTileEntity() {
		return this;
	}

}
