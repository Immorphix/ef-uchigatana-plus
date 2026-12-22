package com.efup;

import yesman.epicfight.world.capabilities.item.Style;

/**
 * Extra Epic Fight style for carrying the uchigatana on the back (hands free living animations).
 */
public enum EFUchigatanaStyles implements Style {
    ON_BACK(false);

    private final boolean canUseOffhand;
    private final int id;

    EFUchigatanaStyles(boolean canUseOffhand) {
        this.canUseOffhand = canUseOffhand;
        this.id = Style.ENUM_MANAGER.assign(this);
    }

    @Override
    public boolean canUseOffhand() {
        return this.canUseOffhand;
    }

    @Override
    public int universalOrdinal() {
        return this.id;
    }
}
