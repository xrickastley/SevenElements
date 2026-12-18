package io.github.xrickastley.sevenelements.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.util.Util;

@Mixin(Util.class)
public class UtilMixin {
	@ModifyExpressionValue(
		method = "doFetchChoiceType",
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/util/DevUtil;IS_RUNNING_IN_IDE:Z",
			opcode = Opcodes.GETSTATIC
		)
	)
	private static boolean denyThrowingDataFixError(boolean original) {
		return false;
	}
}
