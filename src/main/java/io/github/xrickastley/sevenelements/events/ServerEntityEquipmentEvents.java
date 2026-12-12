package io.github.xrickastley.sevenelements.events;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public final class ServerEntityEquipmentEvents {
	/**
	 * Called when an item inside an equipment slot is removed.
	 */
	public static final Event<EquipmentRemoved> REMOVED = EventFactory.createArrayBacked(EquipmentRemoved.class,
		listeners -> (entity, slot, stack) -> {
			for (final EquipmentRemoved listener : listeners) listener.onEquipmentRemoved(entity, slot, stack);
		}
	);

	/**
	 * Called when an item inside an equipment slot is applied.
	 */
	public static final Event<EquipmentApplied> APPLIED = EventFactory.createArrayBacked(EquipmentApplied.class,
		listeners -> (entity, slot, stack) -> {
			for (final EquipmentApplied listener : listeners) listener.onEquipmentApplied(entity, slot, stack);
		}
	);

	@FunctionalInterface
	public interface EquipmentRemoved {
		void onEquipmentRemoved(LivingEntity entity, EquipmentSlot slot, ItemStack stack);
	}

	@FunctionalInterface
	public interface EquipmentApplied {
		void onEquipmentApplied(LivingEntity entity, EquipmentSlot slot, ItemStack stack);
	}
}
