# Damage

When entities attack other entities, they deal **damage** (abbreviated as **DMG**) based on their own and their target's attributes.

There are 8 damage types (not to be confused with Minecraft's own [damage types](https://minecraft.wiki/w/Damage_type)), which are composed of [the Seven Elements](../../guide/elements/The%20Seven%20Elements.md): <span class="pyro">**Pyro**</span>, <span class="hydro">**Hydro**</span>, <span class="anemo">**Anemo**</span>, <span class="electro">**Electro**</span>, <span class="dendro">**Dendro**</span>, <span class="cryo">**Cryo**</span>, <span class="geo">**Geo**</span>, as well as **Physical**, the non-Element damage type. 

Any instance of damage not aligned with an Element is considered **Physical**.

<TableOfContents/>

## Overview

In Seven Elements, new components have been added that modify your damage with respect to added attributes and Elemental Reactions.

Since the damage calculations in Genshin Impact and Minecraft vastly differ, Seven Elements approaches this in such a way that any changes made to the damage formula are **mostly additive** rather than rewriting the damage formula entirely.

This design choice allows Seven Elements to account for the following scenarios:
- Mods that also **additively modify** damage will likely work with Seven Elements;
- Removing Seven Elements from the mod list **only** reduces your DMG dealt by the components affected by Seven Elements; and
- A smoother integration within Minecraft.

In simpler terms, the amount of damage you deal should be the same as vanilla Minecraft, regardless if Seven Elements is installed or not, given that **no** attributes or systems of Seven Elements were used in dealing said damage.

## General Damage Formula

For direct damage dealt, excluding direct Special Reaction DMG which uses a [separate damage formula](#direct), the damage dealt is calculated with the following general damage formula.

Due to how Minecraft's shield and armor reductions work for damage, the general damage formula, given that Seven Elements is the only mod that modifies DMG, is written as:

$$
\begin{align}
\text{DMG} = \; & \big(\big((\text{Base DMG} \times \text{Base DMG Multiplier} + \text{Additive Base DMG Bonus}) \\ 
				& \times \text{DMG Bonus Multiplier} \times \text{Elevation Multiplier} \\ 
				& \times \text{RES Multiplier}_\text{Target} \\
				& \times \text{CRIT Multiplier} - \operatorname{Blocking Reduction}_\text{Target}(self)\big) \\ 
				& \times \Pi \big(\text{DMG Modifiers}_\text{Target}\big) \\
				& \times \text{Total DMG Multiplier} + \text{Additive Total DMG Bonus}\big) \\
				& \times \operatorname{Armor Multiplier}_\text{Target}(self) \\ 
				& \times \text{Resistance Multiplier}_\text{Target} \\ 
				& \times \text{Protection Multiplier}_\text{Target} \\ 
\end{align}
$$

where $self$ refers to the current value after applying all the operations before it is used.

Additionally, when the damage dealt triggers an amplifying or additive reaction, it is modified with an additional multiplicative ["Amplifying Multiplier"](#amplifying-damage-bonus) term for amplifying reactions or an [addition to the "Additive Base DMG Bonus"](#additive-base-dmg-bonus) for additive reactions.

For transformative and indirect Special Reaction DMG, the reaction DMG is dealt through a separate damage instance that uses the [Transformative](#transformative-reaction-damage) or the [indirect Special Reaction DMG formula](#indirect) for its calculation.

### Base DMG

::: note
*Main page: [Minecraft Wiki | Melee Attack § Base value](https://minecraft.wiki/w/Melee_attack#Base_value)*
:::

**Base DMG** is the initial amount of damage dealt before accounting for any damage modifiers.

For direct player damage, this is determined by the `attack_damage` [attribute](https://minecraft.wiki/w/Attribute), [enchantment attack damage](https://minecraft.wiki/w/Melee_attack#Enchanted_values), [bonus attack damage](https://minecraft.wiki/w/Melee_attack#Bonus_attack_damage) and the player's [attack cooldown](https://minecraft.wiki/w/Melee_attack#Attack_cooldown).

For damage dealt by mobs to players, this is inclusive of the scaled damage by difficulty and exclusive of the [attack cooldown](https://minecraft.wiki/w/Melee_attack#Attack_cooldown) as it does not apply to mobs.

### Base DMG Multiplier

**Base DMG Multiplier** is a component directly multiplicative with Base DMG.

In Seven Elements, it can be obtained through elemental attributes.

| Attribute | Multiplier |
|-----------|------------|
| <span class="moonsign mojangles">Moonsign ☽</span> | **-30%** Base DMG Multiplier% |

### Additive Base DMG Bonus

**Additive Base DMG Bonus** is a fixed amount of bonus DMG added to the base DMG.

In Seven Elements, it can be obtained through the [Spread](../elemental_reactions/Quicken.md) and [Aggravate](../elemental_reactions/Quicken.md) Elemental Reactions.

### CRIT

::: note
*Main page: [Minecraft Wiki | Melee attack § Critical hit](https://minecraft.wiki/w/Melee_attack#Critical_hit)*
:::

If the damage is a critical hit (abbreviated as **CRIT**), then the CRIT DMG multiplier will be applied:

$$
\text{CRIT Multiplier} = 
\begin{cases}
1.5 + \text{CRIT DMG} & \text{if damage is a Critical Hit} \\
1 & \text{otherwise} \\
\end{cases}
$$

where $1.5$ is Minecraft's innate 50% extra damage on critical hits.

### Blocking Reduction

**Blocking Reduction** is the reduced amount of DMG based on the value of the [`minecraft:blocks_attacks`](https://minecraft.wiki/w/Data_component_format#blocks_attacks) component.

It is calculated as:
$$
\operatorname{Blocking Reduction}(x) = \sum
\begin{cases}
\text{Base} + \text{Factor} \times x & \text{if damage is blocked} \\
0 & \text{otherwise} \\
\end{cases}
$$
where each $\text{Base}$ and $\text{Factor}$ of the summation are of a single entry of the `damage_reductions` array.

### DMG Modifiers

**DMG Modifiers** are the innate damage modifiers that Minecraft has, which are multiplicative with each other.

In vanilla Minecraft, there are two DMG Modifiers:
- [`minecraft:freeze_hurts_extra_types`](https://minecraft.wiki/w/Entity_type_tag_(Java_Edition)#freeze_hurts_extra_types), scaling damage types in [`minecraft:is_freezing`](https://minecraft.wiki/w/Damage_type_tag_(Java_Edition)#is_freezing) by 5x, and
- [`minecraft:damages_helmet`](https://minecraft.wiki/w/Damage_type_tag_(Java_Edition)#damages_helmet), reducing damage by 25%.

### DMG Bonus

**DMG Bonus** refers to all percentage-based DMG bonuses, which include Elemental and Physical DMG Bonuses.

$$
\text{DMG Bonus Multiplier} = 1 + \Sigma(\text{DMG Bonus})
$$

### Elevation

**Elevation** is a damage multiplier component that is separate from other multipliers (such as DMG Bonuses), but like them, is additive with other instances of Elevation.

$$
\text{Elevation Multiplier} = 1 + \Sigma(\text{Elevation})
$$

### RES

Entities may have different **Resistances** (abbreviated as **RES**) to Elemental and Physical DMG.

The RES multiplier varies non-linearly with the RES percentage, represented with the following formula.

$$
\operatorname{RES Multiplier} = 
\begin{cases}
1 - \dfrac{\text{RES}}{2} & \text{RES}\% < 0 \\[0.5em]
1 - \text{RES} & 0 \leq \text{RES}\% < 75\% \\[0.5em]
\dfrac{\text{1}}{4 \times \text{RES} + 1} & \text{RES}\% \geq 75\% \\[0.5em]
\end{cases}
$$

### Total DMG Multiplier

**Total DMG Multiplier** is a component directly multiplicative with Base DMG.

In Seven Elements, there are no effects or elemental reactions that modify the Total DMG Multiplier.

### Additive Total DMG Bonus

**Additive Total DMG Bonus** is a fixed amount of bonus DMG added to the total DMG.

In Seven Elements, there are no effects or elemental reactions that modify the Additive Total DMG Bonus.

### Armor

::: note
*Main page: [Minecraft Wiki | Armor](https://minecraft.wiki/w/Armor)*
:::

**Armor** is the damage reduction provided by [Armor](https://minecraft.wiki/w/Armor#Armor_points) and [Armor Toughness](https://minecraft.wiki/w/Armor#Armor_toughness), represented with the following formula.

$$
\operatorname{Armor Multiplier}(x) = 1 - \frac{\operatorname{min}\left(20, \operatorname{max}\left(\dfrac{\text{Armor}}{5}, \text{Armor} - \dfrac{4x}{\text{Armor Toughness} + 8}\right)\right)}{25}
$$

### Resistance

::: note
*Main page: [Minecraft Wiki | Resistance](https://minecraft.wiki/w/Resistance)*
:::

**Resistance** is the damage reduction provided by the [Resistance](https://minecraft.wiki/w/Resistance) effect, decreasing damage received by 20% per level, given that it is applicable to the damage received. It is represented with the following formula.

$$
\text{Resistance Multiplier} = 1 - (20\% \times \text{Level}_\text{Resistance})
$$

### Protection

::: note
*Main page: [Minecraft Wiki | Protection](https://minecraft.wiki/w/Protection)*
:::

**Protection** is the damage reduction provided by the [Protection](https://minecraft.wiki/w/Protection) enchantment and all its variants, decreasing damage received by 4% per level for Protection itself and 8% per level for specific types of Protection, given that it is applicable to the damage received. It is represented with the following formula.

$$
\text{Protection Multiplier} = 1 - (4\% \times \Sigma(\text{Level}_\text{Protection}) + 8\% \times \Sigma(\text{Level}_\text{Specific Protection}))
$$

where $\text{Level}$ refers to the level of Protection or a specific type of Protection for a single armor piece and $\Sigma(\text{Level})$ referring to the total level of Protection and specific types of Protection for all armor pieces, granted that the protections apply to the damage dealt.

## Elemental Reaction Damage

In Seven Elements, Elemental Reactions are categorized into four groups:

- **Transformative Reactions** that deal an additional instance of elemental damage, calculated seperately, when triggered.
- **Amplifying Reactions** that increase damage by a new damage multiplier ("Amplifying Multiplier") to the hit that triggered the reaction.
- **Additive Reactions** that increase damage by adding an Additive Base DMG Bonus to the hit that triggered the reaction.
- **Special Reactions** that can be dealt directly or through a separate damage instance that takes into account the stats of all contributing characters.

Elemental reaction damage is noted by its inclusion of the [Reaction DMG Bonus Multiplier](#reaction-dmg-bonus-multiplier), which is a damage bonus derived from Elemental Mastery (% EM Bonus) and Reaction DMG Bonus (% Reaction Bonus).

### Transformative Reaction Damage

In Seven Elements, the transformative reactions are [Overloaded](../elemental_reactions/Overloaded.md), [Electro-Charged](../elemental_reactions/Electro-Charged.md), [Superconduct](../elemental_reactions/Superconduct.md), [Shatter](../elemental_reactions/Frozen.md#shatter), [Swirl](../elemental_reactions/Swirl.md), [Burning](../elemental_reactions/Burning.md), [Bloom](../elemental_reactions/Bloom.md), [Hyperbloom](../elemental_reactions/Bloom.md#Dendro_Core), and [Burgeon](../elemental_reactions/Bloom.md#Dendro_Core).

The damage dealt by such reactions scales with the `seven-elements:level_multiplier` game rule, the attacker's Elemental Mastery, relevant Reaction DMG Bonus, and is reduced by the target's Resistances. 

Unlike normal damage, damage dealt by such reactions cannot CRIT, is not increased by regular DMG Bonus, and if left unmodified by data packs, bypasses [Shields](https://minecraft.wiki/w/Shield), have [no impact](https://minecraft.wiki/w/Damage_type_tag_(Java_Edition)#no_impact), do no [knockback](https://minecraft.wiki/w/Knockback_(mechanic)), bypasses and does not trigger the [invulnerability timer](https://minecraft.wiki/w/Damage#Invulnerability_timer).

Additionally, the stats of the entity that applies the initial element do not affect the reaction damage; the only entity taken into account is the one that applies the element that triggers the reaction.

Given that damage type tags are unmodified by data packs, Transformative Reaction DMG is calculated as:
$$
\begin{align}
\text{DMG}_\text{Transformative} = \; & \big(\text{Base Reaction Coefficient} \times \text{Level Multiplier} \\ 
				& \times (1 + \text{\% EM Bonus}_\text{Transformative} + \text{\% Reaction Bonus}) \\
				& + \text{Reaction Additive Base DMG Bonus}\big) \\ 
				& \times \text{RES Multiplier}_\text{Target} \\
				& \times \Pi \big(\text{DMG Modifiers}_\text{Target}\big) \\
				& \times \operatorname{Armor Multiplier}_\text{Target}(self) \\ 
				& \times \text{Resistance Multiplier}_\text{Target} \\ 
				& \times \text{Protection Multiplier}_\text{Target} \\ 
\end{align}
$$

::: shift
$
\text{Base Reaction Coefficient} = 
\begin{cases} \: \begin{align}
0.25 & \text{, for Burning} \\
0.6  & \text{, for Swirl} \\
1.5  & \text{, for Superconduct} \\
2.0  & \text{, for Electro-Charged} \\
2.0  & \text{, for Bloom} \\
2.75 & \text{, for Overloaded} \\
3.0  & \text{, for Burgeon} \\
3.0  & \text{, for Hyperbloom} \\
3.0  & \text{, for Shatter} \\
\end{align}\end{cases}
$
:::

Elemental Mastery increases the damage of transformative reactions by a certain percentage: %EM Bonus, which is calculated as:

$$
\%\text{EM Bonus}_\text{Transformative} = 16 \times \frac{\text{EM}}{\text{EM} + 2000} \times 100\%
$$

It is possible for transformative reactions that further apply an element (Swirl and Burning) to further trigger reactions. For example, when <span class="anemo">**Anemo**</span> is applied to a target affected by <span class="pyro">**Pyro**</span>, a Pyro Swirl is triggered, and this can hit nearby targets that are affected by <span class="hydro">**Hydro**</span>. 

In this case, the amplifying reaction adds an additional multiplier ("Amplifying Multiplier") to the outgoing damage dealt to the target affected by <span class="hydro">**Hydro**</span>. For amplifying and additive reactions, the damage is calculated based on the original reaction's damage as described in [a later section](#chain-reaction-dmg).

### Amplifying Damage Bonus

In Seven Elements, the amplifying reactions are [Melt](../elemental_reactions/Melt.md) and [Vaporize](../elemental_reactions/Vaporize.md).

Amplifying reactions add an additional multiplier ("Amplifying Multiplier") to the damage of the attack that triggered the reaction based on the Elemental Mastery and Reaction DMG Bonus of the triggering entity.

The amplifying multiplier is calculated as follows:

$$
\begin{align}
\text{Amplifying Multiplier} = \; & \text{Base Reaction Coefficient} \\ 
				&\times (1 + \text{\% EM Bonus}_\text{Amplifying} + \text{\% Reaction Bonus}) \\
\end{align}
$$

$$
\text{Base Reaction Coefficient} = 
\begin{cases} \: \begin{align}
1.5 & \text{, for Melt if Cryo triggers} \\
2.0 & \text{, for Melt if Pyro triggers} \\
1.5 & \text{, for Vaporize if Pyro triggers} \\
2.0 & \text{, for Vaporize if Hydro triggers} \\
\end{align}\end{cases}
$$

The damage after the reaction is accounted for is now:

$$\text{DMG}_\text{Amplified} = \text{DMG} \times \text{Amplifying Multiplier}$$

where $\text{DMG}$ is the original damage before accounting for the amplifying reaction.

This also means that the $\text{Amplifying Multiplier}$ will not be accounted for when calculating the armor reduction.

While not possible with Seven Elements alone, triggering multiple amplifying reactions will increase the DMG multiplicatively instead of additively due to the nature of the amplifying multiplier.

Elemental Mastery increases the damage of amplifying reactions by a certain percentage: %EM Bonus, which is calculated as:

$$
\text{\%EM Bonus}_\text{Amplifying} = 2.78 \times \frac{\text{EM}}{\text{EM} + 1400} \times 100\%
$$

### Additive Damage Bonus

In Seven Elements, the additive reactions are [Spread](../elemental_reactions/Quicken.md) and [Aggravate](../elemental_reactions/Quicken.md).

Similar to amplifying reactions, additive reactions add an Additive Base DMG Bonus to attacks, and like transformative reactions, the damage bonus scales with the `seven-elements:level_multiplier` game rule, the attacker's Elemental Mastery and relevant Reaction DMG Bonus.

The Additive Base DMG Bonus is now calculated as:

$$
\begin{align}
\text{Additive Base DMG Bonus}_\text{Additive} = \; &\text{Base Reaction Coefficient} \times \text{Level Multiplier} \\ 
				& \times (1 + \text{\% EM Bonus}_\text{Additive} + \text{\% Reaction Bonus})
\end{align}$$

$$
\text{Base Reaction Coefficient} = 
\begin{cases} \: \begin{align}
1.15 &\text{, if Aggravate is triggered} \\
1.25 &\text{, if Spread is triggered} \\
\end{align}\end{cases}
$$

$$
\text{\%EM Bonus}_\text{Additive} = 5 \times \frac{\text{EM}}{\text{EM} + 1200} \times 100\%$$

The final Additive Base DMG Bonus for the attack is then:

$$
\begin{align}
\text{Additive Base DMG Bonus} = \; & \text{Additive Base DMG Bonus}_\text{Initial} \\ 
				& + \text{Additive Base DMG Bonus}_\text{Additive}
\end{align}
$$

DMG is then calculated with the relevant formula.

### Special Reaction Damage

In Seven Elements, the special reactions are comprised of:
- **Lunar Reactions**, which are [Lunar-Charged](../elemental_reactions/Lunar-Charged.md), [Lunar-Bloom](../elemental_reactions/Lunar-Bloom.md), and [Lunar-Crystallize](../elemental_reactions/Lunar-Crystallize.md).

Special Reaction damage can be dealt either directly through a [Moonsign-aligned](../../wiki/elemental_attributes/Moonsign.md) weapon or through a separate instance of damage, similar to a [Transformative Reaction](#transformative-reaction-damage), that takes into account the stats of all contributing entities, including their CRIT stats.

- The **EM Bonus** for Special Reactions is as follows: 
	::: shift 
	$\text{\%EM Bonus}_\text{Special} = 6 \times \dfrac{\text{EM}}{\text{EM} + 2000} \times 100\%$ 
	:::

#### Indirect

The DMG calculation of Special Reaction DMG triggered by applying elements is done in two steps:

1. An individual calculation is performed for all characters who have applied the reaction's elements to contribute to the reaction:
	::: shift
	$\begin{align}\text{DMG}_\text{Individual} = \; & \text{Base Reaction Coefficient} \times \text{Level Multiplier} \\  & \times (1 + \% \text{EM Bonus}_\text{Special} + \% \text{Reaction Bonus}) \\ & \times \text{Elevation Multiplier} \times \text{RES Multiplier}_\text{Target} \\ & \times \text{CRIT Multiplier}_\text{Individual}
	\end{align}$

	$\text{Base Reaction Coefficient} = \begin{cases} \: \begin{align} 1.6 &\text{, for Lunar-Crystallize} \\ 3 &\text{, for Lunar-Charged} \\ \end{align}\end{cases}$
	:::
2. The individual DMG values are then ranked from highest to lowest, and combined into the final DMG value as follows:
	::: shift
	$\begin{alignat}{3} \text{DMG}_\text{Indirect Special} \; = && && \text{Highest Individual DMG} & \times 0.6 \\ && + && \text{ 2nd Highest Individual DMG} & \times 0.3 \\ && + && \text{ 3rd Highest Individual DMG} & \times 0.05 \\ && + && \text{ 4th Highest Individual DMG} & \times 0.05 \end{alignat}$
	:::

If there are fewer than 4 participants, the corresponding entries in the above formula are omitted *without* changing the multipliers of the remaining entries. 

Whether the final Special Reaction DMG is considered a CRIT hit is determined by whether the highest individual DMG was CRIT.

#### Direct

Direct Special Reaction DMG can be dealt through all of the Special Reactions. Note that despite not being triggered by a reaction, direct Special Reaction DMG is still considered reaction DMG, and thus benefits from EM and Reaction Bonus.

The DMG calculation of Special Reaction DMG dealt directly by a character is as follows:

$$
\begin{align}
\text{DMG}_\text{Direct Special} = \; & \big(\big((\text{Base DMG} \times \text{Base DMG Multiplier} \times \text{Base Reaction Coefficient} \\ 
				& \times (1 + \% \text{EM Bonus}_\text{LS} + \% \text{Reaction Bonus}) \\
				& + \text{Additive Base DMG Bonus}) \\
				& \times \text{Elevation Multiplier} \times \text{RES Multiplier}_\text{Target} \\
				& \times\text{CRIT Multiplier} - \operatorname{Blocking Reduction}_\text{Target}(self)\big) \\ 
				& \times \Pi \big(\text{DMG Modifiers}_\text{Target}\big) \\
				& \times \text{Total DMG Multiplier} + \text{Additive Total DMG Bonus}\big) \\
				& \times \operatorname{Armor Multiplier}_\text{Target}(self) \\ 
				& \times \text{Resistance Multiplier}_\text{Target} \\ 
				& \times \text{Protection Multiplier}_\text{Target} \\ 
\end{align}
$$

::: shift
$
\text{Base Reaction Coefficient} = 
\begin{cases} \: \begin{align}
1 & \text{, for Lunar-Bloom } \\
1.6 & \text{, for Lunar-Crystallize } \\
3 & \text{, for Lunar-Charged } \\
\end{align}\end{cases}
$
:::

### Chain Reaction DMG

Unlike most reactions, [Swirl](../elemental_reactions/Swirl.md) and [Burning](../elemental_reactions/Burning.md) can apply their corresponding elements and are therefore able to trigger further reactions.

These further reactions use the stats of the entity who triggered the initial reaction. For Special Reactions, this includes the entity's normal CRIT Rate and CRIT DMG.

DMG dealt is modified as follows:
- For Amplifying Reactions:
	::: shift
	The "Amplifying Multiplier" is applied to the original reaction damage:

	$\text{Amplified Reaction DMG} = \text{Original Reaction DMG} \times \text{Amplifying Multiplier}$
	:::
- For Additive Reactions:
	::: shift
	The additional damage is *effectively* added to the "Reaction Additive Base DMG Bonus" when applicable:

	$\begin{align}\text{Reaction Additive Base DMG Bonus} = \; & \text{Reaction Additive Base DMG Bonus}_\text{Initial} \\ & + \text{Additive Base DMG Bonus}_\text{Catalyze}\end{align}$
	:::
- For Transformative and Special Reactions:
	::: shift
	The same damage calculations in the previous sections are applied.
	:::

### Reaction DMG Bonus Multiplier

The **Reaction DMG Bonus Multiplier** is the multiplier that adds together the DMG Bonus provided by Elemental Mastery ("% EM Bonus") based on the reaction/damage type and Reaction DMG Bonus ("% Reaction Bonus").

The formula for the Reaction DMG Bonus Multiplier is:

$$\text{Reaction DMG Bonus Multiplier}= 1 + {\text{\% EM Bonus}} + \text{\% Reaction Bonus}$$