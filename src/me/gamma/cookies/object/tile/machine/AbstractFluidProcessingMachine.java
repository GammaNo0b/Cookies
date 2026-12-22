
package me.gamma.cookies.object.tile.machine;


import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.Chunk;
import org.bukkit.block.Block;
import org.bukkit.inventory.Inventory;

import me.gamma.cookies.object.block.machine.AbstractFluidGeneratingMachineBlock.TankGui;
import me.gamma.cookies.object.block.machine.AbstractFluidProcessingMachineBlock;
import me.gamma.cookies.object.fluid.Fluid;
import me.gamma.cookies.object.fluid.FluidConsumer;
import me.gamma.cookies.object.fluid.FluidProvider;
import me.gamma.cookies.object.fluid.FluidType;
import me.gamma.cookies.object.gui.BlockFaceConfig.Config;
import me.gamma.cookies.util.ArrayUtils;
import me.gamma.cookies.util.PersistentDataUtils;
import me.gamma.cookies.util.collection.PersistentDataObject;



public abstract class AbstractFluidProcessingMachine<T extends AbstractFluidProcessingMachine<T, B>, B extends AbstractFluidProcessingMachineBlock<B, T>> extends AbstractFluidGeneratingMachine<T, B> implements FluidConsumer {

	private byte fluidInputAccessFlags = 0x3F;

	protected final Fluid[] inputTanks;

	public AbstractFluidProcessingMachine(B customBlock, Block block) {
		super(customBlock, block);

		this.inputTanks = ArrayUtils.generate(customBlock.getInputTanks(), _ -> new Fluid(FluidType.EMPTY), Fluid[]::new);
	}


	@Override
	public boolean load(Chunk chunk, PersistentDataObject data) {
		if(!super.load(chunk, data))
			return false;

		FluidConsumer.super.load(chunk, data);

		for(int i = 0; i < this.inputTanks.length; ++i)
			PersistentDataUtils.getFluid(data, "fluidinput" + i, this.inputTanks[i]);

		return true;
	}


	@Override
	public boolean save(Chunk chunk, PersistentDataObject data) {
		if(!super.save(chunk, data))
			return false;

		FluidConsumer.super.save(chunk, data);

		for(int i = 0; i < this.inputTanks.length; ++i)
			PersistentDataUtils.setFluid(data, "fluidinput" + i, this.inputTanks[i]);

		return true;
	}


	@Override
	public void listBlockFaceProperties(List<Config> configs) {
		configs.add(this.createFluidInputBlockFaceConfig());
		super.listBlockFaceProperties(configs);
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
	public List<FluidProvider> getFluidInputs() {
		return Arrays.stream(this.inputTanks).map(fluid -> FluidProvider.fromFluid(fluid, this.customBlock.getInputCapacity())).toList();
	}


	@Override
	public void tick() {
		this.tryPullFluid();
		super.tick();
	}


	@Override
	protected void updateTanks() {
		super.updateTanks();

		Inventory gui = this.getInventory();
		for(int i = 0; i < this.customBlock.getInputTanks(); ++i) {
			TankGui tankGui = this.customBlock.getInputTankGui(i);
			updateTank(gui, tankGui, this.inputTanks[i], this.customBlock.getInputCapacity());
		}
	}


	/**
	 * Returns a map of useable fluids.
	 * 
	 * @param block the block
	 * @return the useable fluids
	 */
	protected Map<FluidType, Integer> getUseableFluids() {
		Map<FluidType, Integer> fluids = new HashMap<>();

		for(FluidProvider provider : this.getFluidInputs()) {
			if(provider.isEmpty())
				continue;

			fluids.merge(provider.getType(), provider.amount(), Integer::sum);
		}

		return fluids;
	}

}
