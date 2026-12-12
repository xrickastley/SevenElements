package io.github.xrickastley.sevenelements.util;

import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collector;
import java.util.stream.Stream;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.SevenElementsSidedImpl;
import io.github.xrickastley.sevenelements.util.text.StyleProperties;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class TextHelper {
	public static final Identifier GENSHIN_FONT = SevenElements.identifier("genshin");
	public static final FontDescription GENSHIN_FONT_SOURCE = new FontDescription.Resource(TextHelper.GENSHIN_FONT);

	public static MutableComponent font(String text, Identifier font) {
		return font(Component.literal(text), font);
	}

	public static MutableComponent font(MutableComponent text, Identifier font) {
		return text.setStyle(text.getStyle().withFont(new FontDescription.Resource(font)));
	}

	public static MutableComponent gradient(String text, int start, int end) {
		final MutableComponent result = Component.empty();

		final int startR = (start >>> 16) & 0xFF;
		final int startG = (start >>> 8) & 0xFF;
		final int startB = start & 0xFF;

		final int endR = (end >>> 16) & 0xFF;
		final int endG = (end >>> 8) & 0xFF;
		final int endB = end & 0xFF;

		for (int i = 0; i < text.length(); i++) {
			final double step = i / ((double) text.length() - 1);

			final int r = (int) Math.round(startR + (endR - startR) * step);
			final int g = (int) Math.round(startG + (endG - startG) * step);
			final int b = (int) Math.round(startB + (endB - startB) * step);

			final int color = (r << 16) | (g << 8) | b;

			result.append(
				Component.literal(String.valueOf(text.charAt(i)))
					.withStyle(Style.EMPTY.withColor(color))
			);
		}

		return result;
	}

	public static MutableComponent reaction(String translationKey, String color) {
		return TextHelper.reaction(translationKey, Color.fromRGBAHex(color));
	}

	public static MutableComponent reaction(String translationKey, Color color) {
		return TextHelper
			.font(Component.translatable(translationKey), TextHelper.GENSHIN_FONT)
			.withStyle(TextHelper.reactionStyle(color));
	}

	public static MutableComponent specialReaction(String translationKey, String color) {
		return TextHelper.specialReaction(translationKey, Color.fromRGBAHex(color));
	}

	public static MutableComponent specialReaction(String translationKey, Color color) {
		return TextHelper
			.font(Component.translatable(translationKey), TextHelper.GENSHIN_FONT)
			.withStyle(TextHelper.specialReactionStyle(color));
	}

	public static MutableComponent color(String text, Color color) {
		return TextHelper.color(text, color.asRGB());
	}

	public static MutableComponent color(String text, int rgbColor) {
		return Component.literal(text).withStyle(Style.EMPTY.withColor(rgbColor));
	}

	public static MutableComponent color(MutableComponent text, Color color) {
		return TextHelper.color(text, color.asRGB());
	}

	public static MutableComponent color(MutableComponent text, int rgbColor) {
		return text.withStyle(text.getStyle().withColor(rgbColor));
	}

	public static MutableComponent noModifiers(MutableComponent text) {
		return text.setStyle(
			text.getStyle()
				.withBold(false)
				.withItalic(false)
				.withStrikethrough(false)
				.withObfuscated(false)
				.withUnderlined(false)
		);
	}

	public static List<Component> wrapLines(Component text, int width) {
		return SevenElementsSidedImpl.getWrapLinesFunction().apply(text, width);
	}

	public static Vec3 getRandomTextPosFor(Entity entity) {
		return BoxUtil
			.randomPos(BoxUtil.multiply(entity.getBoundingBox(), 0.85, 0, 0.85))
			.add(0, ((Math.random() / 2) - 0.25) * 1.25, 0);
	}

	public static Style reactionStyle(String color) {
		return TextHelper.reactionStyle(Color.fromRGBAHex(color));
	}

	public static Style reactionStyle(Color color) {
		return TextHelper.reactionStyle(color.asTextColor());
	}

	public static Style reactionStyle(TextColor color) {
		return Style.EMPTY
			.withFont(new FontDescription.Resource(TextHelper.GENSHIN_FONT))
			.withColor(color);
	}

	public static Style specialReactionStyle(String color) {
		return TextHelper.specialReactionStyle(Color.fromRGBAHex(color), Colors.WHITE);
	}

	public static Style specialReactionStyle(String color, String gradientColor) {
		return TextHelper.specialReactionStyle(Color.fromRGBAHex(color), Color.fromRGBAHex(gradientColor));
	}

	public static Style specialReactionStyle(Color color) {
		return TextHelper.specialReactionStyle(color.asTextColor(), TextColor.fromRgb(0xffffff));
	}

	public static Style specialReactionStyle(Color color, Color gradientColor) {
		return TextHelper.specialReactionStyle(color.asTextColor(), gradientColor.asTextColor());
	}

	public static Style specialReactionStyle(TextColor color) {
		return TextHelper.specialReactionStyle(color, TextColor.fromRgb(0xffffff));
	}

	public static Style specialReactionStyle(TextColor color, TextColor gradientColor) {
		return Style.EMPTY
			.withFont(TextHelper.GENSHIN_FONT_SOURCE)
			.withColor(color)
			.withItalic(true)
			.withProperty(StyleProperties.GRADIENT_COLOR, gradientColor);
	}

	public static MutableComponent join(Component... texts) {
		return Stream.of(texts)
			.reduce(
				Component.empty(),
				MutableComponent::append,
				MutableComponent::append
			);
	}

	public static MutableComponent join(Object... texts) {
		return Stream.of(texts)
			.reduce(
				Component.empty(),
				(text, o) -> {
					if (o instanceof final CharSequence charSeq)
						return text.append(charSeq.toString());

					if (o instanceof final Component text2)
						return text.append(text2);

					throw new IllegalArgumentException("The provided text objects must either be an instance of CharSequence or Text! Received " + o.getClass().getTypeName());
				},
				MutableComponent::append
			);
	}

	/**
	 * {@return a {@code Collector} that concatenates Text elements into a single {@code Text}, in
	 * encounter order}
	 */
	public static Collector<Component, ?, Component> joiningCollector() {
		return TextHelper.joiningCollector(Component.empty());
	}

	/**
	 * {@return a {@code Collector} that concatenates Text elements, separated by the specified
	 * delimiter, in encounter order}
	 *
	 * @param delimiter The delimiter to be used between each element.
	 */
	public static Collector<Component, ?, Component> joiningCollector(Component delimiter) {
		return TextHelper.joiningCollector(delimiter, Component.empty(), Component.empty());
	}

	/**
	 * {@return a {@code Collector} that concatenates Text elements, separated by the specified
	 * delimiter, with the specified prefix and suffix, in encounter order}
	 *
	 * @param delimiter The delimiter to be used between each element.
	 * @param prefix The sequence of characters to be used at the beginning of the joined result.
	 * @param suffix The sequence of characters to be used at the end of the joined result.
	 */
	public static Collector<Component, ?, Component> joiningCollector(Component delimiter, Component prefix, Component suffix) {
		return new Collector<Component, MutableComponent, Component>() {
			private boolean useDelimiter;

			@Override
			public Supplier<MutableComponent> supplier() {
				return prefix.getString().isEmpty()
					? Component::empty
					: prefix::copy;
			}

			@Override
			public BiConsumer<MutableComponent, Component> accumulator() {
				return (a, b) -> {
					if (useDelimiter)
						a.append(delimiter);

					a.append(b);

					useDelimiter = useDelimiter || true;
				};
			}

			@Override
			public BinaryOperator<MutableComponent> combiner() {
				return (a, b) -> {
					this.accumulator().accept(a, b);

					return a;
				};
			}

			@Override
			public Function<MutableComponent, Component> finisher() {
				return text -> text.equals(prefix) ? Component.empty() : text.append(suffix);
			}

			@Override
			public Set<Characteristics> characteristics() {
				return Set.of();
			}
		};
	}
}
