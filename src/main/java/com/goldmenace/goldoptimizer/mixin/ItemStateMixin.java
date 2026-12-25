package com.goldmenace.goldoptimizer.mixin;

import com.goldmenace.goldoptimizer.ScaleHolder;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemEntityRenderState.class)
public class ItemStateMixin implements ScaleHolder {
    @Unique private int goldoptimizer$scale = 1;
    @Override public int goldoptimizer$getScale() { return goldoptimizer$scale; }
    @Override public void goldoptimizer$setScale(int scale) { goldoptimizer$scale = scale; }
}
