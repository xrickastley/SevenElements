package io.github.xrickastley.sevenelements.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.renderer.genshin.SpecialEffectsRenderer;
import io.github.xrickastley.sevenelements.util.ClientConfig;
import io.github.xrickastley.sevenelements.util.Consumers;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {
	public LivingEntityMixin(final EntityType<? extends LivingEntity> entityType, final Level world) {
		super(entityType, world);
		throw new AssertionError();
	}

	@Inject(
		method = "tick",
		at = @At("TAIL")
	)
	public void addEffectRendering(CallbackInfo ci) {
		// Sanity check for isClient in case
		if (!this.level().isClientSide() || !ClientConfig.getEffectRenderType().allowsNormalEffects() || !SpecialEffectsRenderer.shouldRender(this)) return;

		final ElementComponent component = ElementComponent.KEY.get(this);

		component
			.getPrioritizedElements()
			.forEach(Consumers.map(ElementalApplication::getElement, Consumers.with(Element::renderEffects, (LivingEntity)(Entity) this)));
	}
}
