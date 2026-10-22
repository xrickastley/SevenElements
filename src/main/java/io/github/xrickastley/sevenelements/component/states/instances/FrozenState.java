package io.github.xrickastley.sevenelements.component.states.instances;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.xrickastley.sevenelements.component.cca.SpecialStatesComponent;
import io.github.xrickastley.sevenelements.component.states.BaseState;
import io.github.xrickastley.sevenelements.component.states.StateTypes;
import io.github.xrickastley.sevenelements.effect.SevenElementsStatusEffects;
import io.github.xrickastley.sevenelements.util.codecs.SevenElementsCodecs;

import net.minecraft.entity.EntityPose;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.dynamic.Codecs;
import net.minecraft.util.math.MathHelper;

public record FrozenState(
	boolean hadNoAi,
	boolean wasSilent,
	EntityPose forcePose,
	float forceHeadYaw,
	float forceBodyYaw,
	float forcePitch,
	float forceLimbAngle,
	float forceLimbDistance,
	int ticksFrozen
) implements BaseState<LivingEntity> {
	public static final Codec<FrozenState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		Codec.BOOL.fieldOf("HadNoAi").forGetter(FrozenState::hadNoAi),
		Codec.BOOL.fieldOf("WasSilent").forGetter(FrozenState::wasSilent),
		SevenElementsCodecs.ENTITY_POSE.fieldOf("ForcePose").forGetter(FrozenState::forcePose),
		Codec.FLOAT.fieldOf("ForceHeadYaw").forGetter(FrozenState::forceHeadYaw),
		Codec.FLOAT.fieldOf("ForceBodyYaw").forGetter(FrozenState::forceBodyYaw),
		Codec.FLOAT.fieldOf("ForcePitch").forGetter(FrozenState::forcePitch),
		Codec.FLOAT.fieldOf("ForceLimbAngle").forGetter(FrozenState::forceLimbAngle),
		Codec.FLOAT.fieldOf("ForceLimbDistance").forGetter(FrozenState::forceLimbDistance),
		Codecs.NONNEGATIVE_INT.fieldOf("TicksFrozen").forGetter(FrozenState::ticksFrozen)
	).apply(instance, FrozenState::new));

	public static void freeze(LivingEntity owner) {
		final SpecialStatesComponent states = owner.sevenelements$getSpecialStates();

		if (states.contains(StateTypes.FROZEN))
			return;

		states.set(
			StateTypes.FROZEN,
			new FrozenState(
				owner instanceof final MobEntity mob && mob.isAiDisabled(),
				owner.isSilent(),
				owner.getPose(),
				owner.getHeadYaw(),
				owner.getBodyYaw(),
				owner.getPitch(),
				MathHelper.nextFloat(owner.getRandom(), 0, 0.5f),
				MathHelper.nextFloat(owner.getRandom(), -0.5f, 0.5f),
				owner.getFrozenTicks()
			)
		);
		
		owner.setSilent(true);

		if (owner instanceof final MobEntity mob) 
			mob.setAiDisabled(true);
	}

	public static void unfreeze(LivingEntity owner) {
		final SpecialStatesComponent states = owner.sevenelements$getSpecialStates();

		if (!states.contains(StateTypes.FROZEN))
			return;

		final FrozenState state = states.get(StateTypes.FROZEN);

		owner.setSilent(state.wasSilent);

		if (owner instanceof final MobEntity mob) mob.setAiDisabled(state.hadNoAi);

		owner.setFrozenTicks(state.ticksFrozen);
		
		states.set(StateTypes.FROZEN, null);
	}

	public void tick(LivingEntity owner) {
		if (!owner.hasStatusEffect(SevenElementsStatusEffects.FROZEN))
			FrozenState.unfreeze(owner);

		owner.setPose(this.forcePose);
		owner.setHeadYaw(this.forceBodyYaw);
		owner.setBodyYaw(this.forceBodyYaw);
		owner.setPitch(this.forcePitch);
	}

	@Override
	public void clientTick(LivingEntity owner) {
		this.tick(owner);
	}

	@Override
	public void serverTick(LivingEntity owner) {
		this.tick(owner);
	}
}
