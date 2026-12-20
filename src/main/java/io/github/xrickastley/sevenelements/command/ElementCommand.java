package io.github.xrickastley.sevenelements.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import java.util.List;
import java.util.stream.Collectors;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.command.argument.ElementArgumentType;
import io.github.xrickastley.sevenelements.command.argument.InternalCooldownTagType;
import io.github.xrickastley.sevenelements.component.ElementalAttunementComponent;
import io.github.xrickastley.sevenelements.component.ElementalInfusionComponent;
import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementHolder;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.element.InternalCooldownContext;
import io.github.xrickastley.sevenelements.element.InternalCooldownTag;
import io.github.xrickastley.sevenelements.element.InternalCooldownType;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;
import io.github.xrickastley.sevenelements.factory.SevenElementsComponents;
import io.github.xrickastley.sevenelements.registry.SevenElementsRegistryKeys;
import io.github.xrickastley.sevenelements.util.Array;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;
import io.github.xrickastley.sevenelements.util.Consumers;
import io.github.xrickastley.sevenelements.util.Functions;
import io.github.xrickastley.sevenelements.util.JavaScriptUtil;

import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.DoubleArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.Holder.Reference;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class ElementCommand {
	public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registryAccess) {
		dispatcher.register(
			Commands
				.literal("element")
				.requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
				.then(
					literal("apply")
					.then(
						argument("target", EntityArgument.entity())
						.then(
							argument("element", ElementArgumentType.element())
							.then(
								argument("gaugeUnits", DoubleArgument.doubleArg(0))
								.executes(ElementCommand::apply)
								.then(
									argument("isFromAttack", BooleanArgument.bool())
									.executes(ElementCommand::apply)
								)
							)
						)
					)
				)
				.then(
					literal("remove")
					.then(
						argument("target", EntityArgument.entity())
						.executes(ElementCommand::removeAllElements)
						.then(
							argument("element", ElementArgumentType.element())
							.executes(ElementCommand::removeElement)
						)
					)
				)
				.then(
					literal("reduce")
					.then(
						argument("target", EntityArgument.entity())
						.then(
							argument("element", ElementArgumentType.element())
							.then(
								argument("gaugeUnits", DoubleArgument.doubleArg(0))
								.executes(ElementCommand::reduceElement)
							)
						)
					)
				)
				.then(
					literal("query")
					.then(
						argument("target", EntityArgument.entity())
						.executes(ElementCommand::queryElements)
						.then(
							argument("element", ElementArgumentType.element())
							.executes(ElementCommand::queryElement)
						)
					)
				)
				.then(
					literal("infusion")
					.then(
						literal("apply")
						.then(
							argument("entity", EntityArgument.entity())
							.then(
								argument("element", ElementArgumentType.element())
								.then(
									argument("gaugeUnits", DoubleArgument.doubleArg(0))
									.executes(ElementCommand::infuse)
									.then(
										argument("tag", InternalCooldownTagType.tag())
										.executes(ElementCommand::infuse)
										.then(
											argument("type", ResourceArgument.resource(SevenElementsRegistryKeys.INTERNAL_COOLDOWN_TYPE))
											.executes(ElementCommand::infuse)
										)
									)
								)
							)
							.then(
								literal("random")
								.executes(ElementCommand::infuseRandom)
							)
						)
					)
					.then(
						literal("remove")
						.then(
							argument("entity", EntityArgument.entity())
							.executes(ElementCommand::infuseRemove)
						)
					)
				)
				.then(
					literal("attunement")
					.then(
						literal("apply")
						.then(
							argument("entity", EntityArgument.entity())
							.then(
								argument("element", ElementArgumentType.element())
								.executes(ElementCommand::attuneApply)
							)
						)
					)
					.then(
						literal("remove")
						.then(
							argument("entity", EntityArgument.entity())
							.executes(ElementCommand::attuneRemove)
						)
					)
				)
		);
	}

	private static int apply(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		final Entity entity = EntityArgument.getEntity(context, "target");
		final Element element = ElementArgumentType.getElement(context, "element");
		final double gaugeUnits = DoubleArgument.getDouble(context, "gaugeUnits");
		final boolean fromAttack = CommandUtils.getOrDefault(context, "isFromAttack", Boolean.class, true);

		if (!(entity instanceof final LivingEntity target))
			return CommandUtils.sendError(context, Component.translatable("commands.element.failed.entity", entity.getDisplayName()));

		final ElementComponent component = ElementComponent.KEY.get(target);
		final ElementalApplication application = ElementalApplication.create(target, element, gaugeUnits, fromAttack);
		final List<ElementalReaction> reactions = component.addElementalApplication(application.copy(), InternalCooldownContext.ofNone());

		return reactions.isEmpty()
			? CommandUtils.sendFeedback(context, Component.translatable("commands.element.apply", application.getText(), entity.getDisplayName()), true)
			: CommandUtils.sendFeedback(context, Component.translatable("commands.element.apply.reactions", application.getText(), entity.getDisplayName(), ComponentUtils.formatList(reactions, Functions.map(ElementalReaction::getId, Identifier::toString, Component::literal))), true);
	}

	private static int removeAllElements(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		final Entity entity = EntityArgument.getEntity(context, "target");

		if (!(entity instanceof final LivingEntity target))
			return CommandUtils.sendError(context, Component.translatable("commands.element.failed.entity", entity.getDisplayName()));

		final ElementComponent component = ElementComponent.KEY.get(target);
		final int removedElements = component
			.getAppliedElements()
			.stream()
			.peek(Consumers.map(ElementalApplication::getElement, component::clearElementalApplication))
			// Apparently Stream#count can choose to NOT traverse the Stream elements.
			.collect(Collectors.summingInt(h -> 1));

		ElementComponent.sync(target);

		return removedElements > 0
			? CommandUtils.sendFeedback(context, Component.translatable("commands.element.remove.multiple.success", entity.getDisplayName(), removedElements), true)
			: CommandUtils.sendError(context, Component.translatable("commands.element.remove.multiple.none", entity.getDisplayName()));
	}

	private static int removeElement(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		final Entity entity = EntityArgument.getEntity(context, "target");
		final Element element = ElementArgumentType.getElement(context, "element");

		if (!(entity instanceof final LivingEntity target))
			return CommandUtils.sendError(context, Component.translatable("commands.element.failed.entity", entity.getDisplayName()));

		final ElementComponent component = ElementComponent.KEY.get(target);
		final ElementHolder holder = component.getElementHolder(element);

		if (!holder.hasApplication())
			return CommandUtils.sendError(context, Component.translatable("commands.element.failed.none", entity.getDisplayName(), element.getText()));

		holder.set(null);

		ElementComponent.sync(entity);

		return CommandUtils.sendFeedback(context, Component.translatable("commands.element.remove", element.getText(true), entity.getDisplayName()), true);
	}

	private static int reduceElement(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		final Entity entity = EntityArgument.getEntity(context, "target");
		final Element element = ElementArgumentType.getElement(context, "element");
		final double gaugeUnits = DoubleArgument.getDouble(context, "gaugeUnits");

		if (!(entity instanceof final LivingEntity target))
			return CommandUtils.sendError(context, Component.translatable("commands.element.failed.entity", entity.getDisplayName()));

		final ElementComponent component = ElementComponent.KEY.get(target);
		final ElementHolder holder = component.getElementHolder(element);

		if (!holder.hasApplication())
			return CommandUtils.sendError(context, Component.translatable("commands.element.failed.none", entity.getDisplayName(), element.getText()));

		final double reducedGauge = holder
			.get()
			.reduceGauge(gaugeUnits);

		ElementComponent.sync(entity);

		return CommandUtils.sendFeedback(context, Component.translatable("commands.element.reduce", entity.getDisplayName(), element.getText(true), reducedGauge), true);
	}

	private static int queryElements(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		final Entity entity = EntityArgument.getEntity(context, "target");

		if (!(entity instanceof final LivingEntity target))
			return CommandUtils.sendError(context, Component.translatable("commands.element.failed.entity", entity.getDisplayName()));

		final ElementComponent component = ElementComponent.KEY.get(target);
		final Array<ElementalApplication> appliedElements = component.getAppliedElements();

		if (appliedElements.isEmpty())
			return CommandUtils.sendError(context, Component.translatable("commands.element.query.multiple.none", entity.getDisplayName()));

		return CommandUtils.sendFeedback(context, Component.translatable("commands.element.query.multiple.success", entity.getDisplayName(), ComponentUtils.formatList(appliedElements, ElementalApplication::getText)), true);
	}

	private static int queryElement(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		final Entity entity = EntityArgument.getEntity(context, "target");
		final Element element = ElementArgumentType.getElement(context, "element");

		if (!(entity instanceof final LivingEntity target))
			return CommandUtils.sendError(context, Component.translatable("commands.element.failed.entity", entity.getDisplayName()));

		final ElementComponent component = ElementComponent.KEY.get(target);
		final @Nullable ElementalApplication application = component.getElementHolder(element).get();

		if (application == null)
			return CommandUtils.sendError(context, Component.translatable("commands.element.query.single.none", entity.getDisplayName(), element.getText()));

		return CommandUtils.sendFeedback(context, Component.translatable("commands.element.query.single.success", entity.getDisplayName(), application.getText()), true);
	}

	private static int infuse(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		final Element element = ElementArgumentType.getElement(context, "element");
		final double gaugeUnits = DoubleArgument.getDouble(context, "gaugeUnits");
		final InternalCooldownTag tag = InternalCooldownTagType.getTagOrDefault(context, "tag", InternalCooldownTag.NONE);

		final @Nullable Reference<InternalCooldownType> typeRef = ClassInstanceUtil.cast(CommandUtils.getOrDefault(context, "type", Reference.class, null));
		final InternalCooldownType type = JavaScriptUtil.nullishCoalesing(
			ClassInstanceUtil.mapOrNull(typeRef, Reference::value),
			InternalCooldownType.DEFAULT
		);

		final Entity entity = EntityArgument.getEntity(context, "entity");

		if (!(entity instanceof final LivingEntity livingEntity))
			return CommandUtils.sendError(context, Component.translatable("commands.enchant.failed.entity", entity.getDisplayName()));

		final ItemStack stack = livingEntity.getMainHandItem();

		if (stack.isEmpty())
			return CommandUtils.sendError(context, Component.translatable("commands.enchant.failed.itemless", entity.getDisplayName()));

		final ElementalApplication.Builder infusionBuilder = ElementalApplication.builder()
			.element(element)
			.gaugeUnits(gaugeUnits);

		final InternalCooldownContext.Builder icdBuilder = InternalCooldownContext.builder()
			.tag(tag)
			.type(type);

		return ElementalInfusionComponent.applyInfusion(stack, infusionBuilder, icdBuilder)
			? CommandUtils.sendFeedback(context, Component.translatable("commands.element.infuse.apply.success", ElementalApplication.Builder.getText(infusionBuilder), InternalCooldownContext.Builder.getText(icdBuilder), entity.getDisplayName()), true)
			: CommandUtils.sendError(context, Component.translatable("commands.element.infuse.failed.incompatible", entity.getDisplayName(), element.getText()));
	}

	private static int infuseRandom(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		final Entity entity = EntityArgument.getEntity(context, "entity");

		if (!(entity instanceof final LivingEntity livingEntity))
			return CommandUtils.sendError(context, Component.translatable("commands.enchant.failed.entity", entity.getDisplayName()));

		final ItemStack stack = livingEntity.getMainHandItem();

		if (stack.isEmpty())
			return CommandUtils.sendError(context, Component.translatable("commands.enchant.failed.itemless", entity.getDisplayName()));

		ElementalInfusionComponent.generateAndApplyInfusion(stack, entity.level());

		final ElementalInfusionComponent infusion = stack.get(SevenElementsComponents.ELEMENTAL_INFUSION_COMPONENT);

		final Component elementText = ElementalApplication.Builder.getText(infusion.elementalInfusion());
		final Component icdText = InternalCooldownContext.Builder.getText(infusion.internalCooldown());

		return CommandUtils.sendFeedback(context, Component.translatable("commands.element.infuse.apply.success", elementText, icdText, entity.getDisplayName()), true);
	}

	private static int infuseRemove(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		final Entity entity = EntityArgument.getEntity(context, "entity");

		if (!(entity instanceof final LivingEntity livingEntity))
			return CommandUtils.sendError(context, Component.translatable("commands.enchant.failed.entity", entity.getDisplayName()));

		final ItemStack stack = livingEntity.getMainHandItem();

		if (stack.isEmpty())
			return CommandUtils.sendError(context, Component.translatable("commands.enchant.failed.itemless", entity.getDisplayName()));

		return ElementalInfusionComponent.removeInfusion(stack)
			? CommandUtils.sendFeedback(context, Component.translatable("commands.element.infuse.remove.success", entity.getDisplayName()), true)
			: CommandUtils.sendError(context, Component.translatable("commands.element.infuse.remove.none", entity.getDisplayName()));
	}

	private static int attuneApply(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		final Element element = ElementArgumentType.getElement(context, "element");
		final Entity entity = EntityArgument.getEntity(context, "entity");

		if (!(entity instanceof final LivingEntity livingEntity))
			return CommandUtils.sendError(context, Component.translatable("commands.enchant.failed.entity", entity.getDisplayName()));

		if (!ElementalAttunementComponent.isValidForAttunement(element))
			return CommandUtils.sendError(context, Component.translatable("commands.element.attune.failed.element", element.getText()));

		final ItemStack stack = livingEntity.getMainHandItem();

		if (stack.isEmpty())
			return CommandUtils.sendError(context, Component.translatable("commands.enchant.failed.itemless", entity.getDisplayName()));

		ElementalAttunementComponent.applyAttunement(stack, element);

		return CommandUtils.sendFeedback(context, Component.translatable("commands.element.attune.apply.success", element.getText(true), entity.getDisplayName()), true);
	}

	private static int attuneRemove(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		final Entity entity = EntityArgument.getEntity(context, "entity");

		if (!(entity instanceof final LivingEntity livingEntity))
			return CommandUtils.sendError(context, Component.translatable("commands.enchant.failed.entity", entity.getDisplayName()));

		final ItemStack stack = livingEntity.getMainHandItem();

		if (stack.isEmpty())
			return CommandUtils.sendError(context, Component.translatable("commands.enchant.failed.itemless", entity.getDisplayName()));

		return ElementalAttunementComponent.removeAttunement(stack)
			? CommandUtils.sendFeedback(context, Component.translatable("commands.element.attune.remove.success", entity.getDisplayName()), true)
			: CommandUtils.sendError(context, Component.translatable("commands.element.attune.remove.none", entity.getDisplayName()));
	}
}
