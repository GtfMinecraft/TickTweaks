
package com.example.ticktweaks;

import net.fabricmc.loader.api.FabricLoader;

import java.lang.reflect.Method;

public class TweakerooCompat {

    public static void toggleGammaTwice() {

        if (!FabricLoader.getInstance().isModLoaded("tweakeroo")) {
            System.out.println(
                "[TickTweaks] Tweakeroo not installed."
            );
            return;
        }

        try {
            Class<?> toggleClass = Class.forName(
                "fi.dy.masa.tweakeroo.config.FeatureToggle"
            );

            Object gamma = toggleClass
                .getField("TWEAK_GAMMA_OVERRIDE")
                .get(null);

            Method getter = toggleClass.getMethod(
                "getBooleanValue"
            );

            Method setter = toggleClass.getMethod(
                "setBooleanValue",
                boolean.class
            );

            boolean original = (boolean) getter.invoke(gamma);

            // First toggle.
            setter.invoke(gamma, !original);

            // Second toggle.
            setter.invoke(gamma, original);

            System.out.println(
                "[TickTweaks] Gamma Override toggled twice!"
            );

        } catch (Exception e) {
            System.err.println(
                "[TickTweaks] Gamma Override integration failed:"
            );
            e.printStackTrace();
        }
    }
}
