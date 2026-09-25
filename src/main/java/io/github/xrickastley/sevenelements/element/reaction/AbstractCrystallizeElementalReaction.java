package io.github.xrickastley.sevenelements.element.reaction;

import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.entity.CrystallizeShardEntity;
import io.github.xrickastley.sevenelements.entity.SevenElementsEntityType;
import io.github.xrickastley.sevenelements.util.Functions;
import io.github.xrickastley.sevenelements.util.MathHelper2;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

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
		final World world = target.getWorld();

		if (!(world instanceof final ServerWorld serverWorld)) return;

		final Vec3d spawnPos = this.clampToGround(target.getWorld(), MathHelper2.absoluteFromLooking(target, new Vec3d(0, 0, 1)));
		final CrystallizeShardEntity crystallizeShard = new CrystallizeShardEntity(SevenElementsEntityType.CRYSTALLIZE_SHARD, serverWorld, this.shieldElement, this.getReactionStrength(target.getWorld(), origin), origin);

		crystallizeShard.setPosition(spawnPos);
		serverWorld.spawnNewEntityAndPassengers(crystallizeShard);
	}

	private Vec3d clampToGround(World world, Vec3d pos) {
		final BlockPos originPos = MathHelper2.asBlockPos(pos);
		final BlockState blockState = world.getBlockState(originPos);

		final Optional<BlockPos> blockPos = AIR_BLOCKS.contains(blockState.getBlock())
			? MathHelper2.scan(world, originPos, new Vec3i(0, -1, 0), Functions.composePredicate(BlockState::getBlock, AIR_BLOCKS::contains), bp -> bp.getY() >= world.getBottomY()).map(bp -> bp.add(0, 1, 0))
			: MathHelper2.scan(world, originPos, new Vec3i(0, +1, 0), Functions.composePredicate(BlockState::getBlock, Predicate.not(AIR_BLOCKS::contains)), bp -> bp.getY() <= world.getTopY());

		final BlockPos finalBlockPos = blockPos.orElse(originPos);

		return new Vec3d(pos.x, finalBlockPos.getY(), pos.z);
	}
}
