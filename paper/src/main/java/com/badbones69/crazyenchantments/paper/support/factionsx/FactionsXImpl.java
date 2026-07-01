package com.badbones69.crazyenchantments.paper.support.factionsx;

import com.badbones69.crazyenchantments.paper.api.constants.Support;
import com.ryderbelserion.fusion.core.api.registry.mods.objects.Mod;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class FactionsXImpl extends Mod {

    public FactionsXImpl() {
        super(Support.factionsx);
    }

    @Override
    public Mod init() {
        if (isEnabled()) {
            new FactionsXSupport().init();
        }

        return this;
    }
}