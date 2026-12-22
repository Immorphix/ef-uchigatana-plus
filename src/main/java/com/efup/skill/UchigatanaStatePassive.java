package com.efup.skill;

import com.efup.EFUchigatanaPlus;
import com.efup.EFUchigatanaSkills;
import com.efup.EFUchigatanaState;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import yesman.epicfight.api.animation.types.AttackAnimation;
import yesman.epicfight.gameasset.EpicFightSounds;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillBuilder;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.SkillDataKeys;
import yesman.epicfight.skill.SkillDataManager;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;
import yesman.epicfight.world.entity.eventlistener.PlayerEventListener;

import java.util.UUID;

/**
 * Weapon passive for the uchigatana. Owns the single three-position state and derives the
 * Epic Fight style (and therefore living/attack animations) from it.
 */
public class UchigatanaStatePassive extends Skill {
    private static final UUID EVENT_UUID = UUID.fromString("7f4d1c62-8e3b-4a51-9c1d-ef0c0a7d1a01");
    /** 5 seconds without sprint/actions/using items before auto-sheathing. */
    public static final int AUTO_SHEATHE_TICKS = 100;

    public UchigatanaStatePassive(SkillBuilder<? extends Skill> builder) {
        super(builder);
    }

    @Override
    public void onInitiate(SkillContainer container) {
        super.onInitiate(container);
        SkillDataManager data = container.getDataManager();

        // Base BattojutsuSkill reads SHEATH from the WEAPON_PASSIVE container. Register it on our skill too.
        if (!data.hasData(SkillDataKeys.SHEATH.get())) {
            data.registerData(SkillDataKeys.SHEATH.get());
        }
        if (!data.hasData(EFUchigatanaSkills.STATE.get())) {
            data.registerData(EFUchigatanaSkills.STATE.get());
        }
        if (!data.hasData(EFUchigatanaSkills.IDLE_TICKS.get())) {
            data.registerData(EFUchigatanaSkills.IDLE_TICKS.get());
        }

        EFUchigatanaState initial = EFUchigatanaState.byId(data.getDataValue(EFUchigatanaSkills.STATE.get()));
        data.setData(SkillDataKeys.SHEATH.get(), initial.isSheathed());

        if (container.getExecutor().isLogicalClient()) {
            return;
        }

        PlayerEventListener listener = container.getExecutor().getEventListener();

        // Any attack animation (basic attack, sheath draw, Battojutsu, etc.) means the blade is drawn.
        // Non-attack MainFrameAnimations (e.g. Epic ParCool vault/climb actions) must NOT touch the weapon state.
        // The animation itself was already selected from the previous style, so sheath draw attacks still play.
        listener.addEventListener(PlayerEventListener.EventType.ACTION_EVENT_SERVER, EVENT_UUID, event -> {
            if (!container.getExecutor().isLogicalClient()
                    && event.getAnimation().get() instanceof AttackAnimation) {
                setState(container, EFUchigatanaState.IN_HAND);
            }
        });

        // Using an item / raising guard counts as drawing the blade.
        listener.addEventListener(PlayerEventListener.EventType.SERVER_ITEM_USE_EVENT, EVENT_UUID, event -> {
            if (!container.getExecutor().isLogicalClient()) {
                setState(container, EFUchigatanaState.IN_HAND);
            }
        });
    }

    @Override
    public void onRemoved(SkillContainer container) {
        super.onRemoved(container);
        PlayerEventListener listener = container.getExecutor().getEventListener();
        listener.removeListener(PlayerEventListener.EventType.ACTION_EVENT_SERVER, EVENT_UUID);
        listener.removeListener(PlayerEventListener.EventType.SERVER_ITEM_USE_EVENT, EVENT_UUID);
    }

