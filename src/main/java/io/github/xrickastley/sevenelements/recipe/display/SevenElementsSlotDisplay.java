package io.github.xrickastley.sevenelements.recipe.display;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.function.BinaryOperator;
import java.util.stream.Stream;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.mixin.SlotDisplayAccessor;
import io.github.xrickastley.sevenelements.recipe.SmithingModificationRecipe;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.DisplayContentsFactory;
import net.minecraft.world.item.crafting.display.SlotDisplay;

public class SevenElementsSlotDisplay {
	public record SmithingModificationDemoSlotDisplay(SlotDisplay base, SlotDisplay element) implements SlotDisplay {
		public static final MapCodec<SmithingModificationDemoSlotDisplay> CODEC = RecordCodecBuilder.mapCodec(
			instance -> instance.group(
					SlotDisplay.CODEC.fieldOf("base").forGetter(SmithingModificationDemoSlotDisplay::base),
					SlotDisplay.CODEC.fieldOf("element").forGetter(SmithingModificationDemoSlotDisplay::element)
				)
				.apply(instance, SmithingModificationDemoSlotDisplay::new)
		);

		public static final StreamCodec<RegistryFriendlyByteBuf, SmithingModificationDemoSlotDisplay> PACKET_CODEC = StreamCodec.composite(
			SlotDisplay.STREAM_CODEC, SmithingModificationDemoSlotDisplay::base,
			SlotDisplay.STREAM_CODEC, SmithingModificationDemoSlotDisplay::element,
			SmithingModificationDemoSlotDisplay::new
		);

		public static final SlotDisplay.Type<SmithingModificationDemoSlotDisplay> SERIALIZER = new SlotDisplay.Type<>(CODEC, PACKET_CODEC);

		@Override
		public SlotDisplay.Type<SmithingModificationDemoSlotDisplay> type() {
			return SERIALIZER;
		}

		@Override
		public <T> Stream<T> resolve(ContextMap context, DisplayContentsFactory<T> factory) {
			RandomSource randomSource = RandomSource.createThreadLocalInstance(System.identityHashCode(this));
			BinaryOperator<ItemStack> transformation = (base, template) -> SmithingModificationRecipe.craft(base, template);
			return SlotDisplayAccessor.invokeApplyDemoTransformation(context, factory, this.base, this.element, randomSource, transformation);
		}
	}

	public static void register() {
		register("smithing_modification", SevenElementsSlotDisplay.SmithingModificationDemoSlotDisplay.SERIALIZER);
	}

	private static void register(String id, SlotDisplay.Type<?> slotDisplay) {
		Registry.register(BuiltInRegistries.SLOT_DISPLAY, SevenElements.identifier(id), slotDisplay);
	}
}
