package dev.adv3d;

import java.lang.reflect.Method;

/** Обращение к StereoCraft через reflection, чтобы не требовать его .jar при сборке. */
public final class Stereo {
    private static final Object STATE;
    private static final Object GUI_PASS;
    private static final Method IS_ACTIVE, EYE_OFFSET, FOR_EACH_EYE;

    static {
        try {
            Class<?> state = Class.forName("com.mitchellmarx.stereoscopic.core.StereoState");
            Class<?> renderer = Class.forName("com.mitchellmarx.stereoscopic.render.PerEyeRenderer");
            Class<?> pass = Class.forName("com.mitchellmarx.stereoscopic.render.PerEyeRenderer$Pass");
            STATE = state.getField("INSTANCE").get(null);
            GUI_PASS = pass.getField("GUI").get(null);
            IS_ACTIVE = state.getMethod("isActive");
            EYE_OFFSET = state.getMethod("getEyeOffset");
            FOR_EACH_EYE = renderer.getMethod("runForEachEye", pass, Runnable.class);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("StereoCraft API не найден", e);
        }
    }

    public static float eyeOffset() {
        try {
            return (float) EYE_OFFSET.invoke(STATE);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    public static void forEachEye(Runnable draw) {
        try {
            if ((boolean) IS_ACTIVE.invoke(STATE)) FOR_EACH_EYE.invoke(null, GUI_PASS, draw);
            else draw.run();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
