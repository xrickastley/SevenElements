package io.github.xrickastley.sevenelements.mixin;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

import java.util.Optional;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import io.github.xrickastley.sevenelements.interfaces.SevenElementsReadView;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.storage.NbtReadView;
import net.minecraft.storage.ReadContext;
import net.minecraft.util.ErrorReporter;

@Mixin(NbtReadView.class)
public class NbtReadViewMixin implements SevenElementsReadView {
	@Shadow
	private @Final ErrorReporter reporter;

	@Shadow
	private @Final ReadContext context;

	@Shadow
	private @Final NbtCompound nbt;

	@Unique
	@Override
	public <T> Optional<T> readAs(Codec<T> codec) {
		return switch (codec.parse(this.context.getOps(), this.nbt)) {
			case DataResult.Success<T> success -> Optional.of(success.value());
			case DataResult.Error<T> error -> {
				this.reporter.report(new NbtReadView.DecodeMapError(error));
				yield error.partialValue();
			}
			default -> throw new MatchException(null, null);
		};
	}
}
