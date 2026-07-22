package io.github.xrickastley.sevenelements.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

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