    @Override
    public void updateContainer(SkillContainer container) {
        super.updateContainer(container);

        if (container.getExecutor().isLogicalClient()) {
            return;
        }

        SkillDataManager data = container.getDataManager();
        if (!data.hasData(EFUchigatanaSkills.STATE.get())) {
            return;
        }

        ServerPlayerPatch executor = container.getServerExecutor();
        Player player = executor.getOriginal();

        if (executor.getEntityState().inaction()) {
            return;
        }

        EFUchigatanaState state = EFUchigatanaState.byId(data.getDataValue(EFUchigatanaSkills.STATE.get()));

        switch (state) {
            case ON_BACK -> {
                if (!player.isSprinting()) {
                    setState(container, EFUchigatanaState.SHEATHED);
                }
            }
            case SHEATHED -> {
                if (player.isSprinting()) {
                    setState(container, EFUchigatanaState.ON_BACK);
                }
            }
            case IN_HAND -> {
                boolean active = player.isSprinting()
                        || player.isUsingItem()
                        || executor.isHoldingAny()
                        || player.isPassenger();

                int idleTicks = data.getDataValue(EFUchigatanaSkills.IDLE_TICKS.get());
                idleTicks = active ? 0 : idleTicks + 1;
                data.setData(EFUchigatanaSkills.IDLE_TICKS.get(), idleTicks);

                if (idleTicks >= AUTO_SHEATHE_TICKS) {
                    setState(container, EFUchigatanaState.SHEATHED);
                }
            }
        }
    }

    /**
     * Single entry point for state transitions. Server authoritative; updates the base SHEATH flag
     * and asks Epic Fight to rebuild living animations for the new style.
     */
    public static void setState(SkillContainer container, EFUchigatanaState newState) {
        if (container.getExecutor().isLogicalClient()) {
            return;
        }

        SkillDataManager data = container.getDataManager();
        int oldId = data.hasData(EFUchigatanaSkills.STATE.get())
                ? data.getDataValue(EFUchigatanaSkills.STATE.get())
                : 0;

        if (oldId == newState.id()) {
            data.setData(SkillDataKeys.SHEATH.get(), newState.isSheathed());
            data.setData(EFUchigatanaSkills.IDLE_TICKS.get(), 0);
            return;
        }

        data.setDataSync(EFUchigatanaSkills.STATE.get(), newState.id());
        data.setData(SkillDataKeys.SHEATH.get(), newState.isSheathed());
        data.setData(EFUchigatanaSkills.IDLE_TICKS.get(), 0);

        container.getServerExecutor().modifyLivingMotionByCurrentItem(false);
        playTransitionEffects(container.getServerExecutor().getOriginal(),
                EFUchigatanaState.byId(oldId), newState);
        EFUchigatanaPlus.LOGGER.debug("uchigatana position -> {}", newState);
    }

    /**
     * Lightweight client-visible feedback for state changes (vanilla particles + stock Epic Fight sound families).
     * Purely cosmetic; no extra assets or dependencies.
     */
    private static void playTransitionEffects(Player player, EFUchigatanaState oldState, EFUchigatanaState newState) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }

        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();
        Vec3 look = player.getLookAngle();
        double fx = x + look.x * 0.45D;
        double fy = y + 1.15D;
        double fz = z + look.z * 0.45D;

        switch (newState) {
            case IN_HAND -> {
                // Draw / unsheathe: silver glint and a short arc at hand height.
                level.sendParticles(ParticleTypes.ENCHANT, fx, fy, fz, 9, 0.22D, 0.28D, 0.22D, 0.02D);
                level.sendParticles(ParticleTypes.CRIT, fx, fy, fz, 4, 0.12D, 0.16D, 0.12D, 0.03D);
                level.playSound(null, x, y, z, EpicFightSounds.SWORD_IN.get(), SoundSource.PLAYERS, 0.35F, 1.25F);
            }
            case SHEATHED -> {
                // Auto-sheathe: a small puff at the hip and a softer click. ON_BACK -> SHEATHED is silent.
                if (oldState == EFUchigatanaState.IN_HAND) {
                    level.sendParticles(ParticleTypes.CLOUD, x, y + 0.85D, z, 5, 0.16D, 0.18D, 0.16D, 0.01D);
                    level.playSound(null, x, y, z, EpicFightSounds.SWORD_IN.get(), SoundSource.PLAYERS, 0.35F, 0.85F);
                }
            }
            case ON_BACK -> {
                // Moving the scabbard onto the back while sprinting: tiny air puff only.
                level.sendParticles(ParticleTypes.CLOUD, x, y + 1.1D, z, 3, 0.12D, 0.22D, 0.12D, 0.01D);
            }
        }
    }
}
