# Adding an Elemental Reaction

This page will introduce you into creating your own custom Elemental Reaction.

Elemental Reactions are the core of Seven Elements, allowing elements to interact and react with one another. Much like everything else in Minecraft, they are stored in a registry.

## Creating your Elemental Reaction

First, we need to extend the abstract `ElementalReaction` class. This class is the base of all Elemental Reactions in Seven Elements, and you must use it to create your own.

For this example, we will use [Rimegrass](https://genshin-impact.fandom.com/wiki/Imaginarium_Theater/Events#Rimegrass) as an example, one of the *custom reactions* added in the [Imaginarium Theater](https://genshin-impact.fandom.com/wiki/Imaginarium_Theater). We won't be implementing this fully, only enough for you to understand the process behind creating a custom reaction.

Similarly to blocks and items, Elemental Reactions take an `ElementalReaction.Settings` in their constructor, which specify properties of the reaction, such as its [Aura Element](../../guide/elements/Elemental%20Gauge%20Theory.md#elemental-auras-and-the-aura-tax) and [Triggering Element](../../guide/elements/Elemental%20Gauge%20Theory.md#triggering-elements-and-elemental-reactions), priority, etc.

```java
public final class RimegrassElementalReaction extends ElementalReaction {
	public RimegrassElementalReaction() {
		super(
			new ElementalReaction.Settings(Identifier.of("tutorial", "rimegrass"), TextHelper.reaction("reaction.tutorial.rimegrass", "#c6f7b4"))
				.setReactionCoefficient(1.0)
				.setAuraElement(Element.CRYO, 5)
				.setTriggeringElement(Element.DENDRO, 5)
				.reversable(true)
		);
	}
}
```	

This is quite a lot to digest, so let's go over it one-by-one:

- We create a new instance of `ElementalReaction.Settings`, which requires two parameters: `Identifier id` and `Text text`.
	- `id` is the unique `Identifier` of the Elemental Reaction.
	- `text` is an instance of `Text` describing how the reaction is displayed.

**Seven Elements** has a helper function for `Text` instances specifically for Elemental Reactions: `TextHelper.reaction`. This takes in a `String translationKey` and a `String color` or a `Color color`. We'll work on this [later](#adding-translations).

- We set the [Reaction Coefficient](../../guide/elements/Elemental%20Gauge%20Theory.md#triggering-elements-and-elemental-reactions) to `1.0`.
- We set the Aura Element to `CRYO` and give it a priority of `5`
- We set the Triggering Element to `DENDRO` and give it a priority of `5`
- We set `reversable` to `true`, allolwing the reaction to be triggered in reverse order.

In Seven Elements, priority is sorted in natural order, in order of decreasing priority, i.e. least (most priority) to greatest (least priority).

As for our assigned priority values, `5` is the priority of the **Rimegrass** reaction over the other reactions when `CRYO` or `DENDRO` is the triggering element.

We only assigned a priority to `CRYO` since the reaction is marked as **reversable**. If the reaction is **not** reversable, we do not need to assign a priority to it.

It is also good practice to modify your custom Elemental Reactions as `final`, unless you intend for other reactions to extend your custom reaction.

## Adding Translations

To add a translation, you must create a translation key in your mod's translation file: `assets/mod-id/lang/en_us.json`.

Minecraft will use this translation when the reaction is displayed as text.

Luckily for us, we already used the helper function: `TextHelper.reaction` in our `Settings` code. All we need to do now is create the translation key.

```json
{
	"reaction.my-mod.rimegrass": "Rimegrass"
}
```

Note that it isn't required to follow the format of `reaction.mod.name`. In fact, you could use **any** translation key, just ensure that the key provided in `TextHelper.reaction` is the same as the one in your translation file.

## Implementing the callback action

As you've probably seen, our custom reaction still has an error. That's because we haven't implemented the `ElementalReaction#onReaction` method.

Back to the `RimegrassElementalReaction` file, implement the `onReaction` method.

```java
public final class RimegrassElementalReaction extends ElementalReaction {
	public RimegrassElementalReaction() {
		super(
			new ElementalReaction.Settings("Rimegrass", Identifier.of("tutorial", "rimegrass"), TextHelper.reaction("reaction.your-mod.rimegrass", "#c6f7b4"))
				.setReactionCoefficient(1.0)
				.setAuraElement(Element.CRYO, 5)
				.setTriggeringElement(Element.DENDRO, 5)
				.reversable(true)
		);
	}

	
	@Override
	protected void onReaction(LivingEntity entity, ElementalApplication auraElement,
		ElementalApplication triggeringElement, double reducedGauge, @Nullable LivingEntity origin) {
		// ...
	}
}
```

To briefly explain the parameters of this method:

- `LivingEntity entity` is the entity the reaction was triggered on.
- `ElementalApplication auraElement` is the elemental application of the aura element. 
	- In other words, this was the elemental application currently on the entity, which means that if your Elemental Reaction is **reversable**, this can be the triggering element!
- `ElementalApplication triggeringElement` is the elemental application of the triggering element.
	- In other words, this is the elemental application currently being inflicted on the entity, which means that if your Elemental Reaction is **reversable**, this can be the aura element!
- `double reducedGauge` is the reduced amount of [gauge units](../../guide/elements/Elemental%20Gauge%20Theory.md#elemental-auras-and-the-aura-tax).
- `@Nullable LivingEntity origin` is the living entity that triggered the reaction
	- This is annotated as `@Nullable` since reactions triggered by [Natural Element Sources](../../guide/elements/Elemental%20Combat.md#natural-element-sources) have no `origin`.

Here, we add the logic of the elemental reaction: what happens when it is triggered.

Of course, if there is no logic, it may be left blank.

## Using predefined abstract Elemental Reactions

There may be instances where you don't want to add another Transformative Elemental Reaction. You may inherit the predefined abstract reaction classes to add reactions of that type.

### Amplifying Elemental Reactions

For custom [Amplifying Elemental Reactions](../../guide/elements/Elemental%20Reactions.md#amplifying-reactions), simply extend `AmplifyingElementalReaction`.

To specify how strong the reaction would be, you can specify your amplifier through `ElementalReaction.Settings#setReactionMultiplier()`.

Additionally, a blank implementation has been provided for `ElementalReaction#onReaction`, so you don't need to override it in your own custom reaction. However, if your reaction needs it, you may override it.

```java
public final class ThunderstrikeElementalReaction extends AmplifyingElementalReaction {
	public ThunderstrikeElementalReaction() {
		super(
			new ElementalReaction.Settings(Identifier.of("tutorial", "thunderstrike"), TextHelper.reaction("reaction.your-mod.thunderstrike", "#eab4d4"))
				.setReactionCoefficient(2)
				.setReactionMultiplier(2.0)
				.setAuraElement(Element.PYRO)
				.setTriggeringElement(Element.ELECTRO, 2),
		);
	}
}
```

### Additive Elemental Reactions

For custom [Additive Elemental Reactions](../../guide/elements/Elemental%20Reactions.md#additive-reactions), simply extend `AdditiveElementalReaction`.

To specify how strong the reaction would be, you can specify your amplifier through `ElementalReaction.Settings#setReactionMultiplier()`.

Like [Amplifying Elemental Reactions](#amplifying-elemental-reactions), a blank implementation has been provided for `ElementalReaction#onReaction`, so you don't need to override it in your own custom reaction. However, if your reaction needs it, you may override it.

```java
public final class HydrolyzeElementalReaction extends AdditiveElementalReaction {
	public HydrolyzeElementalReaction() {
		super(
			new ElementalReaction.Settings(Identifier.of("tutorial", "hydrolyze"), TextHelper.reaction("reaction.your-mod.hydrolyze", "#acc4ff"))
				.setReactionCoefficient(2)
				.setReactionMultiplier(1.10)
				.setAuraElement(Element.HYDRO)
				.setTriggeringElement(Element.ELECTRO, 4),
		);
	}
}
```

## Registering your Elemental Reaction

To register your Elemental Reaction, simply call `Registry.register` with the proper arguments in your mod initializer.

```java
public class MyMod implements ModInitializer {
	public static final String MOD_ID = "tutorial";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final ElementalReaction RIMEGRASS = new RimegrassElementalReaction();

	@Override
	public void onInitialize() {
		Registry.register(SevenElementsRegistries.ELEMENTAL_REACTION, RIMEGRASS.getId(), RIMEGRASS);
	}
```

Note that you **must** use the id you provide to the settings constructor, otherwise, an exception will be thrown.