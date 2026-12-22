package com.efup.client;

import com.efup.EFUchigatanaPlus;
import com.efup.EFUchigatanaState;
import com.efup.EFUchigatanaStateHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import yesman.epicfight.client.world.capabilites.entitypatch.player.LocalPlayerPatch;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.item.EpicFightItems;

import java.util.Locale;

/**
 * Small unobtrusive indicator next to the hotbar showing the current uchigatana position.
 */
@Mod.EventBusSubscriber(modid = EFUchigatanaPlus.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class UchigatanaHudOverlay {
    private static final ResourceLocation ICON = ResourceLocation.fromNamespaceAndPath(
            EFUchigatanaPlus.MODID, "textures/gui/skills/weapon_passive/uchigatana_state.png");

    private UchigatanaHudOverlay() {
    }

    @SubscribeEvent
    public static void onRenderGuiPost(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;

        if (player == null || mc.options.hideGui || mc.screen != null) {
            return;
        }

        if (!player.getMainHandItem().is(EpicFightItems.UCHIGATANA.get())) {
            return;
        }

        LocalPlayerPatch patch = EpicFightCapabilities.getLocalPlayerPatch(player);
        if (patch == null) {
            return;
        }

        EFUchigatanaState state = EFUchigatanaStateHelper.getState(patch);
        Component stateText = Component.translatable(
                "state.ef_uchigatana_plus." + state.name().toLowerCase(Locale.ROOT));

        GuiGraphics gui = event.getGuiGraphics();
        int width = event.getWindow().getGuiScaledWidth();
        int height = event.getWindow().getGuiScaledHeight();
        int textWidth = mc.font.width(stateText);

        int x = width / 2 + 108;
        int y = height - 42;

        // Keep the indicator on screen on narrow windows.
        if (x + 22 + textWidth + 6 > width - 4) {
            x = width - 28 - textWidth;
        }

        gui.fill(x - 4, y - 4, x + 22 + textWidth + 4, y + 18, 0x66000000);
        gui.blit(ICON, x, y - 1, 0, 0, 16, 16, 32, 32);
        gui.drawString(mc.font, stateText, x + 20, y + 4, 0xE8ECF4, true);
    }
}
