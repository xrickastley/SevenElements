package io.github.xrickastley.sevenelements.attribute;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.jetbrains.annotations.ApiStatus;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.element.ElementalDamageSource;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.ClampedEntityAttribute;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;

public class SevenElementsAttributes {
	private static final List<RegistryEntry<EntityAttribute>> ADDED_ATTRIBUTES = new ArrayList<>();
	private static final Set<RegistryEntry<EntityAttribute>> MULTIPLICATIVE_LIKE_ATTRIBUTES = new HashSet<>();
	private static boolean registered = false;

	public static final RegistryEntry<EntityAttribute> PHYSICAL_DMG_BONUS = register("physical_dmg_bonus", createAttribute("Physical DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> PYRO_DMG_BONUS = register("pyro_dmg_bonus", createAttribute("Pyro DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> HYDRO_DMG_BONUS = register("hydro_dmg_bonus", createAttribute("Hydro DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> ANEMO_DMG_BONUS = register("anemo_dmg_bonus", createAttribute("Anemo DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> ELECTRO_DMG_BONUS = register("electro_dmg_bonus", createAttribute("Electro DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> DENDRO_DMG_BONUS = register("dendro_dmg_bonus", createAttribute("Dendro DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> CRYO_DMG_BONUS = register("cryo_dmg_bonus", createAttribute("Cryo DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> GEO_DMG_BONUS = register("geo_dmg_bonus", createAttribute("Geo DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));

	public static final RegistryEntry<EntityAttribute> PHYSICAL_RES = register("physical_res", createAttribute("Physical RES%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> PYRO_RES = register("pyro_res", createAttribute("Pyro RES%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> HYDRO_RES = register("hydro_res", createAttribute("Hydro RES%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> ANEMO_RES = register("anemo_res", createAttribute("Anemo RES%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> ELECTRO_RES = register("electro_res", createAttribute("Electro RES%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> DENDRO_RES = register("dendro_res", createAttribute("Dendro RES%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> CRYO_RES = register("cryo_res", createAttribute("Cryo RES%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> GEO_RES = register("geo_res", createAttribute("Geo RES%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));

	public static final RegistryEntry<EntityAttribute> ELEVATION = register("elevation", createAttribute("Elevation%", 0, 0, Double.POSITIVE_INFINITY));

	public static final RegistryEntry<EntityAttribute> ELEMENTAL_MASTERY = register("elemental_mastery", createAttribute("Elemental Mastery", 0, 0, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> CRITICAL_RATE = register("critical_rate", createAttribute("CRIT Rate%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> CRITICAL_DAMAGE = register("critical_damage", createAttribute("CRIT DMG%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> SHIELD_STRENGTH = register("shield_strength", createAttribute("Shield Strength%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));

	public static void register() {
		if (registered) return;

		registered = true;
	}

	/**
	 * Modifies the provided damage, applying Resistances and DMG Bonus to it.
	 * @param target The target that will receive the DMG.
	 * @param source The {@link ElementalDamageSource} to use in modifying the damage.
	 * @param amount The current amount of DMG being dealt.
	 * @return The modified amount of DMG that should be dealt.
	 * @deprecated
	 */
	public static float modifyDamage(LivingEntity target, ElementalDamageSource source, float amount) {
		return source
			.getElementalApplication()
			.getElement()
			.getDamageModifier()
			.modifyDamage(target, source, amount);
	}

	public static DefaultAttributeContainer.Builder apply(DefaultAttributeContainer.Builder builder) {
		// do this since Mod Load (registering) is delayed.
		SevenElementsAttributes.register();
		SevenElementsAttributes.ADDED_ATTRIBUTES.forEach(builder::add);

		return builder;
	}

	public static void addMultiplicativeLikeAttributes(List<RegistryEntry<EntityAttribute>> attributes) {
		SevenElementsAttributes.MULTIPLICATIVE_LIKE_ATTRIBUTES.addAll(attributes);
	}

	@ApiStatus.Internal
	public static boolean isMultiplicativeLikeAttribute(RegistryEntry<EntityAttribute> attribute) {
		return SevenElementsAttributes.MULTIPLICATIVE_LIKE_ATTRIBUTES.contains(attribute);
	}

	private static RegistryEntry<EntityAttribute> register(String name, EntityAttribute attribute) {
		final RegistryEntry<EntityAttribute> entry = Registry.registerReference(Registries.ATTRIBUTE, SevenElements.identifier(name), attribute);

		SevenElementsAttributes.ADDED_ATTRIBUTES.add(entry);

		return entry;
	}

	private static EntityAttribute createAttribute(final String name, double base, double min, double max) {
		return new ClampedEntityAttribute(name, base, min, max)
			.setTracked(true);
	}



	static {
		SevenElementsAttributes.addMultiplicativeLikeAttributes(List.of(
			PHYSICAL_DMG_BONUS,
			PYRO_DMG_BONUS,
			HYDRO_DMG_BONUS,
			ANEMO_DMG_BONUS,
			ELECTRO_DMG_BONUS,
			DENDRO_DMG_BONUS,
			CRYO_DMG_BONUS,
			GEO_DMG_BONUS,
			PHYSICAL_RES,
			PYRO_RES,
			HYDRO_RES,
			ANEMO_RES,
			ELECTRO_RES,
			DENDRO_RES,
			CRYO_RES,
			GEO_RES,
			CRITICAL_RATE,
			CRITICAL_DAMAGE,
			SHIELD_STRENGTH
		));
	}
}
