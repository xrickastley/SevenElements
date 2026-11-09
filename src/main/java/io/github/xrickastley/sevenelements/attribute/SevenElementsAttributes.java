package io.github.xrickastley.sevenelements.attribute;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.jetbrains.annotations.ApiStatus;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.attribute.ElementalDamageModifierRegistry.DamagePhase;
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

	public static final RegistryEntry<EntityAttribute> PHYSICAL_DMG_BONUS = register("physical_dmg_bonus", true, createAttribute("Physical DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> PYRO_DMG_BONUS = register("pyro_dmg_bonus", true, createAttribute("Pyro DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> HYDRO_DMG_BONUS = register("hydro_dmg_bonus", true, createAttribute("Hydro DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> ANEMO_DMG_BONUS = register("anemo_dmg_bonus", true, createAttribute("Anemo DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> ELECTRO_DMG_BONUS = register("electro_dmg_bonus", true, createAttribute("Electro DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> DENDRO_DMG_BONUS = register("dendro_dmg_bonus", true, createAttribute("Dendro DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> CRYO_DMG_BONUS = register("cryo_dmg_bonus", true, createAttribute("Cryo DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> GEO_DMG_BONUS = register("geo_dmg_bonus", true, createAttribute("Geo DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));

	public static final RegistryEntry<EntityAttribute> MELT_DMG_BONUS = register("melt_dmg_bonus", true, createAttribute("Melt DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> VAPORIZE_DMG_BONUS = register("vaporize_dmg_bonus", true, createAttribute("Vaporize DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> ELECTRO_CHARGED_DMG_BONUS = register("electro-charged_dmg_bonus", true, createAttribute("Electro-Charged DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> OVERLOADED_DMG_BONUS = register("overloaded_dmg_bonus", true, createAttribute("Overloaded DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> SUPERCONDUCT_DMG_BONUS = register("superconduct_dmg_bonus", true, createAttribute("Superconduct DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> SHATTER_DMG_BONUS = register("shatter_dmg_bonus", true, createAttribute("Shatter DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> SPREAD_DMG_BONUS = register("spread_dmg_bonus", true, createAttribute("Spread DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> AGGRAVATE_DMG_BONUS = register("aggravate_dmg_bonus", true, createAttribute("Aggravate DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> BURNING_DMG_BONUS = register("burning_dmg_bonus", true, createAttribute("Burning DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> BLOOM_DMG_BONUS = register("bloom_dmg_bonus", true, createAttribute("Bloom DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> SWIRL_DMG_BONUS = register("swirl_dmg_bonus", true, createAttribute("Swirl DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> HYPERBLOOM_DMG_BONUS = register("hyperbloom_dmg_bonus", true, createAttribute("Hyperbloom DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> BURGEON_DMG_BONUS = register("burgeon_dmg_bonus", true, createAttribute("Burgeon DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> LUNAR_REACTION_DMG_BONUS = register("lunar_reaction_dmg_bonus", true, createAttribute("Lunar Reaction DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> LUNAR_CHARGED_DMG_BONUS = register("lunar-charged_dmg_bonus", true, createAttribute("Lunar-Charged DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> LUNAR_BLOOM_DMG_BONUS = register("lunar-bloom_dmg_bonus", true, createAttribute("Lunar-Bloom DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> LUNAR_CRYSTALLIZE_DMG_BONUS = register("lunar-crystallize_dmg_bonus", true, createAttribute("Lunar-Crystallize DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));

	public static final RegistryEntry<EntityAttribute> PHYSICAL_RES = register("physical_res", true, createAttribute("Physical RES%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> PYRO_RES = register("pyro_res", true, createAttribute("Pyro RES%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> HYDRO_RES = register("hydro_res", true, createAttribute("Hydro RES%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> ANEMO_RES = register("anemo_res", true, createAttribute("Anemo RES%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> ELECTRO_RES = register("electro_res", true, createAttribute("Electro RES%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> DENDRO_RES = register("dendro_res", true, createAttribute("Dendro RES%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> CRYO_RES = register("cryo_res", true, createAttribute("Cryo RES%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> GEO_RES = register("geo_res", true, createAttribute("Geo RES%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));

	public static final RegistryEntry<EntityAttribute> ELEVATION = register("elevation", true, createAttribute("Elevation%", 0, 0, Double.POSITIVE_INFINITY));

	public static final RegistryEntry<EntityAttribute> ELEMENTAL_MASTERY = register("elemental_mastery", false, createAttribute("Elemental Mastery", 0, 0, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> CRITICAL_RATE = register("critical_rate", true, createAttribute("CRIT Rate%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> CRITICAL_DAMAGE = register("critical_damage", true, createAttribute("CRIT DMG%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final RegistryEntry<EntityAttribute> SHIELD_STRENGTH = register("shield_strength", true, createAttribute("Shield Strength%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));

	public static void register() {}

	/**
	 * Modifies the provided damage, applying Resistances and DMG Bonus to it.
	 * @param target The target that will receive the DMG.
	 * @param source The {@link ElementalDamageSource} to use in modifying the damage.
	 * @param amount The current amount of DMG being dealt.
	 * @return The modified amount of DMG that should be dealt.
	 * @deprecated
	 */
	@Deprecated(forRemoval = true)
	public static float modifyDamage(LivingEntity target, ElementalDamageSource source, float amount) {
		return ElementalDamageModifierRegistry.modifyDamage(DamagePhase.INITIAL, target, source, amount);
	}

	public static DefaultAttributeContainer.Builder apply(DefaultAttributeContainer.Builder builder) {
		SevenElementsAttributes.ADDED_ATTRIBUTES.forEach(builder::add);

		return builder;
	}

	@SafeVarargs
	public static void addMultiplicativeLikeAttributes(RegistryEntry<EntityAttribute>... attributes) {
		for (final RegistryEntry<EntityAttribute> attribute : attributes)
			SevenElementsAttributes.MULTIPLICATIVE_LIKE_ATTRIBUTES.add(attribute);
	}

	@ApiStatus.Internal
	public static boolean isMultiplicativeLikeAttribute(RegistryEntry<EntityAttribute> attribute) {
		return SevenElementsAttributes.MULTIPLICATIVE_LIKE_ATTRIBUTES.contains(attribute);
	}

	private static RegistryEntry<EntityAttribute> register(String name, boolean isMultiplicativeLike, EntityAttribute attribute) {
		final RegistryEntry<EntityAttribute> entry = Registry.registerReference(Registries.ATTRIBUTE, SevenElements.identifier(name), attribute);

		SevenElementsAttributes.ADDED_ATTRIBUTES.add(entry);

		if (isMultiplicativeLike)
			SevenElementsAttributes.addMultiplicativeLikeAttributes(entry);

		return entry;
	}

	private static EntityAttribute createAttribute(final String name, double base, double min, double max) {
		return new ClampedEntityAttribute(name, base, min, max)
			.setTracked(true);
	}
}
