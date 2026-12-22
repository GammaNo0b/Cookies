
package me.gamma.cookies.object.block.machine;


import me.gamma.cookies.object.tile.machine.AbstractFluidGeneratingMachine;



public abstract class AbstractFluidGeneratingMachineBlock<B extends AbstractFluidGeneratingMachineBlock<B, T>, T extends AbstractFluidGeneratingMachine<T, B>> extends AbstractProcessingMachineBlock<B, T> {

	public AbstractFluidGeneratingMachineBlock(MachineTier tier) {
		super(tier);
	}


	/**
	 * Returns the number of output tanks.
	 * 
	 * @return the number of output tanks
	 */
	public abstract int getOutputTanks();

	/**
	 * Returns the capacity of the output tanks.
	 * 
	 * @return the capacity of the output tanks
	 */
	public abstract int getOutputCapacity();

	/**
	 * Returns the tank gui for the output tank with the given index.
	 * 
	 * @param tank the tank index
	 * @return the tank gui
	 */
	public abstract TankGui getOutputTankGui(int tank);

	public static record TankGui(int column, int columns, int row, int rows) {}

}
