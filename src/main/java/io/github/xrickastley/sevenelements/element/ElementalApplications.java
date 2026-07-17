package io.github.xrickastley.sevenelements.element;

import io.github.xrickastley.sevenelements.exception.ElementalApplicationOperationException.Operation;
import io.github.xrickastley.sevenelements.exception.ElementalApplicationOperationException;

import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.text.Text;

public class ElementalApplications {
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
	 * @deprecated Use {@link ElementalApplication#readData(LivingEntity, NbtCompound)} instead!
	 */
	@Deprecated(forRemoval = true)
	public static ElementalApplication fromNbt(LivingEntity entity, NbtElement nbt) {
		if (!(nbt instanceof final NbtCompound compound)) throw new ElementalApplicationOperationException(Operation.INVALID_NBT_DATA, null, null);

		return ElementalApplication.readData(entity, compound);
	}

	/**
	 * Creates an Elemental Application from an NBT.
	 * @param entity The entity to create an Elemental Application for.
	 * @param nbt The NBT to create the Elemental Application from.
	 * @param syncedAt The world time this Elemental Application was last synced at.
	 * @deprecated Use {@link ElementalApplication#readData(LivingEntity, NbtCompound, long)} instead!
	 */
	@Deprecated(forRemoval = true)
	public static ElementalApplication fromNbt(LivingEntity entity, NbtElement nbt, long syncedAt) {
		if (!(nbt instanceof final NbtCompound compound)) throw new ElementalApplicationOperationException(Operation.INVALID_NBT_DATA, null, null);

		return ElementalApplication.readData(entity, compound, syncedAt);
	}

	/**
	 * Creates a new Elemental Application Builder. <br> <br>
	 *
	 * A builder is used for creating an Elemental Application without a {@code LivingEntity} to
	 * "own" the Elemental Application as of the moment. <br> <br>
	 *
	 * Once an entity exists, an instance of {@code ElementalApplication} may be created through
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
	public static Text getTimerText(ElementalApplication application) {
		return application.getText();
	}
}
