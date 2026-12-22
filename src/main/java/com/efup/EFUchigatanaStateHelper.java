package com.efup;

import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.SkillSlots;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

/**
 * Common (server + client) helper used by the renderer and style provider.
 */
public final class EFUchigatanaStateHelper {
    private EFUchigatanaStateHelper() {
    }

    /**
     * Reads the single authoritative state from the weapon passive skill data.
     * Falls back to IN_HAND for non-player entities or entities without our passive.
     */
    public static EFUchigatanaState getState(LivingEntityPatch<?> entitypatch) {
        if (entitypatch instanceof PlayerPatch<?> playerPatch) {
            SkillContainer container = playerPatch.getSkill(SkillSlots.WEAPON_PASSIVE);
            if (container != null && container.getSkill() instanceof com.efup.skill.UchigatanaStatePassive
                    && container.getDataManager().hasData(EFUchigatanaSkills.STATE.get())) {
                return EFUchigatanaState.byId(container.getDataManager().getDataValue(EFUchigatanaSkills.STATE.get()));
            }
        }
        return EFUchigatanaState.IN_HAND;
    }
}
