# Developer Changelog - Version 2.0

This page serves as the changelog for Seven Elements v2.0 from v1.1, to be mainly used by addon developers or for reference.

Unlike the standard [changelog](../changelog.md), this page contains a more in-depth view of major code changes to the intended Seven Elements public API and provides migration suggestions.

## Builder method changes

Classes that act as *builders*, namely `ElementalReaction.Settings`, `ElementalApplication.Builder` and `InternalCooldownContext.Builder` have their `set` prefix removed to be more inclined with Java convention.

All other methods such as `get`ter methods remain unchanged.

## Elemental Damage Sources

An `ElementalDamageSource` now accepts an `ElementalApplication.Builder` over a raw `ElementalApplication`, as there could be instances where `DamageSource` instances could be created in advance without knowing the target entity beforehand. Due to this, invalid owners may be passed into the `ElementalApplication`, such that the entity holding the `ElementalApplication` and the specified owner do not match up. As such, the owner is resolved by the `ElementComponentImpl` instead.

Due to this change, the `PartialElementalDamageSource` class in the `1.20.1-LTS` has been removed, as its functionality is basically the same as the new `ElementalDamageSource`.

The provided builder is copied into an immutable instance of it upon creation of the `ElementalDamageSource`, so any modifications made to the provided builder will not be reflected.

## Elemental Application Rework

Due to a previously incorrect implementation of elemental applications, namely `DurationElementalApplication`s such as Freeze and Quicken, the `GaugeUnitElementalApplication` and `DurationElementalApplication` classes have been unified into `ElementalApplication`. This also results in the deprecation of the `ElementalApplications` helper class.

Elements whose previous implementation was based on duration (such as Freeze and Quicken) will now have their duration based on the initial gauge units upon application, as explained in [this page](../misc/The%20Unification.md).

### Aura elements

In previous versions of Seven Elements, an "Aura element" was quite ambiguous. It simply indicated whether the Aura Tax would apply or not. With a somewhat confusing implementation, Aura Elements worked properly.

Now, it will **strictly** follow Genshin's convention. An "Aura element" now will strictly refer to elements **currently** applied on the entity.

