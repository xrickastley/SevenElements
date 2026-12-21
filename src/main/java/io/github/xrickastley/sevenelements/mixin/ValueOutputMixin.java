package io.github.xrickastley.sevenelements.mixin;

import org.spongepowered.asm.mixin.Mixin;

import io.github.xrickastley.sevenelements.interfaces.SevenElementsWriteView;

import net.minecraft.world.level.storage.ValueOutput;

@Mixin(ValueOutput.class)
public interface ValueOutputMixin extends SevenElementsWriteView {}
