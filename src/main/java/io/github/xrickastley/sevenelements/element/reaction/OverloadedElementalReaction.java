package io.github.xrickastley.sevenelements.element.reaction;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.attribute.ElementalDamageModifier.ModifierType;
import io.github.xrickastley.sevenelements.attribute.SevenElementsAttributes;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.element.ElementalDamageSource;
import io.github.xrickastley.sevenelements.element.InternalCooldownContext;
import io.github.xrickastley.sevenelements.factory.SevenElementsGameRules;
import io.github.xrickastley.sevenelements.registry.SevenElementsDamageTypes;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.NonEntityDamagingExplosion;
import io.github.xrickastley.sevenelements.util.TextHelper;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion.DestructionType;
import net.minecraft.world.explosion.ExplosionBehavior;

public class OverloadedElementalReaction extends ElementalReaction {
	OverloadedElementalReaction() {
		super(
			new Settings(SevenElements.identifier("overloaded"), TextHelper.reaction("reaction.seven-elements.overloaded", Colors.OVERLOADED))
				.reactionConsumption(1.0)
				.reactionCoefficient(2.75)
				.auraElement(Element.PYRO, 2)
				.triggeringElement(Element.ELECTRO, 3)
				.reactionBonusAttributes(SevenElementsAttributes.OVERLOADED_DMG_BONUS)
				.reversible()
		);
	}

	@Override
	protected void onReaction(LivingEntity target, ElementalApplication auraElement, ElementalApplication triggeringElement, double reducedGauge, @Nullable LivingEntity origin) {
		final World world = target.getWorld();

		if (world.isClient) return;

		final double x = target.getX();
		final double y = target.getY();
		final double z = target.getZ();
		final float power = 3;

		final NonEntityDamagingExplosion explosion = new NonEntityDamagingExplosion(
			world,
			null,
			new ExplosionBehavior(),
			x,
			y,
			z,
			power,
			world.getGameRules().getBoolean(SevenElementsGameRules.OVERLOADED_EXPLOSIONS_CREATE_FIRE),
			world.getGameRules().getBoolean(SevenElementsGameRules.OVERLOADED_EXPLOSIONS_DAMAGE_BLOCKS)
				? DestructionType.DESTROY
				: DestructionType.KEEP
		);

		explosion.collectBlocksAndPushEntities();
		explosion.affectWorld(world.isClient);
		explosion
			.getAffectedEntities()
			.forEach(e -> damage(e, origin));

		//  Sync the explosion effect to the client if the explosion is created on the server
		if (!(world instanceof ServerWorld serverWorld)) return;

		if (!explosion.shouldDestroy()) explosion.clearAffectedBlocks();

		for (ServerPlayerEntity serverPlayerEntity : serverWorld.getPlayers()) {
			if (serverPlayerEntity.squaredDistanceTo(x, y, z) >= 4096.0) continue;

			serverPlayerEntity.networkHandler.sendPacket(
				new ExplosionS2CPacket(
					x,
					y,
					z,
					power,
					explosion.getAffectedBlocks(),
					explosion.getAffectedPlayers().get(serverPlayerEntity),
					explosion.getDestructionType(),
					explosion.getParticle(),
					explosion.getEmitterParticle(),
					explosion.getSoundEvent()
				)
			);
		}
	}

	private void damage(Entity entity, @Nullable Entity origin) {
		if (!(entity instanceof final LivingEntity target)) return;

		final ElementalDamageSource source = new ElementalDamageSource(
			target
				.getDamageSources()
				.create(SevenElementsDamageTypes.OVERLOADED, origin),
			ElementalApplication.builder()
				.element(Element.PYRO)
				.gaugeUnits(0),
			InternalCooldownContext.ofNone(target)
		).disableModifierTypes(ModifierType.DMG_BONUS);

		final float amount = target == origin || (origin != null && origin.isTeammate(target))
			? 0
			: this.getReactionStrength(target.getWorld(), origin);

		target.damage(source, amount);
	}
}
