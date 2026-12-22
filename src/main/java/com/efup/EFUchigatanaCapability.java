package com.efup;

import com.efup.skill.UchigatanaStatePassive;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.gameasset.ColliderPreset;
import yesman.epicfight.gameasset.EpicFightSkills;
import yesman.epicfight.gameasset.EpicFightSounds;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.capabilities.item.CapabilityItem;
import yesman.epicfight.world.capabilities.item.Style;
import yesman.epicfight.world.capabilities.item.WeaponCapability;
import yesman.epicfight.world.capabilities.item.WeaponCapabilityPresets;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.SkillSlots;

public final class EFUchigatanaCapability {
    private static final ResourceLocation EF_UCHIGATANA_ITEM =
            ResourceLocation.fromNamespaceAndPath("epicfight", "uchigatana");

    private EFUchigatanaCapability() {
    }

    public static CapabilityItem.Builder build(Item item) {
        // Any other item that points at the epicfight:uchigatana preset keeps the stock Epic Fight behavior.
        if (ForgeRegistries.ITEMS.getKey(item) == null || !EF_UCHIGATANA_ITEM.equals(ForgeRegistries.ITEMS.getKey(item))) {
            return WeaponCapabilityPresets.UCHIGATANA.apply(item);
        }

        return WeaponCapability.builder()
                .category(CapabilityItem.WeaponCategories.UCHIGATANA)
                .styleProvider(EFUchigatanaCapability::styleFor)
                .passiveSkill(EFUchigatanaSkills.UCHIGATANA_STATE)
                .hitSound(EpicFightSounds.BLADE_HIT.get())
                .collider(ColliderPreset.UCHIGATANA)
                .canBePlacedOffhand(false)
                .canLeadFromOffhand(true)
                .newStyleCombo(CapabilityItem.Styles.SHEATH,
                        Animations.UCHIGATANA_SHEATHING_AUTO,
                        Animations.UCHIGATANA_SHEATHING_DASH,
                        Animations.UCHIGATANA_SHEATH_AIR_SLASH)
                .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                        Animations.UCHIGATANA_AUTO1,
                        Animations.UCHIGATANA_AUTO2,
                        Animations.UCHIGATANA_AUTO3,
                        Animations.UCHIGATANA_DASH,
                        Animations.UCHIGATANA_AIR_SLASH)
                .newStyleCombo(EFUchigatanaStyles.ON_BACK,
                        Animations.UCHIGATANA_SHEATHING_AUTO,
                        Animations.UCHIGATANA_SHEATHING_DASH,
                        Animations.UCHIGATANA_SHEATH_AIR_SLASH)
                .newStyleCombo(CapabilityItem.Styles.MOUNT, Animations.SWORD_MOUNT_ATTACK)
                .innateSkill(CapabilityItem.Styles.SHEATH, stack -> EpicFightSkills.BATTOJUTSU)
                .innateSkill(CapabilityItem.Styles.TWO_HAND, stack -> EpicFightSkills.BATTOJUTSU)
                .innateSkill(EFUchigatanaStyles.ON_BACK, stack -> EpicFightSkills.BATTOJUTSU)
                .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, Animations.BIPED_HOLD_UCHIGATANA)
                .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.KNEEL, Animations.BIPED_HOLD_UCHIGATANA)
                .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, Animations.BIPED_WALK_UCHIGATANA)
                .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.CHASE, Animations.BIPED_WALK_UCHIGATANA)
                .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, Animations.BIPED_RUN_UCHIGATANA)
                .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.SNEAK, Animations.BIPED_WALK_UCHIGATANA)
                .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.SWIM, Animations.BIPED_HOLD_UCHIGATANA)
                .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.FLOAT, Animations.BIPED_HOLD_UCHIGATANA)
                .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.FALL, Animations.BIPED_HOLD_UCHIGATANA)
                .livingMotionModifier(CapabilityItem.Styles.SHEATH, LivingMotions.IDLE, Animations.BIPED_HOLD_UCHIGATANA_SHEATHING)
                .livingMotionModifier(CapabilityItem.Styles.SHEATH, LivingMotions.KNEEL, Animations.BIPED_HOLD_UCHIGATANA_SHEATHING)
                .livingMotionModifier(CapabilityItem.Styles.SHEATH, LivingMotions.WALK, Animations.BIPED_WALK_UCHIGATANA_SHEATHING)
                .livingMotionModifier(CapabilityItem.Styles.SHEATH, LivingMotions.CHASE, Animations.BIPED_HOLD_UCHIGATANA_SHEATHING)
                .livingMotionModifier(CapabilityItem.Styles.SHEATH, LivingMotions.RUN, Animations.BIPED_RUN_UCHIGATANA_SHEATHING)
                .livingMotionModifier(CapabilityItem.Styles.SHEATH, LivingMotions.SNEAK, Animations.BIPED_HOLD_UCHIGATANA_SHEATHING)
                .livingMotionModifier(CapabilityItem.Styles.SHEATH, LivingMotions.SWIM, Animations.BIPED_HOLD_UCHIGATANA_SHEATHING)
                .livingMotionModifier(CapabilityItem.Styles.SHEATH, LivingMotions.FLOAT, Animations.BIPED_HOLD_UCHIGATANA_SHEATHING)
                .livingMotionModifier(CapabilityItem.Styles.SHEATH, LivingMotions.FALL, Animations.BIPED_HOLD_UCHIGATANA_SHEATHING)
                .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, Animations.UCHIGATANA_GUARD)
                // ON_BACK intentionally has no motion overrides: EF's default hands-free idle/walk/run are used.
                .addTag(ResourceLocation.fromNamespaceAndPath("epicfight", "uchigatana"));
    }

    public static Style styleFor(LivingEntityPatch<?> entitypatch) {
        if (entitypatch instanceof PlayerPatch<?> playerPatch) {
            SkillContainer container = playerPatch.getSkill(SkillSlots.WEAPON_PASSIVE);
            if (container != null && container.getSkill() instanceof UchigatanaStatePassive
                    && container.getDataManager().hasData(EFUchigatanaSkills.STATE.get())) {
                return switch (EFUchigatanaState.byId(container.getDataManager().getDataValue(EFUchigatanaSkills.STATE.get()))) {
                    case SHEATHED -> CapabilityItem.Styles.SHEATH;
                    case IN_HAND -> CapabilityItem.Styles.TWO_HAND;
                    case ON_BACK -> EFUchigatanaStyles.ON_BACK;
                };
            }
        }
        return CapabilityItem.Styles.TWO_HAND;
    }
}
