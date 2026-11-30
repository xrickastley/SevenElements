package io.github.xrickastley.sevenelements.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.util.Util;

@Mixin(Util.class)
public class UtilMixin {
	@ModifyExpressionValue(
		method = "getChoiceTypeInternal",
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/SharedConstants;isDevelopment:Z"
		)
	)
	private static boolean denyThrowingDataFixError(boolean original) {
		return false;
	}
}
