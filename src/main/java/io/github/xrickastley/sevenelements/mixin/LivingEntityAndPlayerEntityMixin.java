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
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

@Mixin({ LivingEntity.class, Player.class })
public abstract class LivingEntityAndPlayerEntityMixin
	extends Entity
	implements ILivingEntity
{
	public LivingEntityAndPlayerEntityMixin(EntityType<?> type, Level world) {
		super(type, world);
		throw new AssertionError();
	}

	@Unique
	private float sevenelements$subdamage;

	@Inject(
		method = "actuallyHurt",
		at = @At("TAIL")
	)
	private void triggerDendroCoreReactions(final ServerLevel world, final DamageSource source, float amount, CallbackInfo ci) {
		if (!(source instanceof final ElementalDamageSource eds)) return;

		final Element element = eds.getElementalApplication().getElement();

		if (element != Element.PYRO && element != Element.ELECTRO) return;

		this.level()
			.getEntitiesOfClass(DendroCoreEntity.class, BoxUtil.multiply(this.getBoundingBox(), 2), dc -> true)
			.forEach(dc -> dc.hurtServer(world, source, 1));
	}

	@Inject(
		method = "actuallyHurt",
		at = @At("TAIL")
	)
	private void elementDamageHandler(ServerLevel world, DamageSource source, float amount, CallbackInfo ci) {
		if (Float.isInfinite(amount) || amount >= Float.MAX_VALUE)
			return;

		final ElementalDamageSource eds = ElementalDamageSource.create(source);

		MoonlightPurificationState.applyDamage((LivingEntity)(Entity) this, eds, amount);

		if (this.level().isClientSide() || !source.sevenelements$displayDamage() || (this.sevenelements$subdamage += amount) < 1) return;

		final float wholeDamage = (float) Math.floor(this.sevenelements$subdamage);

		this.sevenelements$subdamage -= wholeDamage;

		final Vec3 pos = TextHelper.getRandomTextPosFor(this);
		final boolean isCrit = source.sevenelements$isCrit()
			|| (source.getEntity() instanceof final Player player && ((IPlayerEntity) player).sevenelements$isCrit(eds));

		final Style style = eds.getElementalApplication().getAttributes().stream().reduce(eds.getElementalApplication().getElement().getTextStyle(), (s, a) -> a.applyStyle(s, eds.getElementalApplication().getElement()), Style::applyTo);
		final ShowElementalDamageS2CPayload showElementalDMGPacket = new ShowElementalDamageS2CPayload(pos, wholeDamage, isCrit, style);

		for (final ServerPlayer player : PlayerLookup.tracking(this)) {
			if (player.getId() == this.getId()) continue;

			ServerPlayNetworking.send(player, showElementalDMGPacket);
		}
	}
}
