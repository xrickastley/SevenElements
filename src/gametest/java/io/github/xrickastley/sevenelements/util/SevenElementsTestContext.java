package io.github.xrickastley.sevenelements.util;

import com.google.common.collect.Sets;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.element.ElementalAttribute;
import io.github.xrickastley.sevenelements.element.ElementalDamageSource;
import io.github.xrickastley.sevenelements.element.InternalCooldownContext;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;
import io.github.xrickastley.sevenelements.events.ReactionTriggered;
import io.github.xrickastley.sevenelements.mixin.TestContextAccess;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.test.GameTestException;
import net.minecraft.test.GameTestState;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.Vec3d;

import static io.github.xrickastley.sevenelements.util.SequenceStringifier.stringify;

public class SevenElementsTestContext extends TestContext {
	private MobEntity testEntity;
	private final Set<ElementalReaction> reactions = new LinkedHashSet<>();
	private final Map<ElementalReaction, Integer> countedReactions = new HashMap<>();

	private SevenElementsTestContext(GameTestState test) {
		super(test);

		ReactionTriggered.EVENT.register(context -> {
			if (testEntity == null || context.target() != testEntity)
				return;

			final ElementalReaction reaction = context.reaction();

			this.reactions.add(reaction);
			this.countedReactions.merge(reaction, 1, Integer::sum);
		});
	}

	public static SevenElementsTestContext of(TestContext context) {
		return new SevenElementsTestContext(((TestContextAccess) context).sevenelements$getGameTestState());
	}

	private boolean isEqualWithOrder(Set<? extends Object> setA, Set<? extends Object> setB) {
		return List.copyOf(setA).equals(List.copyOf(setB));
	}

	private void requireTestEntity() {
		if (testEntity != null) return;

		throw new IllegalStateException("Expected a target test entity before executing this method!");
	}

	private void requireNoTestEntity() {
		if (testEntity == null) return;

		throw new IllegalStateException("Expected no target test entity before executing this method!");
	}

	public final <E extends MobEntity> E spawnTestEntity(EntityType<E> type, double x, double y, double z) {
		return this.spawnTestEntity(type, new Vec3d(x, y, z));
	}

	public final <E extends MobEntity> E spawnTestEntity(EntityType<E> type, Vec3d pos) {
		this.requireNoTestEntity();

		final E entity = super.spawnEntity(type, pos);

		testEntity = entity;
		testEntity.setAiDisabled(true);
		testEntity
			.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH)
			.addTemporaryModifier(
				new EntityAttributeModifier(SevenElements.identifier("maximum_health").toString(), 1024.0, Operation.ADDITION)
			);
		testEntity.heal(1024);

