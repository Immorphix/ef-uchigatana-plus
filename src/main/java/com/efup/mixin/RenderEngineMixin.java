package com.efup.mixin;

import com.efup.client.UchigatanaStateRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.client.events.engine.RenderEngine;
import yesman.epicfight.client.renderer.patched.item.RenderItemBase;
import yesman.epicfight.world.item.EpicFightItems;

@Mixin(value = RenderEngine.class, remap = false)
public abstract class RenderEngineMixin {
    @Inject(method = "getItemRenderer", at = @At("HEAD"), cancellable = true)
    private void efup$useStatefulUchigatanaRenderer(ItemStack stack, CallbackInfoReturnable<RenderItemBase> cir) {
        if (!stack.isEmpty() && stack.is(EpicFightItems.UCHIGATANA.get())) {
            cir.setReturnValue(UchigatanaStateRenderer.getInstance());
        }
    }
}
