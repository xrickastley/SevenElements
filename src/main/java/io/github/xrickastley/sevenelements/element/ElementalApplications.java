package io.github.xrickastley.sevenelements.element;

import com.mojang.serialization.DynamicOps;

import org.slf4j.Logger;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.exception.ElementalApplicationOperationException.Operation;
import io.github.xrickastley.sevenelements.exception.ElementalApplicationOperationException;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;

public class ElementalApplications {
	private static final Logger LOGGER = SevenElements.sublogger();

	/**
	 * Creates an Elemental Application using Elemental Gauge Units.
	 * @param entity The entity to create an Elemental Application for.
	 * @param element The Element of this Elemental Application.
	 * @param gaugeUnits The amount of Elemental Gauge Units this Elemental Application has.
	 */
	@Deprecated(forRemoval = true)
	public static ElementalApplication gaugeUnits(LivingEntity entity, Element element, double gaugeUnits) {
		return ElementalApplication.create(entity, element, gaugeUnits, true);
	}

	/**
	 * Creates an Elemental Application using Elemental Gauge Units.
	 * @param entity The entity to create an Elemental Application for.
	 * @param element The Element of this Elemental Application.
	 * @param gaugeUnits The amount of Elemental Gauge Units this Elemental Application has.
	 * @param isFromAttack Whether this Elemental Application is from an Elemental Attack.
	 */
	@Deprecated(forRemoval = true)
	public static ElementalApplication gaugeUnits(LivingEntity entity, Element element, double gaugeUnits, boolean isFromAttack) {
		return ElementalApplication.create(entity, element, gaugeUnits, isFromAttack);
	}

	/**
	 * Creates an Elemental Application from an NBT.
	 * @param entity The entity to create an Elemental Application for.
	 * @param nbt The NBT to create the Elemental Application from.
	 * @deprecated Use {@link ElementalApplication#readData(LivingEntity, CompoundTag, long)} instead!
	 */
	@Deprecated(forRemoval = true)
	public static ElementalApplication fromData(LivingEntity entity, Tag nbt) {
		if (!(nbt instanceof final CompoundTag compound))
			throw new ElementalApplicationOperationException(Operation.INVALID_NBT_DATA, null, null);

		final DynamicOps<Tag> nbtOps = entity.level().registryAccess().createSerializationContext(NbtOps.INSTANCE);

		return ElementalApplication.Partial.CODEC
			.parse(nbtOps, compound)
			.resultOrPartial(LOGGER::error)
			.get()
			.create(entity);
	}

	/**
	 * Creates a new Elemental Application Builder.
	 *
	 * <p>A builder is used for creating an Elemental Application without a {@code LivingEntity} to
	 * "own" the Elemental Application as of the moment.
	 *
	 * <p>Once an entity exists, an instance of {@code ElementalApplication} may be created through
	 * {@link ElementalApplication.Builder#build(LivingEntity) Builder#build()}.
	 *
	 * @deprecated Use {@link ElementalApplication#builder()} instead!
	 */
	@Deprecated(forRemoval = true)
	public static ElementalApplication.Builder builder() {
		return ElementalApplication.builder();
	}

	/**
	 * Gets the timer text of a provided {@link ElementalApplication}, or the standard text if
	 * unapplicable.
	 *
	 * @deprecated Use {@link ElementalApplication#getText()} instead!
	 */
	@Deprecated(forRemoval = true)
	public static Component getTimerText(ElementalApplication application) {
		return application.getText();
	}
}
