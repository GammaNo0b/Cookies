
package me.gamma.cookies.object.block.machine;


import java.util.ArrayList;
import java.util.List;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.Inventory;

import me.gamma.cookies.object.fluid.Fluid;
import me.gamma.cookies.object.fluid.FluidType;
import me.gamma.cookies.object.list.HeadTextures;
import me.gamma.cookies.object.recipe.machine.FluidRecipe;
import me.gamma.cookies.object.tile.machine.Refinery;
import me.gamma.cookies.util.InventoryUtils;



public class RefineryBlock extends AbstractFluidCraftingMachineBlock<RefineryBlock, Refinery> {

	private int tankCapacity = 0;

	public RefineryBlock() {
		super(null);
	}


	@Override
	public void configure(ConfigurationSection config) {
		super.configure(config);

		this.tankCapacity = config.getInt("tankCapacity", 1000);
	}


	@Override
	public String getTitle() {
		return "§fOil Refinery";
	}


	@Override
	public String getMachineRegistryName() {
		return "oil_refinery";
	}


	@Override
	public String getBlockTexture() {
		return HeadTextures.REFINERY;
	}


	@Override
	public List<FluidRecipe> getAllFluidRecipes() {
		List<FluidRecipe> recipes = new ArrayList<>();
		recipes.add(new FluidRecipe("bio_mass_to_diesel", new Fluid(FluidType.BIO_MASS, 100), new Fluid(FluidType.BIO_DIESEL, 80), 200));
		recipes.add(new FluidRecipe("oil_to_refined_oils", new Fluid(FluidType.CRUDE_OIL, 100), new Fluid[] { new Fluid(FluidType.DIESEL, 10), new Fluid(FluidType.ETHYLENE, 80) }, 200));
		recipes.add(new FluidRecipe("ethylene_to_poly", new Fluid(FluidType.ETHYLENE, 100), new Fluid(FluidType.POLYETHYLENE, 10), 200));
		return recipes;
	}


	@Override
	public int getEnergyLevelSlot() {
		return 39;
	}


	@Override
	public int getRedstoneModeSlot() {
		return 30;
	}


	@Override
	public int getUpgradeSlot() {
		return 12;
	}


	@Override
	public int getBlockFaceConfigSlot() {
		return 3;
	}


	@Override
	public int getProgressSlot() {
		return 21;
	}


	@Override
	public int getInputTanks() {
		return 1;
	}


	@Override
	public int getInputCapacity() {
		return this.tankCapacity;
	}


	@Override
	public TankGui getInputTankGui(int tank) {
		return new TankGui(1 + tank, 1, 1, 4);
	}


	@Override
	public int getOutputTanks() {
		return 3;
	}


	@Override
	public int getOutputCapacity() {
		return this.tankCapacity;
	}


	@Override
	public TankGui getOutputTankGui(int tank) {
		return new TankGui(5 + tank, 1, 1, 4);
	}


	@Override
	public int rows() {
		return 6;
	}


	@Override
	public Inventory createGui(Block block) {
		Inventory gui = InventoryUtils.createBasicInventoryProviderGui(this, block);
		InventoryUtils.fillTopBottom(gui, InventoryUtils.filler(Material.GRAY_STAINED_GLASS_PANE));
		for(int i : new int[] { 9, 11, 18, 21, 27, 30, 36, 39 })
			gui.setItem(i, MachineConstants.INPUT_BORDER_MATERIAL);
		for(int i : new int[] { 14, 17, 23, 26, 32, 35, 41, 44 })
			gui.setItem(i, MachineConstants.OUTPUT_BORDER_MATERIAL);
		return gui;
	}


	@Override
	public RefineryBlock castCustomBlock() {
		return this;
	}


	@Override
	public Refinery createNewTileEntity(Block block) {
		return new Refinery(this, block);
	}

}
