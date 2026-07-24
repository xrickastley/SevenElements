package io.github.xrickastley.sevenelements.util;

import java.util.Objects;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.Style;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

public final class SevenElementsStyle extends Style {
	/**
	 * An empty Seven Elements style.
	 */
	public static final SevenElementsStyle EMPTY = new SevenElementsStyle(null, null, null, null, null, null, null, null, null, null, null);

	private final @Nullable TextColor gradientColor;

	private static SevenElementsStyle of(
		Optional<TextColor> color,
		@Nullable TextColor gradientColor,
		Optional<Boolean> bold,
		Optional<Boolean> italic,
		Optional<Boolean> underlined,
		Optional<Boolean> strikethrough,
		Optional<Boolean> obfuscated,
		Optional<ClickEvent> clickEvent,
		Optional<HoverEvent> hoverEvent,
		Optional<String> insertion,
		Optional<Identifier> font
	) {
		final SevenElementsStyle style = new SevenElementsStyle(
			color.orElse(null),
			gradientColor,
			bold.orElse(null),
			italic.orElse(null),
			underlined.orElse(null),
			strikethrough.orElse(null),
			obfuscated.orElse(null),
			clickEvent.orElse(null),
			hoverEvent.orElse(null),
			insertion.orElse(null),
			font.orElse(null)
		);

		return style.equals(EMPTY) ? EMPTY : style;
	}

	public SevenElementsStyle(
		@Nullable TextColor color,
		@Nullable TextColor gradientColor,
		@Nullable Boolean bold,
		@Nullable Boolean italic,
		@Nullable Boolean underlined,
		@Nullable Boolean strikethrough,
		@Nullable Boolean obfuscated,
		@Nullable ClickEvent clickEvent,
		@Nullable HoverEvent hoverEvent,
		@Nullable String insertion,
		@Nullable Identifier font
	) {
		super(color, bold, italic, underlined, strikethrough, obfuscated, clickEvent, hoverEvent, insertion, font);

		this.gradientColor = gradientColor;
	}

	/**
	 * {@return the gradient color of this Seven Elements style}
	 * 
	 * <p>The gradient is the color applied towards the bottom of the text.
	 */
	public @Nullable TextColor getGradientColor() {
		return this.gradientColor;
	}

	private static <T> SevenElementsStyle with(SevenElementsStyle newStyle, @Nullable T oldAttribute, @Nullable T newAttribute) {
		return oldAttribute != null && newAttribute == null && newStyle.equals(EMPTY) ? EMPTY : newStyle;
	}

	@Override
	public SevenElementsStyle withColor(@Nullable TextColor color) {
		return Objects.equals(this.color, color)
			? this
			: with(
				new SevenElementsStyle(color, this.gradientColor, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font),
				this.color,
				color
			);
	}
	
	public SevenElementsStyle withColor(@Nullable Formatting color) {
		return this.withColor(color != null ? TextColor.fromFormatting(color) : null);
	}

	public SevenElementsStyle withColor(int rgbColor) {
		return this.withColor(TextColor.fromRgb(rgbColor));
	}

	/**
	 * Returns a new style with the gradient color provided and all other attributes of
	 * this style.
	 * 
	 * @param gradientColor the new gradient color
	 */
	public Style withGradientColor(@Nullable TextColor gradientColor) {
		return Objects.equals(this.gradientColor, gradientColor)
			? this
			: with(
				new SevenElementsStyle(this.color, gradientColor, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font),
				this.gradientColor,
				gradientColor
			);
	}

	@Override
	public SevenElementsStyle withBold(@Nullable Boolean bold) {
		return Objects.equals(this.bold, bold)
			? this
			: with(
				new SevenElementsStyle(this.color, this.gradientColor, bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font),
				this.bold,
				bold
			);
	}

	@Override
	public SevenElementsStyle withItalic(@Nullable Boolean italic) {
		return Objects.equals(this.italic, italic)
			? this
			: with(
				new SevenElementsStyle(this.color, this.gradientColor, this.bold, italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font),
				this.italic,
				italic
			);
	}

