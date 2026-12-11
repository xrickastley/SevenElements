package io.github.xrickastley.sevenelements.attribute;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.jetbrains.annotations.ApiStatus;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.attribute.ElementalDamageModifierRegistry.DamagePhase;
import io.github.xrickastley.sevenelements.element.ElementalDamageSource;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;

public class SevenElementsAttributes {
	private static final List<Holder<Attribute>> ADDED_ATTRIBUTES = new ArrayList<>();
	private static final Set<Holder<Attribute>> MULTIPLICATIVE_LIKE_ATTRIBUTES = new HashSet<>();

	public static final Holder<Attribute> PHYSICAL_DMG_BONUS = register("physical_dmg_bonus", true, createAttribute("Physical DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> PYRO_DMG_BONUS = register("pyro_dmg_bonus", true, createAttribute("Pyro DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> HYDRO_DMG_BONUS = register("hydro_dmg_bonus", true, createAttribute("Hydro DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> ANEMO_DMG_BONUS = register("anemo_dmg_bonus", true, createAttribute("Anemo DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> ELECTRO_DMG_BONUS = register("electro_dmg_bonus", true, createAttribute("Electro DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> DENDRO_DMG_BONUS = register("dendro_dmg_bonus", true, createAttribute("Dendro DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> CRYO_DMG_BONUS = register("cryo_dmg_bonus", true, createAttribute("Cryo DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> GEO_DMG_BONUS = register("geo_dmg_bonus", true, createAttribute("Geo DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));

	public static final Holder<Attribute> MELT_DMG_BONUS = register("melt_dmg_bonus", true, createAttribute("Melt DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> VAPORIZE_DMG_BONUS = register("vaporize_dmg_bonus", true, createAttribute("Vaporize DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> ELECTRO_CHARGED_DMG_BONUS = register("electro-charged_dmg_bonus", true, createAttribute("Electro-Charged DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> OVERLOADED_DMG_BONUS = register("overloaded_dmg_bonus", true, createAttribute("Overloaded DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> SUPERCONDUCT_DMG_BONUS = register("superconduct_dmg_bonus", true, createAttribute("Superconduct DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> SHATTER_DMG_BONUS = register("shatter_dmg_bonus", true, createAttribute("Shatter DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> SPREAD_DMG_BONUS = register("spread_dmg_bonus", true, createAttribute("Spread DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> AGGRAVATE_DMG_BONUS = register("aggravate_dmg_bonus", true, createAttribute("Aggravate DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> BURNING_DMG_BONUS = register("burning_dmg_bonus", true, createAttribute("Burning DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> BLOOM_DMG_BONUS = register("bloom_dmg_bonus", true, createAttribute("Bloom DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> SWIRL_DMG_BONUS = register("swirl_dmg_bonus", true, createAttribute("Swirl DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> HYPERBLOOM_DMG_BONUS = register("hyperbloom_dmg_bonus", true, createAttribute("Hyperbloom DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> BURGEON_DMG_BONUS = register("burgeon_dmg_bonus", true, createAttribute("Burgeon DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> LUNAR_REACTION_DMG_BONUS = register("lunar_reaction_dmg_bonus", true, createAttribute("Lunar Reaction DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> LUNAR_CHARGED_DMG_BONUS = register("lunar-charged_dmg_bonus", true, createAttribute("Lunar-Charged DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> LUNAR_BLOOM_DMG_BONUS = register("lunar-bloom_dmg_bonus", true, createAttribute("Lunar-Bloom DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> LUNAR_CRYSTALLIZE_DMG_BONUS = register("lunar-crystallize_dmg_bonus", true, createAttribute("Lunar-Crystallize DMG Bonus%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));

	public static final Holder<Attribute> PHYSICAL_RES = register("physical_res", true, createAttribute("Physical RES%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> PYRO_RES = register("pyro_res", true, createAttribute("Pyro RES%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> HYDRO_RES = register("hydro_res", true, createAttribute("Hydro RES%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> ANEMO_RES = register("anemo_res", true, createAttribute("Anemo RES%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> ELECTRO_RES = register("electro_res", true, createAttribute("Electro RES%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> DENDRO_RES = register("dendro_res", true, createAttribute("Dendro RES%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> CRYO_RES = register("cryo_res", true, createAttribute("Cryo RES%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> GEO_RES = register("geo_res", true, createAttribute("Geo RES%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));

	public static final Holder<Attribute> ELEVATION = register("elevation", true, createAttribute("Elevation%", 0, 0, Double.POSITIVE_INFINITY));

	public static final Holder<Attribute> ELEMENTAL_MASTERY = register("elemental_mastery", false, createAttribute("Elemental Mastery", 0, 0, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> CRITICAL_RATE = register("critical_rate", true, createAttribute("CRIT Rate%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> CRITICAL_DAMAGE = register("critical_damage", true, createAttribute("CRIT DMG%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
	public static final Holder<Attribute> SHIELD_STRENGTH = register("shield_strength", true, createAttribute("Shield Strength%", 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));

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

	public static AttributeSupplier.Builder apply(AttributeSupplier.Builder builder) {
		SevenElementsAttributes.ADDED_ATTRIBUTES.forEach(builder::add);

		return builder;
	}

	@SafeVarargs
	public static void addMultiplicativeLikeAttributes(Holder<Attribute>... attributes) {
		for (final Holder<Attribute> attribute : attributes)
			SevenElementsAttributes.MULTIPLICATIVE_LIKE_ATTRIBUTES.add(attribute);
	}

	@ApiStatus.Internal
	public static boolean isMultiplicativeLikeAttribute(Holder<Attribute> attribute) {
		return SevenElementsAttributes.MULTIPLICATIVE_LIKE_ATTRIBUTES.contains(attribute);
	}

	private static Holder<Attribute> register(String name, boolean isMultiplicativeLike, Attribute attribute) {
		final Holder<Attribute> entry = Registry.registerForHolder(BuiltInRegistries.ATTRIBUTE, SevenElements.identifier(name), attribute);

		SevenElementsAttributes.ADDED_ATTRIBUTES.add(entry);

		if (isMultiplicativeLike)
			SevenElementsAttributes.addMultiplicativeLikeAttributes(entry);

		return entry;
	}

	private static Attribute createAttribute(final String name, double base, double min, double max) {
		return new RangedAttribute(name, base, min, max)
			.setSyncable(true);
	}
}
