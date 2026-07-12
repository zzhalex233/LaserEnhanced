package com.zzhalex233.laserenhanced.core;

import zone.rong.mixinbooter.ILateMixinLoader;

import java.util.Collections;
import java.util.List;

public final class LaserEnhancedLateMixinLoader implements ILateMixinLoader {

    @Override
    public List<String> getMixinConfigs() {
        return Collections.singletonList("laserenhanced.mod.mixin.json");
    }
}