	@Override
	public SevenElementsStyle withUnderline(@Nullable Boolean underline) {
		return Objects.equals(this.underlined, underline)
			? this
			: with(
				new SevenElementsStyle(this.color, this.gradientColor, this.bold, this.italic, underline, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font),
				this.underlined,
				underline
			);
	}

	@Override
	public SevenElementsStyle withStrikethrough(@Nullable Boolean strikethrough) {
		return Objects.equals(this.strikethrough, strikethrough)
			? this
			: with(
				new SevenElementsStyle(this.color, this.gradientColor, this.bold, this.italic, this.underlined, strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font),
				this.strikethrough,
				strikethrough
			);
	}

	@Override
	public SevenElementsStyle withObfuscated(@Nullable Boolean obfuscated) {
		return Objects.equals(this.obfuscated, obfuscated)
			? this
			: with(
				new SevenElementsStyle(this.color, this.gradientColor, this.bold, this.italic, this.underlined, this.strikethrough, obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font),
				this.obfuscated,
				obfuscated
			);
	}

	@Override
	public SevenElementsStyle withClickEvent(@Nullable ClickEvent clickEvent) {
		return Objects.equals(this.clickEvent, clickEvent)
			? this
			: with(
				new SevenElementsStyle(this.color, this.gradientColor, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, clickEvent, this.hoverEvent, this.insertion, this.font),
				this.clickEvent,
				clickEvent
			);
	}

	@Override
	public SevenElementsStyle withHoverEvent(@Nullable HoverEvent hoverEvent) {
		return Objects.equals(this.hoverEvent, hoverEvent)
			? this
			: with(
				new SevenElementsStyle(this.color, this.gradientColor, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, hoverEvent, this.insertion, this.font),
				this.hoverEvent,
				hoverEvent
			);
	}

	@Override
	public SevenElementsStyle withInsertion(@Nullable String insertion) {
		return Objects.equals(this.insertion, insertion)
			? this
			: with(
				new SevenElementsStyle(this.color, this.gradientColor, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, insertion, this.font),
				this.insertion,
				insertion
			);
	}

	@Override
	public SevenElementsStyle withFont(@Nullable Identifier font) {
		return Objects.equals(this.font, font)
			? this
			: with(
				new SevenElementsStyle(this.color, this.gradientColor, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, font),
				this.font,
				font
			);
	}

	@Override
	public SevenElementsStyle withFormatting(Formatting formatting) {
		return this.applyGradientColor(super.withFormatting(formatting));
	}

	@Override
	public SevenElementsStyle withExclusiveFormatting(Formatting formatting) {
		return this.applyGradientColor(super.withExclusiveFormatting(formatting));
	}

	@Override
	public SevenElementsStyle withFormatting(Formatting... formattings) {
		return this.applyGradientColor(super.withFormatting(formattings));
	}

	@Override
	public SevenElementsStyle withParent(Style parent) {
		final SevenElementsStyle seParent = this.applyGradientColor(parent);

		return this == EMPTY
			? seParent
			: seParent == EMPTY
				? this
				: new SevenElementsStyle(
					JavaScriptUtil.nullishCoalesing(this.color, parent.color),
					JavaScriptUtil.nullishCoalesing(this.gradientColor, seParent.gradientColor),
					JavaScriptUtil.nullishCoalesing(this.bold, parent.bold),
					JavaScriptUtil.nullishCoalesing(this.italic, parent.italic),
					JavaScriptUtil.nullishCoalesing(this.underlined, parent.underlined),
					JavaScriptUtil.nullishCoalesing(this.strikethrough, parent.strikethrough),
					JavaScriptUtil.nullishCoalesing(this.obfuscated, parent.obfuscated),
					JavaScriptUtil.nullishCoalesing(this.clickEvent, parent.clickEvent),
					JavaScriptUtil.nullishCoalesing(this.hoverEvent, parent.hoverEvent),
					JavaScriptUtil.nullishCoalesing(this.insertion, parent.insertion),
					JavaScriptUtil.nullishCoalesing(this.font, parent.font)
				);
	}

