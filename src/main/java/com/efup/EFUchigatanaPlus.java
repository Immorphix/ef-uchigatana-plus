package com.efup;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import yesman.epicfight.world.capabilities.item.Style;

@Mod(EFUchigatanaPlus.MODID)
public final class EFUchigatanaPlus {
    public static final String MODID = "ef_uchigatana_plus";
    public static final Logger LOGGER = LogUtils.getLogger();

    public EFUchigatanaPlus(FMLJavaModLoadingContext context) {
        Style.ENUM_MANAGER.registerEnumCls(MODID, EFUchigatanaStyles.class);
        EFUchigatanaSkills.DATA_KEYS.register(context.getModEventBus());
    }
}
