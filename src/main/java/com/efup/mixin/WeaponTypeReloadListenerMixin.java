package com.efup.mixin;

import com.efup.EFUchigatanaCapability;
import com.efup.EFUchigatanaPlus;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yesman.epicfight.world.capabilities.item.CapabilityItem;
import yesman.epicfight.world.capabilities.item.WeaponTypeReloadListener;

import java.util.Map;
import java.util.function.Function;

/**
 * Force our uchigatana preset into the final EPIC FIGHT preset map after every
 * WeaponCapabilityPresetRegistryEvent listener has run. This makes the result independent
 * of mod event-listener ordering (EpicFight-Extra overwrites stock presets in that event).
 */
@Mixin(value = WeaponTypeReloadListener.class, remap = false)
public abstract class WeaponTypeReloadListenerMixin {
    @Shadow
    private static Map<ResourceLocation, Function<Item, CapabilityItem.Builder>> PRESETS;

    @Inject(method = "registerDefaultWeaponTypes", at = @At("TAIL"))
    private static void efup$forceUchigatanaPreset(CallbackInfo ci) {
        PRESETS.put(ResourceLocation.fromNamespaceAndPath("epicfight", "uchigatana"), EFUchigatanaCapability::build);
        EFUchigatanaPlus.LOGGER.info("Forced ef_uchigatana_plus preset after weapon preset event");
    }
}
