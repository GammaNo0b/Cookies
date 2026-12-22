
package me.gamma.cookies.feature;


import org.bukkit.Material;
import org.bukkit.SoundGroup;
import org.bukkit.block.Block;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.util.Vector;

import me.gamma.cookies.util.Utils;
import me.gamma.cookies.util.core.MinecraftBlockHelper;



public class ProjectilesBreakGlassFeature extends SimpleCookieListener {

	public ProjectilesBreakGlassFeature() {
		super("projectiles_break_glass");
	}


	private boolean isFragileBlock(Block block) {
		Material material = block.getType();
		return material.name().contains("GLASS");
	}


	@EventHandler
	public void onProjectileHit(ProjectileHitEvent event) {
		if(!this.enabled)
			return;

		Block block = event.getHitBlock();
		if(block == null)
			return;

		if(!this.isFragileBlock(block))
			return;

		if(!(event.getEntity() instanceof AbstractArrow arrow))
			return;

		event.setCancelled(true);

		SoundGroup group = MinecraftBlockHelper.getSoundGroup(block);
		if(group != null)
			block.getWorld().playSound(block.getLocation(), group.getBreakSound(), group.getVolume(), group.getPitch());
		block.breakNaturally();

		final Vector velocity = arrow.getVelocity();
		Utils.runLater(() -> {
			arrow.setVelocity(velocity);
		});
	}

}
