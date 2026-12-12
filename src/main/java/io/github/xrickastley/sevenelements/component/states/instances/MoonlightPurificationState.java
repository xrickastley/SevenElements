package io.github.xrickastley.sevenelements.component.states.instances;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Set;

import org.jetbrains.annotations.ApiStatus;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.component.cca.SpecialStatesComponent;
import io.github.xrickastley.sevenelements.component.states.BaseState;
import io.github.xrickastley.sevenelements.component.states.StateTypes;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.element.ElementalAttributes;
import io.github.xrickastley.sevenelements.element.ElementalDamageSource;
import io.github.xrickastley.sevenelements.events.ReactionTriggerContext;
import io.github.xrickastley.sevenelements.events.ReactionTriggered;
import io.github.xrickastley.sevenelements.factory.SevenElementsParticleTypes;
import io.github.xrickastley.sevenelements.registry.ElementalReactionTags;

import net.minecraft.resources.Identifier;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public record MoonlightPurificationState(long startTime, boolean isForced, int properSuccessions) implements BaseState<LivingEntity> {
	public static final Codec<MoonlightPurificationState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		Codec.LONG.fieldOf("StartTime").forGetter(MoonlightPurificationState::startTime),
		Codec.BOOL.fieldOf("IsForced").forGetter(MoonlightPurificationState::isForced),
		ExtraCodecs.NON_NEGATIVE_INT.fieldOf("ProperSuccessions").forGetter(MoonlightPurificationState::properSuccessions)
	).apply(instance, MoonlightPurificationState::new));
	public static final int MAX_DURATION = 200;
	public static final double BASE_MAX_HP_REDUCTION = 0.10;
	public static final double PER_ADDITIONAL_SUCCESSION_INCREASE = 0.08;
	public static final double LUNAR_DAMAGE_EFFICIENCY = 1.00;
	public static final double STANDARD_DAMAGE_EFFICIENCY = 0.65;
	public static final Identifier MAX_HEALTH_MODIFIER_ID = SevenElements.identifier("moonlight_purification/max_hp_reduction");
	private static final int PARTICLE_COUNT = 6;
	private static final Vec3 PARTICLE_POSITION = new Vec3(0, 0.5, 0);
	private static final Vec3 PARTICLE_DELTA = new Vec3(0.125, 0.125, 0.125);
	private static final double PARTICLE_SPEED = 1;
	private static final RandomSource random = RandomSource.create();
	private static final Set<Element> VALID_MOONSIGN_ELEMENTS = Set.of(Element.ELECTRO, Element.DENDRO, Element.GEO);

	public static void apply(LivingEntity entity, boolean isForced) {
		final SpecialStatesComponent states = entity.sevenelements$getSpecialStates();

		if (!states.contains(StateTypes.WILDERNESS))
			return;

		final MoonlightPurificationState moonlightPurification = states.getOrDefault(StateTypes.MOONLIGHT_PURIFICATION, new MoonlightPurificationState(entity.level().getGameTime(), false, 0));

		if (states.contains(StateTypes.MOONLIGHT_PURIFICATION) && (moonlightPurification.isForced || !isForced))
			return;

		final int newSuccessions = isForced
			? moonlightPurification.properSuccessions
			: moonlightPurification.properSuccessions + 1;

		states.set(StateTypes.MOONLIGHT_PURIFICATION, new MoonlightPurificationState(entity.level().getGameTime(), isForced, newSuccessions));
	}

	@ApiStatus.Internal
	public static void applyDamage(LivingEntity entity, ElementalDamageSource source, float amount) {
		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			final AttributeInstance instance = entity.getAttribute(Attributes.MAX_HEALTH);

			instance.removeModifier(MoonlightPurificationState.MAX_HEALTH_MODIFIER_ID);
			instance.addPermanentModifier(new AttributeModifier(MoonlightPurificationState.MAX_HEALTH_MODIFIER_ID, -1.0, Operation.ADD_MULTIPLIED_TOTAL));

			return;
		}

		final SpecialStatesComponent states = entity.sevenelements$getSpecialStates();

		if (!states.contains(StateTypes.WILDERNESS))
			return;

		final ElementalApplication.Builder app = source.getElementalApplication();
		final boolean hasMoonsign = app.getAttributes().contains(ElementalAttributes.MOONSIGN)
			&& MoonlightPurificationState.VALID_MOONSIGN_ELEMENTS.contains(app.getElement());

		if (hasMoonsign && !states.contains(StateTypes.MOONLIGHT_PURIFICATION)) {
			MoonlightPurificationState.apply(entity, true);
			return;
		}

		if (!states.contains(StateTypes.MOONLIGHT_PURIFICATION))
			return;

		final AttributeInstance instance = entity.getAttribute(Attributes.MAX_HEALTH);

		if (!instance.hasModifier(MoonlightPurificationState.MAX_HEALTH_MODIFIER_ID))
			return;

		final AttributeModifier modifier = instance.getModifier(MoonlightPurificationState.MAX_HEALTH_MODIFIER_ID);
		instance.removeModifier(MoonlightPurificationState.MAX_HEALTH_MODIFIER_ID);

		final double maxHealth = instance.getValue();
		final double accountedAmount = hasMoonsign
			? amount * MoonlightPurificationState.LUNAR_DAMAGE_EFFICIENCY
			: amount * MoonlightPurificationState.STANDARD_DAMAGE_EFFICIENCY;
		final double dmgPercentOf = accountedAmount / maxHealth;
		final double finalReduction = source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
			? -1
			: -modifier.amount() + dmgPercentOf;

		instance.addPermanentModifier(
			new AttributeModifier(MoonlightPurificationState.MAX_HEALTH_MODIFIER_ID, -finalReduction, Operation.ADD_MULTIPLIED_TOTAL)
		);
	}

	private static void onReactionTriggered(ReactionTriggerContext context) {
		if (context.reaction().isIn(ElementalReactionTags.LUNAR_REACTION))
			MoonlightPurificationState.apply(context.target(), true);
	}

	public double getOriginalMaxHealth(LivingEntity owner) {
		final AttributeInstance instance = owner.getAttribute(Attributes.MAX_HEALTH);

		return !instance.hasModifier(MoonlightPurificationState.MAX_HEALTH_MODIFIER_ID)
			? owner.getMaxHealth()
			: owner.getMaxHealth() * (1 / -instance.getModifier(MoonlightPurificationState.MAX_HEALTH_MODIFIER_ID).amount());
	}

	@Override
	public void onSet(LivingEntity owner) {
		owner.setHealth(0);

		final AttributeInstance instance = owner.getAttribute(Attributes.MAX_HEALTH);
		final double initialReduction = instance.hasModifier(MoonlightPurificationState.MAX_HEALTH_MODIFIER_ID)
			? -instance.getModifier(MoonlightPurificationState.MAX_HEALTH_MODIFIER_ID).amount()
			: 0.0;
		final double finalReduction = initialReduction + MoonlightPurificationState.BASE_MAX_HP_REDUCTION + (MoonlightPurificationState.PER_ADDITIONAL_SUCCESSION_INCREASE * (this.properSuccessions - 1));

		instance.removeModifier(MoonlightPurificationState.MAX_HEALTH_MODIFIER_ID);
		instance.addPermanentModifier(
			new AttributeModifier(MoonlightPurificationState.MAX_HEALTH_MODIFIER_ID, -finalReduction, Operation.ADD_MULTIPLIED_TOTAL)
		);
	}

	@Override
	public void onRemove(LivingEntity owner) {
		if (owner.sevenelements$getSpecialStates().contains(StateTypes.WILDERNESS))
			return;

		owner
			.getAttribute(Attributes.MAX_HEALTH)
			.removeModifier(MoonlightPurificationState.MAX_HEALTH_MODIFIER_ID);
	}

	@Override
	public void clientTick(LivingEntity owner) {
		final AABB box = owner.getBoundingBox();
		final Vec3 pos = owner.position().add(MoonlightPurificationState.PARTICLE_POSITION.multiply(box.getXsize(), box.getYsize(), box.getZsize()));
		final Level world = owner.level();

		for (int i = 0; i < MoonlightPurificationState.PARTICLE_COUNT; ++i) {
			double randX = random.nextGaussian() * MoonlightPurificationState.PARTICLE_DELTA.x;
			double randY = random.nextGaussian() * MoonlightPurificationState.PARTICLE_DELTA.y;
			double randZ = random.nextGaussian() * MoonlightPurificationState.PARTICLE_DELTA.z;
			double velX = random.nextGaussian() * MoonlightPurificationState.PARTICLE_SPEED;
			double velY = random.nextGaussian() * MoonlightPurificationState.PARTICLE_SPEED;
			double velZ = random.nextGaussian() * MoonlightPurificationState.PARTICLE_SPEED;

			world.addParticle(SevenElementsParticleTypes.CRESCENT_MOON, false, true, pos.x + randX, pos.y + randY, pos.z + randZ, velX, velY, velZ);
		}
	}

	@Override
	public void serverTick(LivingEntity owner) {
		if (this.startTime + MoonlightPurificationState.MAX_DURATION >= owner.level().getGameTime())
			return;

		SpecialStatesComponent.KEY.get(owner).set(StateTypes.MOONLIGHT_PURIFICATION, null);

		owner.setHealth(owner.getMaxHealth());
	}

	static {
		ReactionTriggered.EVENT.register(MoonlightPurificationState::onReactionTriggered);
	}
}
