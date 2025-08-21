package bone_meal_sugar_cane;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.ParticleUtil;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldEvents;

public class BoneMealSugarCane implements ModInitializer {
	public static final String MOD_ID = "bone_meal_sugar_cane";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
			ItemStack item = player.getStackInHand(hand);
			BlockPos blockPos = hitResult.getBlockPos();
			BlockState block = world.getBlockState(blockPos);

			if (block.isOf(Blocks.SUGAR_CANE) && item.isOf(Items.BONE_MEAL)) {
				while (world.getBlockState(blockPos.down()).isOf(Blocks.SUGAR_CANE)) {
					blockPos = blockPos.down();
				}

				final int MAX_HEIGHT = 3;

				int height = 1;
				while (world.getBlockState(blockPos.up(height)).isOf(Blocks.SUGAR_CANE) && height < MAX_HEIGHT) {
					height++;
				}

				if (height >= 3) {
					return ActionResult.PASS;
				}

				for (int i = 0; i < 3; i++) {
					world.setBlockState(blockPos.up(i), Blocks.SUGAR_CANE.getDefaultState());
				}

				if (!world.isClient) {
					world.syncWorldEvent(WorldEvents.BONE_MEAL_USED, hitResult.getBlockPos(), 15);
				} else {
					ParticleUtil.spawnParticlesAround(world, hitResult.getBlockPos(), 15, ParticleTypes.HAPPY_VILLAGER);
				}

				item.decrementUnlessCreative(1, player);

				return ActionResult.SUCCESS;
			}

			return ActionResult.PASS;
		});

	}
}