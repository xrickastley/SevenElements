package io.github.xrickastley.sevenelements.mixin;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;

import java.util.HashSet;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import io.github.xrickastley.sevenelements.interfaces.SevenElementsWriteView;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.storage.NbtWriteView;
import net.minecraft.util.ErrorReporter;

@Mixin(NbtWriteView.class)
public class NbtWriteViewMixin implements SevenElementsWriteView {
	@Shadow
	private @Final ErrorReporter reporter;

	@Shadow
	private @Final DynamicOps<NbtElement> ops;

	@Shadow
	private @Final NbtCompound nbt;

	@Override
	public <T> void writeAs(Codec<T> codec, T value) {
		new HashSet<>(nbt.getKeys())
			.forEach(nbt::remove);

		switch (codec.encodeStart(this.ops, value)) {
			case DataResult.Success<NbtElement> success:
				this.nbt.copyFrom((NbtCompound)success.value());
				break;
			case DataResult.Error<NbtElement> error:
				this.reporter.report(new NbtWriteView.MergeError(value, error));
				error.partialValue().ifPresent(partialValue -> this.nbt.copyFrom((NbtCompound)partialValue));
				break;
			default:
				throw new MatchException(null, null);
		}
	}
}
