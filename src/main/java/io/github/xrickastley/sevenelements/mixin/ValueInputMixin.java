package io.github.xrickastley.sevenelements.mixin;

import org.spongepowered.asm.mixin.Mixin;

import io.github.xrickastley.sevenelements.interfaces.SevenElementsReadView;

import net.minecraft.world.level.storage.ValueInput;

@Mixin(ValueInput.class)
public interface ValueInputMixin extends SevenElementsReadView {}
