package com.efup;

import com.efup.skill.UchigatanaStatePassive;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import yesman.epicfight.api.forgeevent.SkillBuildEvent;
import yesman.epicfight.api.forgeevent.WeaponCapabilityPresetRegistryEvent;
import yesman.epicfight.api.utils.PacketBufferCodec;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillBuilder;
import yesman.epicfight.skill.SkillCategories;
import yesman.epicfight.skill.SkillDataKey;

@Mod.EventBusSubscriber(modid = EFUchigatanaPlus.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class EFUchigatanaSkills {
    public static final DeferredRegister<SkillDataKey<?>> DATA_KEYS = DeferredRegister.create(
            ResourceLocation.fromNamespaceAndPath("epicfight", "skill_data_keys"), EFUchigatanaPlus.MODID);

    /** 0 = SHEATHED, 1 = IN_HAND, 2 = ON_BACK. Synced to the owner and tracking players. */
    public static final RegistryObject<SkillDataKey<Integer>> STATE = DATA_KEYS.register(
            "uchigatana_state", () -> SkillDataKey.createSkillDataKey(PacketBufferCodec.INTEGER, 0, true,
                    UchigatanaStatePassive.class));

    /** Server-side idle counter (ticks) before auto-sheathing. */
    public static final RegistryObject<SkillDataKey<Integer>> IDLE_TICKS = DATA_KEYS.register(
            "uchigatana_idle_ticks", () -> SkillDataKey.createSkillDataKey(PacketBufferCodec.INTEGER, 0, false,
                    UchigatanaStatePassive.class));

    public static Skill UCHIGATANA_STATE;

    private EFUchigatanaSkills() {
    }

    @SubscribeEvent
    public static void onSkillBuild(SkillBuildEvent event) {
        SkillBuildEvent.ModRegistryWorker worker = event.createRegistryWorker(EFUchigatanaPlus.MODID);
        UCHIGATANA_STATE = worker.build("uchigatana_state", UchigatanaStatePassive::new,
                new SkillBuilder<Skill>()
                        .setCategory(SkillCategories.WEAPON_PASSIVE)
                        .setActivateType(Skill.ActivateType.ONE_SHOT)
                        .setResource(Skill.Resource.NONE));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onWeaponPresets(WeaponCapabilityPresetRegistryEvent event) {
        // Replace only the preset entry. EFUchigatanaCapability forwards every other item to the vanilla EF builder.
        // LOWEST priority runs last, so addons that overwrite stock presets (e.g. EpicFight-Extra) cannot win here.
        ResourceLocation key = ResourceLocation.fromNamespaceAndPath("epicfight", "uchigatana");
        var previous = event.getTypeEntry().get(key);
        if (previous != null) {
            EFUchigatanaPlus.LOGGER.info("Overriding epicfight:uchigatana preset (previous provider: {})",
                    previous.getClass().getName());
        }
        event.getTypeEntry().put(key, EFUchigatanaCapability::build);
    }

    public static boolean isOurUchigatana(Item item) {
        return item == net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(
                ResourceLocation.fromNamespaceAndPath("epicfight", "uchigatana"));
    }
}