	@Override
	public String toString() {
		final StringBuilder stringBuilder = new StringBuilder("{");

		class Writer {
			private boolean shouldAppendComma;

			private void appendComma() {
				if (this.shouldAppendComma) {
					stringBuilder.append(',');
				}

				this.shouldAppendComma = true;
			}

			void append(String key, @Nullable Boolean value) {
				if (value != null) {
					this.appendComma();
					if (!value) {
						stringBuilder.append('!');
					}

					stringBuilder.append(key);
				}
			}

			void append(String key, @Nullable Object value) {
				if (value != null) {
					this.appendComma();
					stringBuilder.append(key);
					stringBuilder.append('=');
					stringBuilder.append(value);
				}
			}
		}

		Writer writer = new Writer();
		writer.append("color", this.color);
		writer.append("gradientColor", this.gradientColor);
		writer.append("bold", this.bold);
		writer.append("italic", this.italic);
		writer.append("underlined", this.underlined);
		writer.append("strikethrough", this.strikethrough);
		writer.append("obfuscated", this.obfuscated);
		writer.append("clickEvent", this.clickEvent);
		writer.append("hoverEvent", this.hoverEvent);
		writer.append("insertion", this.insertion);
		writer.append("font", this.font);
		stringBuilder.append("}");
		return stringBuilder.toString();
	}

	private SevenElementsStyle applyGradientColor(Style style) {
		return style instanceof final SevenElementsStyle seStyle
			? seStyle
			: new SevenElementsStyle(style.color, this.gradientColor, style.bold, style.italic, style.underlined, style.strikethrough, style.obfuscated, style.clickEvent, style.hoverEvent, style.insertion, style.font);
	}

	/**
	 * Contains codecs to serialize {@link SevenElementsStyle}s.
	 */
	public static class Codecs {
		public static final MapCodec<SevenElementsStyle> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			TextColor.CODEC.optionalFieldOf("color").forGetter(style -> Optional.ofNullable(style.color)),
			// only difference between Style and SevenElementsStyle, add it to serialize to SevenElementsStyle only if gradientColor exists
			TextColor.CODEC.fieldOf("gradientColor").forGetter(style -> style.gradientColor),
			Codec.BOOL.optionalFieldOf("bold").forGetter(style -> Optional.ofNullable(style.bold)),
			Codec.BOOL.optionalFieldOf("italic").forGetter(style -> Optional.ofNullable(style.italic)),
			Codec.BOOL.optionalFieldOf("underlined").forGetter(style -> Optional.ofNullable(style.underlined)),
			Codec.BOOL.optionalFieldOf("strikethrough").forGetter(style -> Optional.ofNullable(style.strikethrough)),
			Codec.BOOL.optionalFieldOf("obfuscated").forGetter(style -> Optional.ofNullable(style.obfuscated)),
			ClickEvent.CODEC.optionalFieldOf("clickEvent").forGetter(style -> Optional.ofNullable(style.clickEvent)),
			HoverEvent.CODEC.optionalFieldOf("hoverEvent").forGetter(style -> Optional.ofNullable(style.hoverEvent)),
			Codec.STRING.optionalFieldOf("insertion").forGetter(style -> Optional.ofNullable(style.insertion)),
			Identifier.CODEC.optionalFieldOf("font").forGetter(style -> Optional.ofNullable(style.font))
		).apply(instance, SevenElementsStyle::of));

		public static final Codec<SevenElementsStyle> CODEC = Codecs.MAP_CODEC.codec();
		public static final PacketCodec<RegistryByteBuf, SevenElementsStyle> PACKET_CODEC = PacketCodecs.unlimitedRegistryCodec(Codecs.CODEC);
	}
}
