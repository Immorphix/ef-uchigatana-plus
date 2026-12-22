package com.efup.client;

import com.efup.EFUchigatanaState;
import com.efup.EFUchigatanaStateHelper;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import yesman.epicfight.api.animation.Joint;
import yesman.epicfight.api.animation.PoseMirror;
import yesman.epicfight.api.utils.math.MathUtils;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.item.RenderItemBase;
import yesman.epicfight.model.armature.types.ToolHolderArmature;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.item.EpicFightItems;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Renders the base uchigatana model strictly from the current three-position state:
 * SHEATHED / IN_HAND -> blade at right hand, scabbard at left hand (animations align them for sheathing),
 * ON_BACK -> blade and scabbard attached to the chest/back joint, nothing in the hands.
 */
public class UchigatanaStateRenderer extends RenderItemBase {
    private static final String SKIN_RESOURCE = "/assets/ef_uchigatana_plus/uchigatana_skin.json";
    private static UchigatanaStateRenderer instance;

    private UchigatanaStateRenderer(JsonElement json) {
        super(json);
    }

    public static synchronized UchigatanaStateRenderer getInstance() {
        if (instance == null) {
            try (InputStream stream = UchigatanaStateRenderer.class.getResourceAsStream(SKIN_RESOURCE)) {
                if (stream == null) {
                    throw new IllegalStateException("Missing resource " + SKIN_RESOURCE);
                }
                JsonElement json = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
                instance = new UchigatanaStateRenderer(json);
            } catch (Exception e) {
                throw new RuntimeException("Failed to load uchigatana state renderer skin", e);
            }
        }
        return instance;
    }

    @Override
    public void renderItemInHand(ItemStack stack, LivingEntityPatch<?> entitypatch, InteractionHand hand,
                                 OpenMatrix4f[] poses, MultiBufferSource buffer, PoseStack poseStack,
                                 int packedLight, float partialTicks) {
        if (hand != InteractionHand.MAIN_HAND) {
            return;
        }

        if (!stack.is(EpicFightItems.UCHIGATANA.get())) {
            super.renderItemInHand(stack, entitypatch, hand, poses, buffer, poseStack, packedLight, partialTicks);
            return;
        }

        EFUchigatanaState state = EFUchigatanaStateHelper.getState(entitypatch);

        ItemStack sheath = new ItemStack(EpicFightItems.UCHIGATANA_SHEATH.get());
        copyCustomModelData(stack, sheath);

        if (state == EFUchigatanaState.ON_BACK && entitypatch.getArmature() instanceof ToolHolderArmature tools) {
            // Both parts move to the chest/back joint; the item-skin offhand "Chest" transform aligns the scabbard.
            Joint back = tools.backToolJoint();
            renderPart(stack, entitypatch, back, this.mainhandCorrectionTransforms, GLOBAL_MAINHAND_ITEM_TRANSFORMS,
                    poses, buffer, poseStack, packedLight);
            renderPart(sheath, entitypatch, back, this.offhandCorrectionTransforms, GLOBAL_OFFHAND_ITEM_TRANSFORMS,
                    poses, buffer, poseStack, packedLight);
            return;
        }

        Joint right;
        Joint left;

        if (entitypatch.getArmature() instanceof ToolHolderArmature tools) {
            right = tools.rightToolJoint();
            left = tools.leftToolJoint();
        } else {
            right = entitypatch.getParentJointOfHand(InteractionHand.MAIN_HAND);
            left = entitypatch.getParentJointOfHand(InteractionHand.OFF_HAND);
        }

        renderPart(stack, entitypatch, right, this.mainhandCorrectionTransforms, GLOBAL_MAINHAND_ITEM_TRANSFORMS,
                poses, buffer, poseStack, packedLight);
        renderPart(sheath, entitypatch, left, this.offhandCorrectionTransforms, GLOBAL_OFFHAND_ITEM_TRANSFORMS,
                poses, buffer, poseStack, packedLight);
    }

    private void renderPart(ItemStack stack, LivingEntityPatch<?> entitypatch, Joint joint,
                            Map<String, OpenMatrix4f> corrections, Map<String, OpenMatrix4f> globals,
                            OpenMatrix4f[] poses, MultiBufferSource buffer, PoseStack poseStack, int packedLight) {
        OpenMatrix4f correction = corrections.getOrDefault(joint.getName(), globals.get(joint.getName()));
        if (correction == null) {
            correction = globals.getOrDefault(joint.getName(), new OpenMatrix4f());
        }

        OpenMatrix4f modelMatrix = new OpenMatrix4f(correction);

        if (entitypatch.isLogicalClient() && entitypatch.getClientAnimator().areItemsMirrored()) {
            PoseMirror.mirror(modelMatrix).scale(-1.0F, 1.0F, 1.0F);
        }

        modelMatrix.mulFront(poses[joint.getId()]);

        poseStack.pushPose();
        MathUtils.mulStack(poseStack, modelMatrix);
        ItemDisplayContext transformType = mirrorDisplay(entitypatch, stack, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, poseStack);
        itemRenderer.renderStatic(null, stack, transformType, transformType == ItemDisplayContext.THIRD_PERSON_LEFT_HAND,
                poseStack, buffer, null, packedLight, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }

    private static void copyCustomModelData(ItemStack katana, ItemStack sheath) {
        CompoundTag tag = katana.getTag();
        if (tag != null && tag.contains("CustomModelData")) {
            sheath.getOrCreateTag().put("CustomModelData", tag.get("CustomModelData"));
        }
    }
}
