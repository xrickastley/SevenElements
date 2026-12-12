package io.github.xrickastley.sevenelements.element.reaction;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.entity.DendroCoreEntity;

import net.minecraft.world.entity.LivingEntity;

public abstract sealed class AbstractDendroCoreElementalReaction
	extends ElementalReaction
	permits HyperbloomElementalReaction, BurgeonElementalReaction
{
	AbstractDendroCoreElementalReaction(Settings settings) {
		super(settings);
	}

	@Override
	public boolean hasElement(Element element) {
		return false;
	}

	@Override
	public boolean isTriggerable(LivingEntity entity) {
		return entity instanceof final DendroCoreEntity dendroCore && dendroCore.isNormal();
	}

	@Override
	protected ApplicationContext getElementalApplications(ElementComponent component) {
		return ApplicationContext.withDefaulted(component, null, this.triggeringElement);
	}

	@Override
	protected double reduceElementalGauges(ElementalApplication auraElement, ElementalApplication triggeringElement) {
		return 0;
	}

	@Override
	protected void onReaction(LivingEntity target, @Nullable ElementalApplication auraElement, ElementalApplication triggeringElement, double reducedGauge, @Nullable LivingEntity origin) {
		if (!(target instanceof final DendroCoreEntity dendroCore))
			throw new ClassCastException("This reaction may only be triggered on a Dendro Core! Provided entity: " + target);

		this.onReaction(dendroCore, origin);
	}

	protected abstract void onReaction(DendroCoreEntity dendroCore, @Nullable LivingEntity origin);
}
