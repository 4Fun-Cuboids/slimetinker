package io.github.sefiraat.slimetinker.i18n;

import java.util.logging.Logger;

import javax.annotation.Nonnull;

import io.github.thebusybiscuit.slimefun5.implementation.Slimefun;

/**
 * Sole class that touches {@code ItemTextResolver} / {@code registerResolver}.
 * Isolated so older Slimefun builds without that API still enable via catch.
 */
public final class TinkerItemTextResolverHook {

    private TinkerItemTextResolverHook() {}

    public static void register(@Nonnull Logger logger) {
        try {
            Slimefun.getItemTranslationService().registerResolver(new TinkerItemTextResolver());
            logger.info("Registered ItemTextResolver for composed Tinker tools/armour/parts.");
        } catch (NoClassDefFoundError | NoSuchMethodError e) {
            logger.warning("ItemTextResolver unavailable on this Slimefun build — composed names stay on the listener path only: " + e);
        } catch (Throwable t) {
            logger.warning("Failed to register ItemTextResolver: " + t);
        }
    }
}
