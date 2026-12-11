package io.github.xrickastley.sevenelements.mixin;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

import java.util.Optional;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import io.github.xrickastley.sevenelements.interfaces.SevenElementsReadView;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInputContextHelper;

@Mixin(TagValueInput.class)
public class TagValueInputMixin implements SevenElementsReadView {
	@Shadow
	private @Final ProblemReporter problemReporter;

	@Shadow
	private @Final ValueInputContextHelper context;

	@Shadow
	private @Final CompoundTag input;

	@Unique
	@Override
	public <T> Optional<T> readAs(Codec<T> codec) {
		return switch (codec.parse(this.context.ops(), this.input)) {
			case DataResult.Success<T> success -> Optional.of(success.value());
			case DataResult.Error<T> error -> {
				this.problemReporter.report(new TagValueInput.DecodeFromMapFailedProblem(error));
				yield error.partialValue();
			}
			default -> throw new MatchException(null, null);
		};
	}
}
