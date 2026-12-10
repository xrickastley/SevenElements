package io.github.xrickastley.sevenelements.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import io.github.xrickastley.sevenelements.component.states.instances.MoonlightPurificationState;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalDamageSource;
import io.github.xrickastley.sevenelements.entity.DendroCoreEntity;
import io.github.xrickastley.sevenelements.interfaces.ILivingEntity;
import io.github.xrickastley.sevenelements.interfaces.IPlayerEntity;
import io.github.xrickastley.sevenelements.networking.ShowElementalDamageS2CPayload;
import io.github.xrickastley.sevenelements.util.BoxUtil;
import io.github.xrickastley.sevenelements.util.TextHelper;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Style;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

@Mixin({ LivingEntity.class, PlayerEntity.class })
public abstract class LivingEntityAndPlayerEntityMixin
	extends Entity
	implements ILivingEntity
{
	public LivingEntityAndPlayerEntityMixin(EntityType<?> type, World world) {
		super(type, world);
		throw new AssertionError();
	}

	@Unique
	private float sevenelements$subdamage;

	@Inject(
		method = "applyDamage",
		at = @At("TAIL")
	)
	private void triggerDendroCoreReactions(final ServerWorld world, final DamageSource source, float amount, CallbackInfo ci) {
		if (!(source instanceof final ElementalDamageSource eds)) return;

		final Element element = eds.getElementalApplication().getElement();

		if (element != Element.PYRO && element != Element.ELECTRO) return;

		this.getEntityWorld()
			.getEntitiesByClass(DendroCoreEntity.class, BoxUtil.multiply(this.getBoundingBox(), 2), dc -> true)
			.forEach(dc -> dc.damage(world, source, 1));
	}

	@Inject(
		method = "applyDamage",
		at = @At("TAIL")
	)
	private void elementDamageHandler(ServerWorld world, DamageSource source, float amount, CallbackInfo ci) {
		if (Float.isInfinite(amount) || amount >= Float.MAX_VALUE)
			return;

		final ElementalDamageSource eds = ElementalDamageSource.create(source);

		MoonlightPurificationState.applyDamage((LivingEntity)(Entity) this, eds, amount);

		if (this.getEntityWorld().isClient() || !source.sevenelements$displayDamage() || (this.sevenelements$subdamage += amount) < 1) return;

		final float wholeDamage = (float) Math.floor(this.sevenelements$subdamage);

		this.sevenelements$subdamage -= wholeDamage;

		final Vec3d pos = TextHelper.getRandomTextPosFor(this);
		final boolean isCrit = source.sevenelements$isCrit()
			|| (source.getAttacker() instanceof final PlayerEntity player && ((IPlayerEntity) player).sevenelements$isCrit(eds));

		final Style style = eds.getElementalApplication().getAttributes().stream().reduce(eds.getElementalApplication().getElement().getTextStyle(), (s, a) -> a.applyStyle(s, eds.getElementalApplication().getElement()), Style::withParent);
		final ShowElementalDamageS2CPayload showElementalDMGPacket = new ShowElementalDamageS2CPayload(pos, wholeDamage, isCrit, style);

		for (final ServerPlayerEntity player : PlayerLookup.tracking(this)) {
			if (player.getId() == this.getId()) continue;

			ServerPlayNetworking.send(player, showElementalDMGPacket);
		}
	}
}