		return entity;
	}

	public final void setTestEntity(MobEntity testEntity) {
		this.testEntity = testEntity;
	}

	public final MobEntity getTestEntity() {
		this.requireTestEntity();

		return this.testEntity;
	}

	public final void killTestEntity() {
		this.testEntity.kill();
	}

	public final void killTestEntityAtEnd() {
		this.addFinalTask(testEntity::kill);
	}

	public final void killTestEntityAndEnd() {
		this.addInstantFinalTask(testEntity::kill);
	}

	public final void end() {
		this.addInstantFinalTask(() -> {});
	}

	public <N> void assertEquals(N value, N expected, String name) {
		if (!value.equals(expected)) {
			throw new GameTestException("Expected " + name + " to be " + expected + ", but was " + value);
		}
	}

	public final ElementComponent getElementComponent() {
		this.requireTestEntity();

		return ElementComponent.KEY.get(testEntity);
	}

	public final void addElementalApplication(Element element, double gaugeUnits) {
		this.addElementalApplication(element, gaugeUnits, null, Set.of());
	}

	public final void addElementalApplication(Element element, double gaugeUnits, Set<ElementalAttribute> attributes) {
		this.addElementalApplication(element, gaugeUnits, null, attributes);
	}

	public final void addElementalApplication(Element element, double gaugeUnits, @Nullable LivingEntity origin, Set<ElementalAttribute> attributes) {
		this.requireTestEntity();

		this.getElementComponent()
			.addElementalApplication(
				ElementalApplication.create(this.getTestEntity(), element, gaugeUnits, true, attributes),
				InternalCooldownContext.ofDefault(origin, "seven-elements:gametest")
			);
	}

	public final void addElementalApplication(ElementalApplication.Builder builder) {
		this.addElementalApplication(builder, null);
	}

	public final void addElementalApplication(ElementalApplication.Builder builder, @Nullable LivingEntity origin) {
		this.requireTestEntity();

		this.getElementComponent()
			.addElementalApplication(
				builder.build(this.getTestEntity()),
				InternalCooldownContext.ofDefault(origin, "seven-elements:gametest")
			);
	}

	public final void dealElementalDamage(ElementalDamageSource source, float amount) {
		this.requireTestEntity();

		this.testEntity.damage(source, amount);
	}

	@SafeVarargs
	public final void expectReactions(ElementalReaction... reactions) {
		if (Stream.of(reactions).allMatch(this.reactions::contains)) return;

		throw new GameTestException(String.format("Expected reactions: %s, received only: %s", stringify(reactions), stringify(this.reactions)));
	}

	@SafeVarargs
	public final void expectReactionOrder(ElementalReaction... reactions) {
		final Set<ElementalReaction> reactionSet = Stream.of(reactions).collect(Collectors.toCollection(LinkedHashSet::new));

		if (this.isEqualWithOrder(reactionSet, this.reactions)) return;

		throw new GameTestException(String.format("Expected reaction trigger order: %s, received order: %s", stringify(reactionSet), stringify(this.reactions)));
	}

	@SafeVarargs
	public final void expectReactionCount(ElementalReactionCount... reactionCounts) {
		final boolean areCountsValid = Stream.of(reactionCounts)
			.noneMatch(reactionCount -> this.countedReactions.getOrDefault(reactionCount.reaction(), 0) != reactionCount.count());

		if (areCountsValid) return;

		final List<ElementalReactionCount> expectedCounts = List.of(reactionCounts);
		final List<ElementalReactionCount> currentCounts = this.countedReactions
			.entrySet()
			.stream()
			.map(entry -> new ElementalReactionCount(entry.getKey(), entry.getValue()))
			.toList();

		throw new GameTestException(String.format("Expected reaction counts: %s, received: %s", stringify(expectedCounts), stringify(currentCounts)));
	}

	@SafeVarargs
	public final void expectAppliedElements(Element... elements) {
		this.requireTestEntity();

		final ElementComponent component = this.getElementComponent();

		final Set<Element> currentElements = component.getAppliedElements().stream().map(ElementalApplication::getElement).collect(Collectors.toSet());
		final Set<Element> expectedElements = Set.of(elements);

		if (currentElements.containsAll(expectedElements)) return;

		throw new GameTestException(String.format("Expected applied elements: %s, received only: %s", stringify(expectedElements), stringify(currentElements)));
	}

	public void expectOnlyAppliedElements(Element... elements) {
		this.requireTestEntity();

		final ElementComponent component = this.getElementComponent();

		final Set<Element> currentElements = component.getAppliedElements().stream().map(ElementalApplication::getElement).collect(Collectors.toSet());
		final Set<Element> expectedElements = Set.of(elements);

		if (currentElements.equals(expectedElements)) return;

		final Set<Element> expectedUnapplied = Sets.difference(currentElements, expectedElements);
		final Set<Element> unexpectedApplied = Sets.difference(expectedElements, currentElements);

		throw new GameTestException(String.format("Expected only applied elements: %s, received expected unapplied: %s, unexpected applied: %s", stringify(elements), stringify(expectedUnapplied), stringify(unexpectedApplied)));
	}

	public void expectTestEntity(Predicate<MobEntity> predicate) {
		this.expectTrue(() -> predicate.test(this.testEntity));
	}

	public void expectTestEntity(Consumer<MobEntity> consumer) {
		this.addInstantFinalTask(() -> consumer.accept(this.testEntity));
	}

	public void expectTrue(Supplier<Boolean> result) {
		if (result.get()) return;

		throw new GameTestException("Expected provided result to be true!");
	}





	static {
		SequenceStringifier.register(ElementalReaction.class, ElementalReaction::getId);
		SequenceStringifier.register(ElementalReactionCount.class, ElementalReactionCount::toFormattedString);
	}

	public static record ElementalReactionCount(ElementalReaction reaction, int count) {
		public String toFormattedString() {
			return reaction.getId().toString() + " (" + count + ")";
		}
	}
}
