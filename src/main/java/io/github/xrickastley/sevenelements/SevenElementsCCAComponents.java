package io.github.xrickastley.sevenelements;

import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.TransientComponent;
import org.ladysnake.cca.api.v3.entity.EntityComponentFactoryRegistry;
import org.ladysnake.cca.api.v3.entity.EntityComponentInitializer;
import org.ladysnake.cca.api.v3.item.ItemComponentInitializer;
import org.ladysnake.cca.api.v3.item.ItemComponentMigrationRegistry;

import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
import io.github.xrickastley.sevenelements.component.cca.ElementComponentImpl;
import io.github.xrickastley.sevenelements.component.cca.SpecialStatesComponentImpl;
import io.github.xrickastley.sevenelements.factory.SevenElementsComponents;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class SevenElementsCCAComponents implements EntityComponentInitializer, ItemComponentInitializer {
	@Override
	public void registerEntityComponentFactories(EntityComponentFactoryRegistry registry) {
		registry.registerFor(LivingEntity.class, ElementComponent.KEY, ElementComponentImpl::new);
		registry.registerFor(LivingEntity.class, ComponentRegistry.getOrCreate(SevenElements.identifier("frozen_effect"), TransientComponent.class), TransientComponentImpl::new);

		registry
			.beginRegistration(Entity.class, SpecialStatesComponentImpl.KEY)
			.impl(SpecialStatesComponentImpl.class)
			.end(SpecialStatesComponentImpl::new);
	}

	@Override
	public void registerItemComponentMigrations(ItemComponentMigrationRegistry registry) {
		registry.registerMigration(SevenElements.identifier("elemental_infusion"), SevenElementsComponents.ELEMENTAL_INFUSION_COMPONENT);
	}

	private static class TransientComponentImpl extends TransientComponent.SimpleImpl {
		public TransientComponentImpl(Entity owner) {}
	}
}
