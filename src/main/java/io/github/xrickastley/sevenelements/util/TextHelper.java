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

import net.minecraft.entity.Entity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public final class TextHelper {
	public static final Identifier GENSHIN_FONT = SevenElements.identifier("genshin");
	public static final StyleSpriteSource GENSHIN_FONT_SOURCE = new StyleSpriteSource.Font(TextHelper.GENSHIN_FONT);

	public static MutableText font(String text, Identifier font) {
		return font(Text.literal(text), font);
	}

	public static MutableText font(MutableText text, Identifier font) {
		return text.setStyle(text.getStyle().withFont(new StyleSpriteSource.Font(font)));
	}

	public static MutableText gradient(String text, int start, int end) {
		final MutableText result = Text.empty();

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
				Text.literal(String.valueOf(text.charAt(i)))
					.fillStyle(Style.EMPTY.withColor(color))
			);
		}

		return result;
	}

	public static MutableText reaction(String translationKey, String color) {
		return TextHelper.reaction(translationKey, Color.fromRGBAHex(color));
	}

	public static MutableText reaction(String translationKey, Color color) {
		return TextHelper
			.font(Text.translatable(translationKey), TextHelper.GENSHIN_FONT)
			.fillStyle(TextHelper.reactionStyle(color));
	}

	public static MutableText specialReaction(String translationKey, String color) {
		return TextHelper.specialReaction(translationKey, Color.fromRGBAHex(color));
	}

	public static MutableText specialReaction(String translationKey, Color color) {
		return TextHelper
			.font(Text.translatable(translationKey), TextHelper.GENSHIN_FONT)
			.fillStyle(TextHelper.specialReactionStyle(color));
	}

	public static MutableText color(String text, Color color) {
		return TextHelper.color(text, color.asRGB());
	}

	public static MutableText color(String text, int rgbColor) {
		return Text.literal(text).fillStyle(Style.EMPTY.withColor(rgbColor));
	}

	public static MutableText color(MutableText text, Color color) {
		return TextHelper.color(text, color.asRGB());
	}

	public static MutableText color(MutableText text, int rgbColor) {
		return text.fillStyle(text.getStyle().withColor(rgbColor));
	}

	public static MutableText noModifiers(MutableText text) {
		return text.setStyle(
			text.getStyle()
				.withBold(false)
				.withItalic(false)
				.withStrikethrough(false)
				.withObfuscated(false)
				.withUnderline(false)
		);
	}

	public static List<Text> wrapLines(Text text, int width) {
		return SevenElementsSidedImpl.getWrapLinesFunction().apply(text, width);
	}

	public static Vec3d getRandomTextPosFor(Entity entity) {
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
			.withFont(new StyleSpriteSource.Font(TextHelper.GENSHIN_FONT))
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

	public static MutableText join(Text... texts) {
		return Stream.of(texts)
			.reduce(
				Text.empty(),
				MutableText::append,
				MutableText::append
			);
	}

	public static MutableText join(Object... texts) {
		return Stream.of(texts)
			.reduce(
				Text.empty(),
				(text, o) -> {
					if (o instanceof final CharSequence charSeq)
						return text.append(charSeq.toString());

					if (o instanceof final Text text2)
						return text.append(text2);

					throw new IllegalArgumentException("The provided text objects must either be an instance of CharSequence or Text! Received " + o.getClass().getTypeName());
				},
				MutableText::append
			);
	}

	/**
	 * {@return a {@code Collector} that concatenates Text elements into a single {@code Text}, in
	 * encounter order}
	 */
	public static Collector<Text, ?, Text> joiningCollector() {
		return TextHelper.joiningCollector(Text.empty());
	}

	/**
	 * {@return a {@code Collector} that concatenates Text elements, separated by the specified
	 * delimiter, in encounter order}
	 *
	 * @param delimiter The delimiter to be used between each element.
	 */
	public static Collector<Text, ?, Text> joiningCollector(Text delimiter) {
		return TextHelper.joiningCollector(delimiter, Text.empty(), Text.empty());
	}

	/**
	 * {@return a {@code Collector} that concatenates Text elements, separated by the specified
	 * delimiter, with the specified prefix and suffix, in encounter order}
	 *
	 * @param delimiter The delimiter to be used between each element.
	 * @param prefix The sequence of characters to be used at the beginning of the joined result.
	 * @param suffix The sequence of characters to be used at the end of the joined result.
	 */
	public static Collector<Text, ?, Text> joiningCollector(Text delimiter, Text prefix, Text suffix) {
		return new Collector<Text, MutableText, Text>() {
			private boolean useDelimiter;

			@Override
			public Supplier<MutableText> supplier() {
				return prefix.getString().isEmpty()
					? Text::empty
					: prefix::copy;
			}

			@Override
			public BiConsumer<MutableText, Text> accumulator() {
				return (a, b) -> {
					if (useDelimiter)
						a.append(delimiter);

					a.append(b);

					useDelimiter = useDelimiter || true;
				};
			}

			@Override
			public BinaryOperator<MutableText> combiner() {
				return (a, b) -> {
					this.accumulator().accept(a, b);

					return a;
				};
			}

			@Override
			public Function<MutableText, Text> finisher() {
				return text -> text.equals(prefix) ? Text.empty() : text.append(suffix);
			}

			@Override
			public Set<Characteristics> characteristics() {
				return Set.of();
			}
		};
	}
}
