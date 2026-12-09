package io.github.xrickastley.sevenelements;

import io.github.xrickastley.sevenelements.component.ElementalAttributeComponent;
import io.github.xrickastley.sevenelements.component.ElementalAttunementComponent;
import io.github.xrickastley.sevenelements.component.ElementalInfusionComponent;
import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
import io.github.xrickastley.sevenelements.component.cca.ElementComponentImpl;
import io.github.xrickastley.sevenelements.component.cca.SpecialStatesComponentImpl;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

import dev.onyxstudios.cca.api.v3.component.ComponentRegistry;
import dev.onyxstudios.cca.api.v3.component.TransientComponent;
import dev.onyxstudios.cca.api.v3.entity.EntityComponentFactoryRegistry;
import dev.onyxstudios.cca.api.v3.entity.EntityComponentInitializer;
import dev.onyxstudios.cca.api.v3.item.ItemComponentFactoryRegistry;
import dev.onyxstudios.cca.api.v3.item.ItemComponentInitializer;

public class SevenElementsCCAComponents implements EntityComponentInitializer, ItemComponentInitializer {
	@Override
	public void registerEntityComponentFactories(EntityComponentFactoryRegistry registry) {
		registry.registerFor(LivingEntity.class, ElementComponent.KEY, ElementComponentImpl::new);
		registry.registerFor(LivingEntity.class, ComponentRegistry.getOrCreate(SevenElements.identifier("frozen_effect"), TransientComponent.class), a -> new TransientComponent.SimpleImpl() {});

		registry
			.beginRegistration(Entity.class, SpecialStatesComponentImpl.KEY)
			.impl(SpecialStatesComponentImpl.class)
			.end(SpecialStatesComponentImpl::new);
	}

	@Override
	public void registerItemComponentFactories(ItemComponentFactoryRegistry registry) {
		registry.register(i -> true, ElementalAttunementComponent.KEY, ElementalAttunementComponent::new);
		registry.register(i -> true, ElementalAttributeComponent.KEY, ElementalAttributeComponent::new);
		registry.register(i -> true, ElementalInfusionComponent.KEY, ElementalInfusionComponent::new);
	}
}
