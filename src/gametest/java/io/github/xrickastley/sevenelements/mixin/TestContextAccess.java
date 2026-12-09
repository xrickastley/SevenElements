package io.github.xrickastley.sevenelements.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.test.GameTestState;
import net.minecraft.test.TestContext;

@Mixin(TestContext.class)
public interface TestContextAccess {
	@Accessor("test")
	public GameTestState sevenelements$getGameTestState();
}
