package io.github.xrickastley.sevenelements.registry;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.element.Element;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;

public final class SevenElementsDamageTypeTags {
	public static final TagKey<DamageType> ELEMENTAL_REACTION = SevenElementsDamageTypeTags.of("elemental_reaction");
	public static final TagKey<DamageType> IS_BLUNT = SevenElementsDamageTypeTags.of("is_blunt");
	public static final TagKey<DamageType> PREVENTS_COOLDOWN_TRIGGER = SevenElementsDamageTypeTags.of("prevents_cooldown_trigger");

	public static final TagKey<DamageType> PYRO_ELEMENTAL_DAMAGE = Element.PYRO.getDamageTag();
	public static final TagKey<DamageType> HYDRO_ELEMENTAL_DAMAGE = Element.HYDRO.getDamageTag();
	public static final TagKey<DamageType> ELECTRO_ELEMENTAL_DAMAGE = Element.ELECTRO.getDamageTag();
	public static final TagKey<DamageType> ANEMO_ELEMENTAL_DAMAGE = Element.ANEMO.getDamageTag();
	public static final TagKey<DamageType> DENDRO_ELEMENTAL_DAMAGE = Element.DENDRO.getDamageTag();
	public static final TagKey<DamageType> CRYO_ELEMENTAL_DAMAGE = Element.CRYO.getDamageTag();
	public static final TagKey<DamageType> GEO_ELEMENTAL_DAMAGE = Element.GEO.getDamageTag();

	private static TagKey<DamageType> of(String path) {
		return TagKey.create(Registries.DAMAGE_TYPE, SevenElements.identifier(path));
	}
}
