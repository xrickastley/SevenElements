package io.github.xrickastley.sevenelements.element;

import java.util.HashSet;
import java.util.Set;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.attribute.ElementalDamageModifier.ModifierType;
import io.github.xrickastley.sevenelements.interfaces.DamageSourceWrapper;

import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.Vec3d;

public final class ElementalDamageSource
	extends DamageSource
	implements DamageSourceWrapper
{
	private final @Nullable DamageSource original;
	private final ElementalApplication.Builder application;
	private final InternalCooldownContext internalCooldown;
	private final Set<ModifierType> appliedModifiers = new HashSet<>(Set.of(ModifierType.values()));
	private boolean shouldInfuse = true;

	/**
	 * Creates an {@link ElementalDamageSource} from an already existing {@link DamageSource}.
	 * @param source The {@code DamageSource} to turn into an {@code ElementalDamageSource}.
	 * @param application The Elemental Application that will be applied to the target entity, if possible.
	 * @param internalCooldown The Internal Cooldown of this {@code ElementalDamageSource}.
	 */
	public ElementalDamageSource(final DamageSource source, final ElementalApplication.Builder application, final InternalCooldownContext internalCooldown) {
		super(source.getTypeRegistryEntry(), source.getSource(), source.getAttacker(), source.getPosition());

		this.original = source;
		this.application = application.fillImmutable(null, null, true, null);
		this.internalCooldown = internalCooldown;
	}

	/**
	 * Creates an {@link ElementalDamageSource}.
	 * @param type The damage type of this {@code DamageSource}.
	 * @param source The source entity of this {@code DamageSource}. This is the entity that dealt
	 * the DMG. (e.g. arrow, fireball)
	 * @param attacker The attacker this {@code DamageSource} originated from. This is the entity
	 * that attacked. (e.g. Skeleton, Ghast)
	 * @param application The Elemental Application that will be applied to the target entity, if possible.
	 * @param internalCooldown The Internal Cooldown of this {@code ElementalDamageSource}.
	 */
	public ElementalDamageSource(final RegistryEntry<DamageType> type, @Nullable final Entity source, @Nullable final Entity attacker, final ElementalApplication.Builder application, final InternalCooldownContext internalCooldown) {
		this(type, source, attacker, null, application, internalCooldown);
	}

	/**
	 * Creates an {@link ElementalDamageSource}.
	 * @param type The damage type of this {@code DamageSource}.
	 * @param position The position this {@code DamageSource} originated from.
	 * @param application The Elemental Application that will be applied to the target entity, if possible.
	 * @param internalCooldown The Internal Cooldown of this {@code ElementalDamageSource}.
	 */
	public ElementalDamageSource(final RegistryEntry<DamageType> type, final Vec3d position, final ElementalApplication.Builder application, final InternalCooldownContext internalCooldown) {
		this(type, null, null, position, application, internalCooldown);
	}

	/**
	 * Creates an {@link ElementalDamageSource}.
	 * @param type The damage type of this {@code DamageSource}.
	 * @param attacker The attacker this {@code DamageSource} originated from. This is the entity
	 * that attacked. (ex. Zombie, Creeper)
	 * @param application The Elemental Application that will be applied to the target entity, if possible.
	 * @param internalCooldown The Internal Cooldown of this {@code ElementalDamageSource}.
	 */
	public ElementalDamageSource(final RegistryEntry<DamageType> type, @Nullable final Entity attacker, final ElementalApplication.Builder application, final InternalCooldownContext internalCooldown) {
		this(type, attacker, attacker, application, internalCooldown);
	}

	/**
	 * Creates an {@link ElementalDamageSource}.
	 * @param type The damage type of this {@code DamageSource}.
	 * @param application The Elemental Application that will be applied to the target entity, if possible.
	 * @param internalCooldown The Internal Cooldown of this {@code ElementalDamageSource}.
	 */
	public ElementalDamageSource(final RegistryEntry<DamageType> type, final ElementalApplication.Builder application, final InternalCooldownContext internalCooldown) {
		this(type, null, null, null, application, internalCooldown);
	}

	private ElementalDamageSource(final RegistryEntry<DamageType> type, @Nullable final Entity source, @Nullable final Entity attacker, @Nullable final Vec3d position, final ElementalApplication.Builder application, final InternalCooldownContext internalCooldown) {
		super(type, source, attacker, position);

		this.original = null;
		this.application = application.fillImmutable(null, null, true, null);
		this.internalCooldown = internalCooldown;
	}

	/**
	 * Creates a standard {@code ElementalDamageSource} from the provided {@code DamageSource}.
	 *
	 * <p>The provided {@code ElementalDamageSource} will be of the {@link Element#PHYSICAL} element
	 * with {@code 0.0} gauge units with an Internal Cooldown tag and type of
	 * {@link InternalCooldownTag#NONE} and {@link InternalCooldownType#NONE}, respectively.
	 *
	 * @param source The {@code DamageSource} to create a standard {@code ElementalDamageSource} out of.
	 */
	public static ElementalDamageSource of(final DamageSource source) {
		return new ElementalDamageSource(
			source,
			ElementalApplication.builder()
				.element(Element.PHYSICAL)
				.gaugeUnits(0.0),
			source.getAttacker() != null 
				// Physical element anyways, ICD is not needed.
				? InternalCooldownContext.ofNone(source.getAttacker())
				: InternalCooldownContext.ofNone()
		);
	}

	/**
	 * Creates a standard {@code ElementalDamageSource} from the provided {@code DamageSource}.
	 *
	 * <p>If the provided {@code source} is already an {@code ElementalDamageSource}, it is returned.
	 * Otherwise, the returned {@code ElementalDamageSource} will be of the {@link Element#PHYSICAL}
	 * element with {@code 0.0} gauge units with an Internal Cooldown tag and type of 
	 * {@link InternalCooldownTag#NONE} and {@link InternalCooldownType#NONE}, respectively.
	 *
	 * @param source The {@code DamageSource} to create a standard {@code ElementalDamageSource} out of.
	 */
	public static ElementalDamageSource create(final DamageSource source) {
		return source instanceof ElementalDamageSource eds
			? eds
			: ElementalDamageSource.of(source);
	}

	/**
	 * Creates a standard {@code ElementalDamageSource} from the provided {@code DamageSource}.
	 *
	 * <p>If the provided {@code source} is already an {@code ElementalDamageSource}, it is 
	 * returned. Otherwise, a new {@code ElementalDamageSource} is created with the provided 
	 * {@code application} and {@code internalCooldown} and returned.
	 *
	 * @param source The {@code DamageSource} to create a standard {@code ElementalDamageSource} out of.
	 */
	public static ElementalDamageSource create(final DamageSource source, final ElementalApplication.Builder application, final InternalCooldownContext internalCooldown) {
		return source instanceof ElementalDamageSource eds
			? eds
			: new ElementalDamageSource(source, application, internalCooldown);
	}

	/**
	 * Disables damage modifier types from being applied to the damage associated with this
	 * {@code ElementalDamageSource}.
	 */
	public ElementalDamageSource disableModifierTypes(ModifierType... modifierTypes) {
		for (final ModifierType type : modifierTypes)
			this.appliedModifiers.remove(type);

		return this;
	}

	/**
	 * Enables damage modifier types to be applied to the damage associated with this
	 * {@code ElementalDamageSource}.
	 */
	public ElementalDamageSource enableModifierTypes(ModifierType... modifierTypes) {
		for (final ModifierType type : modifierTypes)
			this.appliedModifiers.add(type);

		return this;
	}

	/**
	 * Sets whether the Elemental DMG Bonus% should be included in the DMG calculation for this
	 * {@code ElementalDamageSource}.
	 * 
	 * @deprecated Use either {@link ElementalDamageSource#removeDamageModifiers()} or 
	 * {@link ElementalDamageSource#addDamageModifiers()} instead.
	 */
	@Deprecated
	public ElementalDamageSource shouldApplyDMGBonus(boolean dmgBonus) {
		return dmgBonus
			? this.enableModifierTypes(ModifierType.DMG_BONUS)
			: this.disableModifierTypes(ModifierType.DMG_BONUS);
	}

	/**
	 * Sets whether the Elemental RES% should be included in the DMG calculation for this
	 * {@code ElementalDamageSource}.
	 * 
	 * @deprecated Use either {@link ElementalDamageSource#removeDamageModifiers()} or 
	 * {@link ElementalDamageSource#addDamageModifiers()} instead.
	 */
	@Deprecated
	public ElementalDamageSource shouldApplyRES(boolean res) {
		return res
			? this.enableModifierTypes(ModifierType.RES)
			: this.disableModifierTypes(ModifierType.RES);
	}
	
	/**
	 * Sets whether this {@code ElementalDamageSource} should be infusable with another Element,
	 * given that its Element is of the {@link Element#PHYSICAL} element.
	 */
	public ElementalDamageSource shouldInfuse(boolean infusion) {
		this.shouldInfuse = infusion;

		return this;
	}

	public ElementalApplication.Builder getElementalApplication() {
		return this.application;
	}

	public InternalCooldownContext getInternalCooldown() {
		return this.internalCooldown;
	}

	/**
	 * Returns the {@code DamageSource} that was used to create this {@code ElementalDamageSource},
	 * or {@code null} if a {@code DamageSource} wasn't used.
	 */
	@Override
	public @Nullable DamageSource getOriginalSource() {
		return this.original;
	}

	public boolean shouldApplyModifier(ModifierType type) {
		return this.appliedModifiers.contains(type);
	}

	public boolean shouldInfuse() {
		return this.shouldInfuse;
	}

	public DamageSource sevenelements$shouldDisplayDamage(boolean display) {
		return this.getOriginalSource().sevenelements$shouldDisplayDamage(display);
	}

	public DamageSource sevenelements$isCrit(boolean isCrit) {
		return this.getOriginalSource().sevenelements$isCrit(isCrit);
	}

	public boolean sevenelements$displayDamage() {
		return this.getOriginalSource().sevenelements$displayDamage();
	}

	public boolean sevenelements$isCrit() {
		return this.getOriginalSource().sevenelements$isCrit();
	}
}
