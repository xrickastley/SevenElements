package io.github.xrickastley.sevenelements.element.reaction;

import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.entity.CrystallizeShardEntity;
import io.github.xrickastley.sevenelements.entity.SevenElementsEntityType;
import io.github.xrickastley.sevenelements.util.MathHelper2;
import io.github.xrickastley.sevenelements.util.Predicates;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public abstract sealed class AbstractCrystallizeElementalReaction
	extends ElementalReaction
	permits PyroCrystallizeElementalReaction, HydroCrystallizeElementalReaction, ElectroCrystallizeElementalReaction, CryoCrystallizeElementalReaction, FrozenCrystallizeElementalReaction
{
	private static final Set<Block> AIR_BLOCKS = Set.of(Blocks.AIR, Blocks.CAVE_AIR, Blocks.VOID_AIR);

	private final Element shieldElement;

	AbstractCrystallizeElementalReaction(Settings settings) {
		this(settings.type(Type.SHIELD), settings.getAuraElement());
	}

	AbstractCrystallizeElementalReaction(Settings settings, Element shieldElement) {
		super(
			settings
				.reactionCoefficient(1.0)
		);

		this.shieldElement = shieldElement;
	}

	@Override
	protected void onReaction(LivingEntity target, ElementalApplication auraElement, ElementalApplication triggeringElement, double reducedGauge, @Nullable LivingEntity origin) {
		if (!(target.level() instanceof final ServerLevel world)) return;

		final Vec3 spawnPos = this.clampToGround(world, MathHelper2.absoluteFromLooking(target, new Vec3(0, 0, 1)));
		final CrystallizeShardEntity crystallizeShard = new CrystallizeShardEntity(SevenElementsEntityType.CRYSTALLIZE_SHARD, world, this.shieldElement, this.getReactionStrength(world, origin), origin);

		crystallizeShard.setPos(spawnPos);
		world.tryAddFreshEntityWithPassengers(crystallizeShard);
	}

	private Vec3 clampToGround(Level world, Vec3 pos) {
		final BlockPos originPos = MathHelper2.asBlockPos(pos);
		final BlockState blockState = world.getBlockState(originPos);

		final Optional<BlockPos> blockPos = AIR_BLOCKS.contains(blockState.getBlock())
			? MathHelper2.scan(world, originPos, new Vec3i(0, -1, 0), Predicates.map(BlockState::getBlock, AIR_BLOCKS::contains), bp -> bp.getY() >= world.getMinY()).map(bp -> bp.offset(0, 1, 0))
			: MathHelper2.scan(world, originPos, new Vec3i(0, +1, 0), Predicates.map(BlockState::getBlock, Predicate.not(AIR_BLOCKS::contains)), bp -> bp.getY() <= world.getMaxY());

		final BlockPos finalBlockPos = blockPos.orElse(originPos);

		return new Vec3(pos.x, finalBlockPos.getY(), pos.z);
	}
}
