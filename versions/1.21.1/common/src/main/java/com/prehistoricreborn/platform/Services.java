package com.prehistoricreborn.platform;

import com.prehistoricreborn.platform.services.IPlatformHelper;
import java.util.ServiceLoader;

/**
 * The loader-specific services, found with {@link ServiceLoader}: each loader module (neoforge/, fabric/, forge/) ships
 * one implementation and names it in META-INF/services/com.prehistoricreborn.platform.services.IPlatformHelper.
 * Common code calls {@code Services.PLATFORM.xyz()} where the loaders differ.
 */
public final class Services {
    public static final IPlatformHelper PLATFORM = load(IPlatformHelper.class);

    private Services() {}

    public static <T> T load(Class<T> type) {
        // (as in the MultiLoader template: ServiceLoader.load(type) works on all three loaders' class loaders / module layers)
        return ServiceLoader.load(type).findFirst()
                .orElseThrow(() -> new IllegalStateException("No implementation of " + type.getName() + " for this mod loader"));
    }
}
