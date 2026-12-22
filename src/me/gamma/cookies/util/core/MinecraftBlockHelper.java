
package me.gamma.cookies.util.core;


import org.bukkit.SoundGroup;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.CraftSoundGroup;
import org.bukkit.craftbukkit.block.CraftBlockState;



public class MinecraftBlockHelper {

	/**
	 * Returns the {@link SoundGroup} of the given {@link Block}.
	 * 
	 * @param block the block
	 * @return the sound group
	 */
	public static SoundGroup getSoundGroup(Block block) {
		if(!(block.getState() instanceof CraftBlockState state))
			return null;

		return CraftSoundGroup.getSoundGroup(state.getHandle().getSoundType());
	}

}
