package io.github.xrickastley.sevenelements;

import java.lang.reflect.Method;
import java.util.Set;

import io.github.xrickastley.sevenelements.component.ElementalInfusionComponent;
import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.element.ElementalAttributes;
import io.github.xrickastley.sevenelements.element.ElementalDamageSource;
import io.github.xrickastley.sevenelements.element.InternalCooldownContext;
import io.github.xrickastley.sevenelements.element.InternalCooldownTag;
import io.github.xrickastley.sevenelements.element.InternalCooldownType;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReactions;
import io.github.xrickastley.sevenelements.entity.CrystallizeShardEntity;
import io.github.xrickastley.sevenelements.entity.MoondriftFormationEntity;
import io.github.xrickastley.sevenelements.entity.MoondriftRockEntity;
import io.github.xrickastley.sevenelements.entity.SevenElementsEntityType;
import io.github.xrickastley.sevenelements.factory.SevenElementsComponents;
import io.github.xrickastley.sevenelements.util.SevenElementsTestContext.ElementalReactionCount;
import io.github.xrickastley.sevenelements.util.SevenElementsTestContext;

import net.fabricmc.fabric.api.gametest.v1.CustomTestMethodInvoker;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public final class SevenElementsGameTest implements CustomTestMethodInvoker {
	private static final InternalCooldownContext INTERNAL_COOLDOWN = InternalCooldownContext.ofDefault(null, "seven-elements:gametest");
	private static final BlockPos BASE_SPAWN_BLOCK_POS = new BlockPos(2, 2, 2);
	private static final Vec3 BASE_SPAWN_POS = Vec3.atBottomCenterOf(SevenElementsGameTest.BASE_SPAWN_BLOCK_POS);
	private static final String BASE_TEST_STRUCTURE = "seven-elements:base";

	private static final BlockPos LARGE_SPAWN_BLOCK_POS = new BlockPos(4, 2, 4);
	private static final Vec3 LARGE_SPAWN_POS = Vec3.atBottomCenterOf(SevenElementsGameTest.LARGE_SPAWN_BLOCK_POS);
	private static final String LARGE_TEST_STRUCTURE = "seven-elements:large";

	/* "Standard" Reactions */
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void overloaded(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.PYRO, 1.0);
		context.addElementalApplication(Element.ELECTRO, 1.0);

		context.expectReactions(ElementalReactions.OVERLOADED);

		context.killTestEntityAndEnd();
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void superconduct(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.CRYO, 1.0);
		context.addElementalApplication(Element.ELECTRO, 1.0);

		context.expectReactions(ElementalReactions.SUPERCONDUCT);

		context.killTestEntityAndEnd();
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void superconduct_freeze(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.CRYO, 1.0);
		context.addElementalApplication(Element.HYDRO, 1.0);
		context.addElementalApplication(Element.ELECTRO, 1.0);

		context.expectReactions(ElementalReactions.FROZEN, ElementalReactions.FROZEN_SUPERCONDUCT);

		context.killTestEntityAndEnd();
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void bloom_hydro(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.DENDRO, 1.0);
		context.addElementalApplication(Element.HYDRO, 1.0);

		context.expectReactions(ElementalReactions.HYDRO_BLOOM);
		context.assertEntityPresent(SevenElementsEntityType.DENDRO_CORE, SevenElementsGameTest.BASE_SPAWN_BLOCK_POS, 1);

		context.killTestEntityAndEnd();
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void bloom_dendro(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.HYDRO, 1.0);
		context.addElementalApplication(Element.DENDRO, 1.0);

		context.expectReactions(ElementalReactions.DENDRO_BLOOM);
		context.assertEntityPresent(SevenElementsEntityType.DENDRO_CORE, SevenElementsGameTest.BASE_SPAWN_BLOCK_POS, 1);

		context.killTestEntityAndEnd();
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void bloom_quicken(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.DENDRO, 1.0);
		context.addElementalApplication(Element.ELECTRO, 1.0);
		context.addElementalApplication(Element.HYDRO, 1.0);

		context.expectReactions(ElementalReactions.QUICKEN, ElementalReactions.QUICKEN_BLOOM);
		context.assertEntityPresent(SevenElementsEntityType.DENDRO_CORE, SevenElementsGameTest.BASE_SPAWN_BLOCK_POS, 1);

		context.killTestEntityAndEnd();
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void vaporize_forward(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		final float damage = 5.0f;

		context.addElementalApplication(Element.PYRO, 1.0);
		context.dealElementalDamage(
			new ElementalDamageSource(
				context.getLevel().damageSources().generic(),
				ElementalApplication.builder()
					.element(Element.HYDRO)
					.gaugeUnits(1.0),
				SevenElementsGameTest.INTERNAL_COOLDOWN
			),
			damage
		);

		context.expectTestEntity(e -> e.getHealth() == e.getMaxHealth() - (damage * 2));
		context.killTestEntityAndEnd();
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void vaporize_reverse(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		final float damage = 5.0f;

		context.addElementalApplication(Element.HYDRO, 1.0);
		context.dealElementalDamage(
			new ElementalDamageSource(
				context.getLevel().damageSources().generic(),
				ElementalApplication.builder()
					.element(Element.PYRO)
					.gaugeUnits(1.0),
				SevenElementsGameTest.INTERNAL_COOLDOWN
			),
			damage
		);

		context.expectTestEntity(e -> e.getHealth() == e.getMaxHealth() - (damage * 1.5f));
		context.killTestEntityAndEnd();
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void melt_forward_cryo(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		final float damage = 5.0f;

		context.addElementalApplication(Element.CRYO, 1.0);
		context.dealElementalDamage(
			new ElementalDamageSource(
				context.getLevel().damageSources().generic(),
				ElementalApplication.builder()
					.element(Element.PYRO)
					.gaugeUnits(1.0),
				SevenElementsGameTest.INTERNAL_COOLDOWN
			),
			damage
		);

		context.expectTestEntity(e -> e.getHealth() == e.getMaxHealth() - (damage * 2));
		context.killTestEntityAndEnd();
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void melt_forward_freeze(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		final float damage = 5.0f;

		context.addElementalApplication(Element.CRYO, 1.0);
		context.addElementalApplication(Element.HYDRO, 1.0);
		context.dealElementalDamage(
			new ElementalDamageSource(
				context.getLevel().damageSources().generic(),
				ElementalApplication.builder()
					.element(Element.PYRO)
					.gaugeUnits(1.0),
				SevenElementsGameTest.INTERNAL_COOLDOWN
			),
			damage
		);

		context.expectTestEntity(e -> e.getHealth() == e.getMaxHealth() - (damage * 2));
		context.killTestEntityAndEnd();
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void melt_reverse(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		final float damage = 5.0f;

		context.addElementalApplication(Element.PYRO, 1.0);
		context.dealElementalDamage(
			new ElementalDamageSource(
				context.getLevel().damageSources().generic(),
				ElementalApplication.builder()
					.element(Element.CRYO)
					.gaugeUnits(1.0),
				SevenElementsGameTest.INTERNAL_COOLDOWN
			),
			damage
		);

		context.expectTestEntity(e -> e.getHealth() == e.getMaxHealth() - (damage * 1.5f));
		context.killTestEntityAndEnd();
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void quicken(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.DENDRO, 1.0);
		context.addElementalApplication(Element.ELECTRO, 1.0);

		context.expectOnlyAppliedElements(Element.QUICKEN);
		context.expectReactions(ElementalReactions.QUICKEN);

		context.killTestEntityAndEnd();
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void quicken_spread(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.DENDRO, 1.0);
		context.addElementalApplication(Element.ELECTRO, 1.0);

		context.expectOnlyAppliedElements(Element.QUICKEN);
		context.expectReactions(ElementalReactions.QUICKEN);

		context.addElementalApplication(Element.DENDRO, 1.0);

		context.expectOnlyAppliedElements(Element.QUICKEN, Element.DENDRO);
		context.expectReactionOrder(ElementalReactions.QUICKEN, ElementalReactions.SPREAD);
		context.expectReactionCount(
			new ElementalReactionCount(ElementalReactions.QUICKEN, 1),
			new ElementalReactionCount(ElementalReactions.SPREAD, 1)
		);

		context.killTestEntityAndEnd();
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void quicken_aggravate(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.DENDRO, 1.0);
		context.addElementalApplication(Element.ELECTRO, 1.0);

		context.expectOnlyAppliedElements(Element.QUICKEN);
		context.expectReactions(ElementalReactions.QUICKEN);

		context.addElementalApplication(Element.ELECTRO, 1.0);

		context.expectOnlyAppliedElements(Element.QUICKEN, Element.ELECTRO);
		context.expectReactionOrder(ElementalReactions.QUICKEN, ElementalReactions.AGGRAVATE);
		context.expectReactionCount(
			new ElementalReactionCount(ElementalReactions.QUICKEN, 1),
			new ElementalReactionCount(ElementalReactions.AGGRAVATE, 1)
		);

		context.killTestEntityAndEnd();
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE, maxTicks = 100)
	public final void electro_charged(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.HYDRO, 2.0);
		context.addElementalApplication(Element.ELECTRO, 2.0);

		// 20 - cooldown; 4 - expected counts; 1 - off by one to account for tick 0, +1 ensures no "race condition" possibility
		context.runAtTickTime((20 * (4 - 1)) + 1, () -> {
			context.expectReactionCount(
				new ElementalReactionCount(ElementalReactions.ELECTRO_CHARGED, 4)
			);

			context.killTestEntityAndEnd();
		});
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void burning(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.PYRO, 1.0);
		context.addElementalApplication(Element.DENDRO, 1.0);

		context.expectReactions(ElementalReactions.BURNING);

		context.killTestEntityAndEnd();
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void frozen(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.CRYO, 1.0);
		context.addElementalApplication(Element.HYDRO, 1.0);

		context.expectOnlyAppliedElements(Element.FREEZE);
		context.expectReactions(ElementalReactions.FROZEN);

		context.killTestEntityAndEnd();
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void shatter_geo(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.CRYO, 1.0);
		context.addElementalApplication(Element.HYDRO, 1.0);

		context.expectOnlyAppliedElements(Element.FREEZE);
		context.expectReactions(ElementalReactions.FROZEN);

		context.addElementalApplication(Element.GEO, 1.0);

		context.expectOnlyAppliedElements();
		context.expectReactions(ElementalReactions.FROZEN, ElementalReactions.GEO_SHATTER);

		context.killTestEntityAndEnd();
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void shatter_heavy(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS.add(0, 0, -1));

		context.addElementalApplication(Element.CRYO, 1.0);
		context.addElementalApplication(Element.HYDRO, 1.0);

		context.expectOnlyAppliedElements(Element.FREEZE);
		context.expectReactions(ElementalReactions.FROZEN);

		final Mob attacker = context.spawn(EntityTypes.VINDICATOR, SevenElementsGameTest.BASE_SPAWN_POS.add(0, 0, 1));

		attacker.setNoAi(true);
		attacker.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
		attacker.doHurtTarget(context.getLevel(), context.getTestEntity());

		context.expectOnlyAppliedElements();
		context.expectReactions(ElementalReactions.FROZEN, ElementalReactions.SHATTER);

		context.killAllEntitiesOfClass(Vindicator.class);
		context.killTestEntityAndEnd();
	}

	private final void baseSwirl(SevenElementsTestContext context, Element swirl, ElementalReaction expected, boolean spreadOnly) {
		this.baseSwirl(context, swirl, swirl, expected, spreadOnly);
	}

	private final void baseSwirl(SevenElementsTestContext context, Element swirl, Element expectedSwirledElement, ElementalReaction expectedReaction, boolean spreadOnly) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS.add(0, 0, -1));

		final Villager other = context.spawn(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS.add(0, 0, 1));

		context.addElementalApplication(swirl, 2.0);
		context.addElementalApplication(Element.ANEMO, 1.0);

		context.expectReactions(expectedReaction);
		context.expectAppliedElements(swirl);

		context.setTestEntity(other);
		context.expectAppliedElements(expectedSwirledElement);

		if (spreadOnly)
			context.assertValueEqual(context.getTestEntity().getHealth(), context.getTestEntity().getMaxHealth(), Component.literal("health"));

		context.killAllEntities();
		context.end();
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void pyro_swirl(SevenElementsTestContext context) {
		this.baseSwirl(context, Element.PYRO, ElementalReactions.PYRO_SWIRL, false);
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void hydro_swirl(SevenElementsTestContext context) {
		this.baseSwirl(context, Element.HYDRO, ElementalReactions.HYDRO_SWIRL, true);
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void electro_swirl(SevenElementsTestContext context) {
		this.baseSwirl(context, Element.ELECTRO, ElementalReactions.ELECTRO_SWIRL, false);
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void cryo_swirl(SevenElementsTestContext context) {
		this.baseSwirl(context, Element.CRYO, ElementalReactions.CRYO_SWIRL, false);
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void frozen_swirl(SevenElementsTestContext context) {
		this.baseSwirl(context, Element.FREEZE, Element.CRYO, ElementalReactions.FROZEN_SWIRL, false);
	}

	private final void baseCrystallize(SevenElementsTestContext context, Element crystallize, ElementalReaction expected) {
		this.baseCrystallize(context, ElementalApplication.builder().element(crystallize).gaugeUnits(1.0).isFromAttack(), crystallize, expected);
	}

	private final void baseCrystallize(SevenElementsTestContext context, ElementalApplication.Builder element, Element shieldElement, ElementalReaction expected) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(element);
		context.addElementalApplication(Element.GEO, 1.0);

		context.expectReactions(expected);
		context.assertEntityPresent(SevenElementsEntityType.CRYSTALLIZE_SHARD, SevenElementsGameTest.BASE_SPAWN_BLOCK_POS, 1);

		final CrystallizeShardEntity crystallizeShard = context
			.getEntities(SevenElementsEntityType.CRYSTALLIZE_SHARD, SevenElementsGameTest.BASE_SPAWN_BLOCK_POS, 1)
			.get(0);

		context.assertValueEqual(crystallizeShard.getElement(), shieldElement, Component.literal("Crystallize Shield element"));
		context.killTestEntityAndEnd();
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void pyro_crystallize(SevenElementsTestContext context) {
		this.baseCrystallize(context, Element.PYRO, ElementalReactions.PYRO_CRYSTALLIZE);
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void hydro_crystallize(SevenElementsTestContext context) {
		this.baseCrystallize(context, Element.HYDRO, ElementalReactions.HYDRO_CRYSTALLIZE);
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void electro_crystallize(SevenElementsTestContext context) {
		this.baseCrystallize(context, Element.ELECTRO, ElementalReactions.ELECTRO_CRYSTALLIZE);
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void cryo_crystallize(SevenElementsTestContext context) {
		this.baseCrystallize(context, Element.CRYO, ElementalReactions.CRYO_CRYSTALLIZE);
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void frozen_crystallize(SevenElementsTestContext context) {
		this.baseCrystallize(context, ElementalApplication.builder().element(Element.FREEZE).gaugeUnits(9.0), Element.CRYO, ElementalReactions.FROZEN_CRYSTALLIZE);
	}



	/* Double Auras */
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void cryo_dendro_double_aura(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.CRYO, 1.0);
		context.addElementalApplication(Element.DENDRO, 1.0);

		context.expectOnlyAppliedElements(Element.CRYO, Element.DENDRO);

		context.killTestEntityAndEnd();
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void hydro_electro_electro_charged(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.HYDRO, 1.0);
		context.addElementalApplication(Element.ELECTRO, 1.0);

		context.expectOnlyAppliedElements(Element.ELECTRO, Element.HYDRO);

		context.killTestEntityAndEnd();
	}



	/* Theory Mechanics */
	/* Electro + Hydro - Simultaneous Reaction Priorities */
	// Electro + Hydro => + Pyro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void overvape_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.ELECTRO, 1.0);
		context.addElementalApplication(Element.HYDRO, 1.0);
		context.addElementalApplication(Element.PYRO, 1.0);

		context.expectReactionOrder(ElementalReactions.ELECTRO_CHARGED, ElementalReactions.OVERLOADED, ElementalReactions.PYRO_VAPORIZE);

		context.killTestEntityAndEnd();
	}

	// Electro + Hydro => + Cryo
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void superfreeze_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.ELECTRO, 1.0);
		context.addElementalApplication(Element.HYDRO, 1.0);
		context.addElementalApplication(Element.CRYO, 1.0);

		context.expectReactionOrder(ElementalReactions.ELECTRO_CHARGED, ElementalReactions.SUPERCONDUCT, ElementalReactions.FROZEN);

		context.killTestEntityAndEnd();
	}

	// Electro + Hydro => + Anemo
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void hydro_electro_double_swirl_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.ELECTRO, 1.0);
		context.addElementalApplication(Element.HYDRO, 1.0);
		context.addElementalApplication(Element.ANEMO, 1.0);

		context.expectReactionOrder(ElementalReactions.ELECTRO_CHARGED, ElementalReactions.ELECTRO_SWIRL, ElementalReactions.HYDRO_SWIRL);

		context.killTestEntityAndEnd();
	}

	// Electro + Hydro => + Geo
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void hydro_electro_double_crystallize_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.ELECTRO, 1.0);
		context.addElementalApplication(Element.HYDRO, 1.0);
		context.addElementalApplication(Element.GEO, 1.0);

		context.expectReactionOrder(ElementalReactions.ELECTRO_CHARGED, ElementalReactions.ELECTRO_CRYSTALLIZE, ElementalReactions.HYDRO_CRYSTALLIZE);

		context.killTestEntityAndEnd();
	}

	// 2U Electro + 2U Hydro => + 2U Dendro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void quickbloom_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.ELECTRO, 2.0);
		context.addElementalApplication(Element.HYDRO, 2.0);
		context.addElementalApplication(Element.DENDRO, 2.0);

		context.expectReactionOrder(ElementalReactions.ELECTRO_CHARGED, ElementalReactions.QUICKEN, ElementalReactions.DENDRO_BLOOM);

		context.killTestEntityAndEnd();
	}

	// 2U Electro + 4U Hydro => + 2U Dendro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void quickbloom_overflow_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.ELECTRO, 2.0);
		context.addElementalApplication(Element.HYDRO, 4.0);
		context.addElementalApplication(Element.DENDRO, 2.0);

		context.expectReactionOrder(ElementalReactions.ELECTRO_CHARGED, ElementalReactions.QUICKEN, ElementalReactions.DENDRO_BLOOM, ElementalReactions.QUICKEN_BLOOM);

		context.killTestEntityAndEnd();
	}


	/* Quicken + Electro - Simultaneous Reaction Priorities */
	// Quicken + Electro => + Dendro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void quickspread_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.ELECTRO, 1.0);
		context.addElementalApplication(Element.DENDRO, 1.0);
		context.expectReactions(ElementalReactions.QUICKEN);

		context.addElementalApplication(Element.ELECTRO, 1.0);
		context.expectReactionOrder(ElementalReactions.QUICKEN, ElementalReactions.AGGRAVATE);

		context.addElementalApplication(Element.DENDRO, 1.0);
		context.expectReactionOrder(ElementalReactions.QUICKEN, ElementalReactions.AGGRAVATE, ElementalReactions.SPREAD, ElementalReactions.QUICKEN);

		context.killTestEntityAndEnd();
	}

	// 1.6U Quicken + 2U Electro => + 1U Hydro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void bloom_charged_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.ELECTRO, 2.0);
		context.addElementalApplication(Element.DENDRO, 2.0);
		context.expectReactions(ElementalReactions.QUICKEN);

		context.addElementalApplication(Element.ELECTRO, 2.0);
		context.expectReactionOrder(ElementalReactions.QUICKEN, ElementalReactions.AGGRAVATE);

		context.addElementalApplication(Element.HYDRO, 1.0);
		context.expectReactionOrder(ElementalReactions.QUICKEN, ElementalReactions.AGGRAVATE, ElementalReactions.QUICKEN_BLOOM);

		context.killTestEntityAndEnd();
	}

	// 1.6U Quicken + 2U Electro => + 2U Hydro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void bloom_charged_overflow_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.ELECTRO, 2.0);
		context.addElementalApplication(Element.DENDRO, 2.0);
		context.expectReactions(ElementalReactions.QUICKEN);

		context.addElementalApplication(Element.ELECTRO, 2.0);
		context.expectReactionOrder(ElementalReactions.QUICKEN, ElementalReactions.AGGRAVATE);

		context.addElementalApplication(Element.HYDRO, 2.0);
		context.expectReactionOrder(ElementalReactions.QUICKEN, ElementalReactions.AGGRAVATE, ElementalReactions.QUICKEN_BLOOM, ElementalReactions.ELECTRO_CHARGED);

		context.killTestEntityAndEnd();
	}

	// 1.6U Quicken + 2U Electro => + 1U Hydro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void overburn_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.ELECTRO, 2.0);
		context.addElementalApplication(Element.DENDRO, 2.0);
		context.expectReactions(ElementalReactions.QUICKEN);

		context.addElementalApplication(Element.ELECTRO, 2.0);
		context.expectReactionOrder(ElementalReactions.QUICKEN, ElementalReactions.AGGRAVATE);

		context.addElementalApplication(Element.PYRO, 1.0);
		context.expectReactionOrder(ElementalReactions.QUICKEN, ElementalReactions.AGGRAVATE, ElementalReactions.OVERLOADED);

		context.killTestEntityAndEnd();
	}

	// 1.6U Quicken + 2U Electro => + 2U Hydro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void overburn_overflow_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.ELECTRO, 2.0);
		context.addElementalApplication(Element.DENDRO, 2.0);
		context.expectReactions(ElementalReactions.QUICKEN);

		context.addElementalApplication(Element.ELECTRO, 2.0);
		context.expectReactionOrder(ElementalReactions.QUICKEN, ElementalReactions.AGGRAVATE);

		context.addElementalApplication(Element.PYRO, 4.0);
		context.expectReactionOrder(ElementalReactions.QUICKEN, ElementalReactions.AGGRAVATE, ElementalReactions.OVERLOADED, ElementalReactions.QUICKEN_BURNING);

		context.killTestEntityAndEnd();
	}


	/* Quicken + Dendro - Simultaneous Reaction Priorities */
	// Quicken + Dendro => + Electro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void quicken_aggravate_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.ELECTRO, 1.0);
		context.addElementalApplication(Element.DENDRO, 1.0);
		context.expectReactions(ElementalReactions.QUICKEN);

		context.addElementalApplication(Element.DENDRO, 1.0);
		context.expectReactionOrder(ElementalReactions.QUICKEN, ElementalReactions.SPREAD);

		context.addElementalApplication(Element.ELECTRO, 1.0);
		context.expectReactionOrder(ElementalReactions.QUICKEN, ElementalReactions.SPREAD, ElementalReactions.AGGRAVATE, ElementalReactions.QUICKEN);

		context.killTestEntityAndEnd();
	}

	// Quicken + Dendro => + Pyro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void quickburn_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.ELECTRO, 1.0);
		context.addElementalApplication(Element.DENDRO, 1.0);
		context.expectReactions(ElementalReactions.QUICKEN);

		context.addElementalApplication(Element.DENDRO, 1.0);
		context.expectReactionOrder(ElementalReactions.QUICKEN, ElementalReactions.SPREAD);

		context.addElementalApplication(Element.PYRO, 1.0);
		context.expectReactionOrder(ElementalReactions.QUICKEN, ElementalReactions.SPREAD, ElementalReactions.BURNING);

		context.killTestEntityAndEnd();
	}

	// Quicken + Dendro => + Hydro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void quickbloom_dendro_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.ELECTRO, 1.0);
		context.addElementalApplication(Element.DENDRO, 1.0);
		context.expectReactions(ElementalReactions.QUICKEN);

		context.addElementalApplication(Element.DENDRO, 1.0);
		context.expectReactionOrder(ElementalReactions.QUICKEN, ElementalReactions.SPREAD);

		context.addElementalApplication(Element.HYDRO, 1.0);
		context.expectReactionOrder(ElementalReactions.QUICKEN, ElementalReactions.SPREAD, ElementalReactions.HYDRO_BLOOM);

		context.killTestEntityAndEnd();
	}


	/* Cryo + Dendro - Simultaneous Reaction Priorities */
	// Cryo + Dendro => + Pyro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void burnmelt_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.CRYO, 1.0);
		context.addElementalApplication(Element.DENDRO, 1.0);
		context.addElementalApplication(Element.PYRO, 1.0);

		context.expectReactionOrder(ElementalReactions.PYRO_CRYO_MELT, ElementalReactions.BURNING);

		context.killTestEntityAndEnd();
	}

	// Cryo + Dendro => + Electro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void superquicken_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.CRYO, 1.0);
		context.addElementalApplication(Element.DENDRO, 1.0);
		context.addElementalApplication(Element.ELECTRO, 1.0);

		context.expectReactionOrder(ElementalReactions.SUPERCONDUCT, ElementalReactions.QUICKEN);

		context.killTestEntityAndEnd();
	}

	// Cryo + Dendro => + Hydro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void fridge_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.CRYO, 1.0);
		context.addElementalApplication(Element.DENDRO, 1.0);
		context.addElementalApplication(Element.HYDRO, 1.0);

		context.expectReactionOrder(ElementalReactions.FROZEN, ElementalReactions.HYDRO_BLOOM);

		context.killTestEntityAndEnd();
	}


	/* Cryo + Quicken - Simultaneous Reaction Priorities */
	// Cryo + Quicken => + Pyro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void quicken_burnmelt_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.DENDRO, 1.0);
		context.addElementalApplication(Element.ELECTRO, 1.0);

		context.addElementalApplication(Element.CRYO, 1.0);

		context.addElementalApplication(Element.PYRO, 1.0);

		context.expectReactionOrder(ElementalReactions.QUICKEN, ElementalReactions.PYRO_CRYO_MELT, ElementalReactions.QUICKEN_BURNING);

		context.killTestEntityAndEnd();
	}

	// Cryo + Quicken => + Electro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void quicken_superaggravate_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.DENDRO, 1.0);
		context.addElementalApplication(Element.ELECTRO, 1.0);

		context.addElementalApplication(Element.CRYO, 1.0);

		context.addElementalApplication(Element.ELECTRO, 1.0);

		context.expectReactionOrder(ElementalReactions.QUICKEN, ElementalReactions.AGGRAVATE, ElementalReactions.SUPERCONDUCT);

		context.killTestEntityAndEnd();
	}

	// Cryo + Quicken => + Hydro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void quicken_fridge_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.DENDRO, 1.0);
		context.addElementalApplication(Element.ELECTRO, 1.0);

		context.addElementalApplication(Element.CRYO, 1.0);

		context.addElementalApplication(Element.HYDRO, 1.0);

		context.expectReactionOrder(ElementalReactions.QUICKEN, ElementalReactions.FROZEN, ElementalReactions.QUICKEN_BLOOM);

		context.killTestEntityAndEnd();
	}


	/* Cryo + Quicken + Dendro - Simultaneous Reaction Priorities */
	// Cryo + Quicken + Dendro => + Pyro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void quicken_dendro_burnmelt_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.DENDRO, 1.0);
		context.addElementalApplication(Element.ELECTRO, 1.0);

		context.addElementalApplication(Element.DENDRO, 1.0);

		context.addElementalApplication(Element.CRYO, 1.0);

		context.addElementalApplication(Element.PYRO, 1.0);

		context.expectReactionOrder(ElementalReactions.QUICKEN, ElementalReactions.SPREAD, ElementalReactions.PYRO_CRYO_MELT, ElementalReactions.BURNING);

		context.killTestEntityAndEnd();
	}

	// Cryo + Quicken + Dendro => + Electro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void quicken_dendro_superaggravate_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.DENDRO, 1.0);
		context.addElementalApplication(Element.ELECTRO, 1.0);

		context.addElementalApplication(Element.DENDRO, 1.0);

		context.addElementalApplication(Element.CRYO, 1.0);

		context.addElementalApplication(Element.ELECTRO, 1.0);

		context.expectReactionOrder(ElementalReactions.QUICKEN, ElementalReactions.SPREAD, ElementalReactions.AGGRAVATE, ElementalReactions.SUPERCONDUCT, ElementalReactions.QUICKEN);

		context.killTestEntityAndEnd();
	}

	// Cryo + Quicken + Dendro => + Hydro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void quicken_dendro_fridge_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.DENDRO, 1.0);
		context.addElementalApplication(Element.ELECTRO, 1.0);

		context.addElementalApplication(Element.DENDRO, 1.0);

		context.addElementalApplication(Element.CRYO, 1.0);

		context.addElementalApplication(Element.HYDRO, 1.0);

		context.expectReactionOrder(ElementalReactions.QUICKEN, ElementalReactions.SPREAD, ElementalReactions.FROZEN, ElementalReactions.HYDRO_BLOOM);

		context.killTestEntityAndEnd();
	}


	/* Freeze + Hydro - Simultaneous Reaction Priorities */
	// Freeze + Hydro => + Pyro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void freeze_hydro_melt_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.HYDRO, 2.0);
		context.addElementalApplication(Element.CRYO, 1.0);
		context.expectOnlyAppliedElements(Element.FREEZE, Element.HYDRO);
		context.expectReactions(ElementalReactions.FROZEN);

		context.addElementalApplication(Element.PYRO, 1.0);
		context.expectReactionOrder(ElementalReactions.FROZEN, ElementalReactions.PYRO_FROZEN_MELT);

		context.killTestEntityAndEnd();
	}

	// Freeze + Hydro => + Electro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void freeze_hydro_superconduct_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.HYDRO, 4.0);
		context.addElementalApplication(Element.CRYO, 2.0);
		context.expectOnlyAppliedElements(Element.FREEZE, Element.HYDRO);
		context.expectReactions(ElementalReactions.FROZEN);

		context.addElementalApplication(Element.ELECTRO, 2.0);
		context.expectReactionOrder(ElementalReactions.FROZEN, ElementalReactions.FROZEN_SUPERCONDUCT);

		context.killTestEntityAndEnd();
	}

	// Freeze + Hydro => + Anemo
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void freeze_hydro_double_swirl_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.HYDRO, 4.0);
		context.addElementalApplication(Element.CRYO, 2.0);
		context.expectOnlyAppliedElements(Element.FREEZE, Element.HYDRO);
		context.expectReactions(ElementalReactions.FROZEN);

		context.addElementalApplication(Element.ANEMO, 2.0);
		context.expectReactionOrder(ElementalReactions.FROZEN, ElementalReactions.HYDRO_SWIRL, ElementalReactions.FROZEN_SWIRL);

		context.killTestEntityAndEnd();
	}

	// Freeze + Hydro => + Geo
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void freeze_hydro_shatterize_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.HYDRO, 2.0);
		context.addElementalApplication(Element.CRYO, 1.0);
		context.expectOnlyAppliedElements(Element.FREEZE, Element.HYDRO);
		context.expectReactions(ElementalReactions.FROZEN);

		context.addElementalApplication(Element.GEO, 1.0);
		context.expectReactionOrder(ElementalReactions.FROZEN, ElementalReactions.GEO_SHATTER, ElementalReactions.HYDRO_CRYSTALLIZE);

		context.killTestEntityAndEnd();
	}


	/* Freeze + Cryo - Simultaneous Reaction Priorities */
	// Freeze + Cryo => + Pyro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void freeze_cryo_melt_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.CRYO, 2.0);
		context.addElementalApplication(Element.HYDRO, 1.0);
		context.expectOnlyAppliedElements(Element.FREEZE, Element.CRYO);
		context.expectReactions(ElementalReactions.FROZEN);

		context.addElementalApplication(Element.PYRO, 1.0);
		context.expectReactionOrder(ElementalReactions.FROZEN, ElementalReactions.PYRO_CRYO_MELT);

		context.killTestEntityAndEnd();
	}

	// Freeze + Cryo => + Electro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void freeze_cryo_superconduct_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.CRYO, 2.0);
		context.addElementalApplication(Element.HYDRO, 1.0);
		context.expectOnlyAppliedElements(Element.FREEZE, Element.CRYO);
		context.expectReactions(ElementalReactions.FROZEN);

		context.addElementalApplication(Element.ELECTRO, 1.0);
		context.expectReactionOrder(ElementalReactions.FROZEN, ElementalReactions.SUPERCONDUCT);

		context.killTestEntityAndEnd();
	}

	// Freeze + Cryo => + Anemo
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void freeze_cryo_swirl_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.CRYO, 2.0);
		context.addElementalApplication(Element.HYDRO, 1.0);
		context.expectOnlyAppliedElements(Element.FREEZE, Element.CRYO);
		context.expectReactions(ElementalReactions.FROZEN);

		context.addElementalApplication(Element.ANEMO, 1.0);
		context.expectReactionOrder(ElementalReactions.FROZEN, ElementalReactions.CRYO_SWIRL);

		context.killTestEntityAndEnd();
	}

	// Freeze + Cryo => + Geo
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void freeze_cryo_shatterize_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.CRYO, 2.0);
		context.addElementalApplication(Element.HYDRO, 1.0);
		context.expectOnlyAppliedElements(Element.FREEZE, Element.CRYO);
		context.expectReactions(ElementalReactions.FROZEN);

		context.addElementalApplication(Element.GEO, 1.0);
		context.expectReactionOrder(ElementalReactions.FROZEN, ElementalReactions.GEO_SHATTER, ElementalReactions.CRYO_CRYSTALLIZE);

		context.killTestEntityAndEnd();
	}


	/* Burning + Pyro - Simultaneous Reaction Priorities */
	// 2U Burning + 2U Pyro => + 1U Hydro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void burning_vaporize_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.PYRO, 2.0);
		context.addElementalApplication(Element.DENDRO, 2.0);

		context.addElementalApplication(Element.HYDRO, 1.0);
		context.expectReactionOrder(ElementalReactions.BURNING, ElementalReactions.HYDRO_VAPORIZE);

		context.killTestEntityAndEnd();
	}

	// 2U Burning + 2U Pyro => + 1U Electro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void burning_overloaded_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.PYRO, 2.0);
		context.addElementalApplication(Element.DENDRO, 2.0);

		context.addElementalApplication(Element.ELECTRO, 1.0);
		context.expectReactionOrder(ElementalReactions.BURNING, ElementalReactions.OVERLOADED);

		context.killTestEntityAndEnd();
	}

	// Burning + Pyro => + Anemo
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void burning_swirl_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.PYRO, 1.0);
		context.addElementalApplication(Element.DENDRO, 1.0);

		context.addElementalApplication(Element.ANEMO, 1.0);
		context.expectReactionOrder(ElementalReactions.BURNING, ElementalReactions.PYRO_SWIRL);

		context.killTestEntityAndEnd();
	}

	// Burning + Pyro => + Geo
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void burning_crystallize_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.PYRO, 1.0);
		context.addElementalApplication(Element.DENDRO, 1.0);

		context.addElementalApplication(Element.GEO, 1.0);
		context.expectReactionOrder(ElementalReactions.BURNING, ElementalReactions.PYRO_CRYSTALLIZE);

		context.killTestEntityAndEnd();
	}


	/* Pyro/Burning + Dendro - Simultaneous Reaction Priorities */
	// 2U Burning + 2U Pyro + 2U Dendro => + 2U Hydro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void burning_vapebloom_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.PYRO, 1.0);
		context.addElementalApplication(Element.DENDRO, 1.0);

		context.addElementalApplication(Element.HYDRO, 1.0);
		context.expectReactionOrder(ElementalReactions.BURNING, ElementalReactions.HYDRO_VAPORIZE, ElementalReactions.HYDRO_BLOOM);

		context.killTestEntityAndEnd();
	}

	// 2U Burning + 2U Pyro + 2U Dendro => + 4U Electro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void burning_quickloaded_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.PYRO, 1.0);
		context.addElementalApplication(Element.DENDRO, 1.0);

		context.addElementalApplication(Element.ELECTRO, 2.0);
		context.expectReactionOrder(ElementalReactions.BURNING, ElementalReactions.OVERLOADED, ElementalReactions.QUICKEN);

		context.killTestEntityAndEnd();
	}


	/* Pyro/Burning + Quicken - Simultaneous Reaction Priorities */
	// 2U Burning + 2U Pyro + 1.6U Quicken => + 2U Hydro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void burning_quickbloom_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.DENDRO, 1.0);
		context.addElementalApplication(Element.ELECTRO, 1.0);

		context.addElementalApplication(Element.PYRO, 1.0);

		context.addElementalApplication(Element.HYDRO, 1.0);
		context.expectReactionOrder(ElementalReactions.QUICKEN, ElementalReactions.QUICKEN_BURNING, ElementalReactions.HYDRO_VAPORIZE, ElementalReactions.QUICKEN_BLOOM);

		context.killTestEntityAndEnd();
	}

	// 2U Burning + 2U Pyro + 1.6U Quicken => + 4U Electro
	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void burning_overaggravate_interaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.DENDRO, 1.0);
		context.addElementalApplication(Element.ELECTRO, 1.0);

		context.addElementalApplication(Element.PYRO, 1.0);

		context.addElementalApplication(Element.ELECTRO, 1.0);
		context.expectReactionOrder(ElementalReactions.QUICKEN, ElementalReactions.QUICKEN_BURNING, ElementalReactions.AGGRAVATE, ElementalReactions.OVERLOADED);

		context.killTestEntityAndEnd();
	}



	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void no_aggravate_on_other_reaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.DENDRO, 1.0);
		context.addElementalApplication(Element.ELECTRO, 1.0);
		context.addElementalApplication(Element.ELECTRO, 1.0);

		context.addElementalApplication(Element.GEO, 1.0);
		context.expectReactionOrder(ElementalReactions.QUICKEN, ElementalReactions.AGGRAVATE, ElementalReactions.ELECTRO_CRYSTALLIZE);

		context.killTestEntityAndEnd();
	}



	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void no_spread_on_other_reaction(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.DENDRO, 1.0);
		context.addElementalApplication(Element.ELECTRO, 1.0);
		context.addElementalApplication(Element.DENDRO, 1.0);

		context.addElementalApplication(Element.GEO, 1.0);
		context.expectReactionOrder(ElementalReactions.QUICKEN, ElementalReactions.SPREAD);

		context.killTestEntityAndEnd();
	}



	@GameTest(structure = SevenElementsGameTest.LARGE_TEST_STRUCTURE, maxTicks = 100)
	public final void lunar_charged(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.LARGE_SPAWN_POS);

		context.addElementalApplication(Element.HYDRO, 2.0, Set.of(ElementalAttributes.MOONSIGN));
		context.addElementalApplication(Element.ELECTRO, 2.0);

		context.expectReactions(ElementalReactions.LUNAR_CHARGED);
		context.assertEntityPresent(SevenElementsEntityType.LUNAR_THUNDERCLOUD, SevenElementsGameTest.LARGE_SPAWN_BLOCK_POS, 5);

		// 40 - cooldown; 3 - expected counts; 1 - off by one to account for tick 0, +1 ensures no "race condition" possibility
		context.runAtTickTime((40 * (3 - 1)) + 1, () -> {
			context.expectReactionCount(
				new ElementalReactionCount(ElementalReactions.LUNAR_CHARGED, 3)
			);

			context.killTestEntityAndEnd();
		});
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE, maxTicks = 100)
	public final void lunar_bloom(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS.add(0, 0, -1));

		context.addElementalApplication(Element.HYDRO, 1.0, Set.of(ElementalAttributes.MOONSIGN));

		final Mob attacker = context.spawn(EntityTypes.VINDICATOR, SevenElementsGameTest.BASE_SPAWN_POS.add(0, 0, 1));
		final ItemStack stack = new ItemStack(Items.IRON_AXE);

		stack.set(SevenElementsComponents.ELEMENTAL_INFUSION_COMPONENT, new ElementalInfusionComponent(
			ElementalApplication.builder()
				.element(Element.DENDRO)
				.gaugeUnits(1.0),
			InternalCooldownContext.builder()
				.tag(InternalCooldownTag.of("seven-elements:elemental_infusion"))
				.type(InternalCooldownType.DEFAULT)
		));

		attacker.setNoAi(true);
		attacker.setItemSlot(EquipmentSlot.MAINHAND, stack);
		attacker.doHurtTarget(context.getLevel(), context.getTestEntity());

		context.expectReactions(ElementalReactions.LUNAR_DENDRO_BLOOM);

		// 2.5s * 20 ticks/s
		context.runAtTickTime(50 + 1, () -> {
			context.assertValueEqual(ElementComponent.KEY.get(attacker).getVerdantDew().getAmount(), 1, Component.literal("attacker's Verdant Dew"));

			context.killAllEntitiesOfClass(Vindicator.class);
			context.killTestEntityAndEnd();
		});
	}

	@GameTest(structure = SevenElementsGameTest.BASE_TEST_STRUCTURE)
	public final void lunar_crystallize(SevenElementsTestContext context) {
		context.spawnTestEntity(EntityTypes.VILLAGER, SevenElementsGameTest.BASE_SPAWN_POS);

		context.addElementalApplication(Element.HYDRO, 2.0, Set.of(ElementalAttributes.MOONSIGN));
		context.addElementalApplication(Element.GEO, 1.0);

		context.expectReactions(ElementalReactions.LUNAR_CRYSTALLIZE);
		context.assertEntityPresent(SevenElementsEntityType.MOONDRIFT_FORMATION, SevenElementsGameTest.BASE_SPAWN_BLOCK_POS, 1);

		context.addElementalApplication(Element.GEO, 1.0);
		context.addElementalApplication(Element.GEO, 1.0);

		context.expectReactionCount(
			new ElementalReactionCount(ElementalReactions.LUNAR_CRYSTALLIZE, 3)
		);

		context.runAtTickTime(4, () -> {
			context.assertEntityPresent(SevenElementsEntityType.MOONDRIFT_ROCK, SevenElementsGameTest.BASE_SPAWN_BLOCK_POS, 8);

			context.killAllEntitiesOfClass(MoondriftFormationEntity.class);
			context.killAllEntitiesOfClass(MoondriftRockEntity.class);
			context.killTestEntityAndEnd();
		});
	}



	@Override
	public final void invokeTestMethod(GameTestHelper context, Method method) throws ReflectiveOperationException {
		method.invoke(this, SevenElementsTestContext.of(context));
	}
}