To determine whether the Aura Tax applies, the Elemental Application must be applied (as an elemental aura) by an elemental attack, as specified by the [Genshin Impact Wiki](https://genshin-impact.fandom.com/wiki/Elemental_Gauge_Theory#:~:text=If%20an%20aura%20is%20created%20through%20an%20elemental%20attack%2C%20there%20will%20be%20an%20Aura%20Tax). This is now indicated by the boolean argument `isFromAttack`, replacing `isAura`.

In addition, the immutable builder created by `ElementalDamageSource` will automatically set `isFromAttack` to `true`.

## Elemental Reactions

Various **breaking** changes have been made to Elemental Reactions for code cleanup and in preparation for [Stellar Glimmer Reactions](https://genshin-impact.fandom.com/wiki/Stellar_Glimmer_Reaction).

### Reaction coefficient and multipliers

`reactionCoefficient` and `reactionMultiplier` have been renamed to `reactionConsumption` and `reactionCoefficient` in all methods and variables to avoid ambiguity between the two and possibly the `getBonusReactionMultiplier()` method.

The `reactionConsumption` refers to the multiplier for the reaction's gauge unit **consumption**, while the `reactionCoefficient` refers to the multiplier for the reaction's "strength". Reaction *coefficent* was chosen due to its extensive usage within the wiki and wider TC community. However, its definition has also been quite ambiguous, as in [Elemental Gauge Theory](https://genshin-impact.fandom.com/wiki/Elemental_Gauge_Theory), the `reactionConsumption` has been referred to as "reaction coefficient", and in [Damage § Elemental Reaction Damage](https://genshin-impact.fandom.com/wiki/Damage#Elemental_Reaction_Damage), the `reactionCoefficient` has been referred to as "base reaction coefficent".

As such, I have decided to label "reaction coefficient" as the reaction's "strength" in this mod and wiki, as I believe that "reaction coefficient" is used more in pertaining to the reaction's strength rather than gauge unit consumption, while naming the gauge unit multiplier the "reaction consumption".

In addition to that, the `Settings#reactionCoefficient` method now supports a `ReactionCoefficientProvider` (a protected inner class of `ElementalReaction`), allowing the reaction to have variable reaction coefficients in preparation for [Stellar Glimmer Reactions](https://genshin-impact.fandom.com/wiki/Stellar_Glimmer_Reaction).

### Removal of name

The `name` field and argument in both `ElementalReaction` and `ElementalReaction.Settings` has been removed, because it was unused anyway.

The previous constructor for `ElementalReaction.Settings` has been **deprecated**. You are advised to use the new constructor without the `name` argument instead.

### Ticked Reactions

Prior to this version, ticked elemental reactions such as [Electro-Charged](../../wiki/elemental_reactions/Electro-Charged.md) and [Burning](../../wiki/elemental_reactions/Burning.md) were *forcefully injected* to be ticked properly.

This has been removed in favor for `TickingElementalReaction`, which handles the ticking instead. As such, any similar reactions should migrate to `TickingElementalReaction` over the previous hardcoded method.

### Finalization of `trigger` method

In previous versions of Seven Elements, elemental reactions had freedom to edit their `trigger` functions, allowing for more complex handling such as the case of the Bloom-derivative reactions and Electro-Charged.

However, it feels counterintuitive to have to call the displaying functions on the trigger method. As such, the `trigger` method is instead `final`, with most of its logic being abstracted over other functions to support complex reactions.

- To modify the retrieved `ElementalApplication` instances, override the `getElementalApplications` method.
	- Note that there **must** be a triggering element, otherwise a `NullPointerException` will be thrown!
- To modify the gauge reduction for the elemental applications, override the `reduceElementalGauges` method.

### `AoEContext` and related deprecations

`ElementalReactions#getEntitiesInAoE` has been deprecated in favor for `AoEContext` due to the fact that the method would reach multiple overloads to support the new AoE system.

The new `AoEContext` class is a "builder", which supports calling with an entity origin or a position, considering teammates, ignoring specific entities and comparators to prioritize specific entities.

`AoEContext` is also an `Iterable`, which allows you to use syntax like:
```java
for (
	final LivingEntity target : ElementalReaction
		.createAoEContext(LivingEntity.class)
		.of(mainTarget, 6)
		.ignored(origin)
) {
	// ...
}
```

## Write-once Settings

The setter `Settings` constructor for `ElementalReaction` are now write-once, meaning that changes made initially cannot be overriden in the future, notably for `AbstractBloomElementalReaction` and `AbstractLunarBloomElementalReaction`, where the `2.0` reaction coefficient for Bloom does not overwrite the `1.0` reaction coefficient for Lunar-Bloom.

As such, any similar structures should be refactored, especially implementations relying on the overwrite *mechanic*.

## Refactoring out of `Pair`

`Pair`, or `Tuple` in Mojang mappings, which has been removed in `26.2`, has been factored out of Seven Elements regardless.

Structures using `Pair` also proved to be somewhat unnecessarily complex, as they were used in retreving and storing persistent data.

The main structures would be the crystallize shield, which was publicly retrievable as a `Pair` of `Element` and `double`, and the last reaction, a `Pair` of `ElementalReaction` and `long`.

To better communicate what the values meant, record-like classes replaced the previous `Pair` implementations: `CrystallizeShield.View` for the crystallize shield and `LastReaction` for the last reaction.

## Infusion Method Ordering

Infusion Method Ordering has been changed from a numerical priority system to Fabric Event API.

Usages of `ElementComponent.addInfusionMethod` normally expose their `Identifier`s, allowing you to call `Event#addPhaseOrdering` to order your infusion method relative to the others, fully offloading the ordering logic to the Fabric Event API.x