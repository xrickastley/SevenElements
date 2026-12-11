package io.github.xrickastley.sevenelements.mixin;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;

import java.util.HashSet;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import io.github.xrickastley.sevenelements.interfaces.SevenElementsWriteView;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueOutput;

@Mixin(TagValueOutput.class)
public class TagValueOutputMixin implements SevenElementsWriteView {
	@Shadow
	private @Final ProblemReporter problemReporter;

	@Shadow
	private @Final DynamicOps<Tag> ops;

	@Shadow
	private @Final CompoundTag output;

	@Override
	public <T> void writeAs(Codec<T> codec, T value) {
		new HashSet<>(output.keySet())
			.forEach(output::remove);

		switch (codec.encodeStart(this.ops, value)) {
			case DataResult.Success<Tag> success:
				this.output.merge((CompoundTag)success.value());
				break;
			case DataResult.Error<Tag> error:
				this.problemReporter.report(new TagValueOutput.EncodeToMapFailedProblem(value, error));
				error.partialValue().ifPresent(partialValue -> this.output.merge((CompoundTag)partialValue));
				break;
			default:
				throw new MatchException(null, null);
		}
	}
}
