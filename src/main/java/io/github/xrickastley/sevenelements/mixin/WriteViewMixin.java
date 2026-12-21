package io.github.xrickastley.sevenelements.mixin;

import org.spongepowered.asm.mixin.Mixin;

import io.github.xrickastley.sevenelements.interfaces.SevenElementsWriteView;

import net.minecraft.storage.WriteView;

@Mixin(WriteView.class)
public interface WriteViewMixin extends SevenElementsWriteView {}
