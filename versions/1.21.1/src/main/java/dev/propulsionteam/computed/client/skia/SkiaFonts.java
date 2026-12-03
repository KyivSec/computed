package dev.propulsionteam.computed.client.skia;

import java.io.IOException;
import java.io.InputStream;

import dev.propulsionteam.computed.Computed;
import io.github.humbleui.skija.Data;
import io.github.humbleui.skija.Font;
import io.github.humbleui.skija.FontEdging;
import io.github.humbleui.skija.FontHinting;
import io.github.humbleui.skija.FontMgr;
import io.github.humbleui.skija.FontStyle;
import io.github.humbleui.skija.Typeface;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

public final class SkiaFonts {
    private static final ResourceLocation MEDEO_MONO =
            ResourceLocation.fromNamespaceAndPath(Computed.MOD_ID, "fonts/medeomono.ttf");

    private SkiaFonts() {}

    public static Typeface loadTypeface() {
        try (InputStream in = Minecraft.getInstance().getResourceManager().open(MEDEO_MONO)) {
            return FontMgr.getDefault().makeFromData(Data.makeFromBytes(in.readAllBytes()));
        } catch (IOException e) {
            Computed.LOGGER.warn("MedeoMono font unavailable, using default", e);
            return FontMgr.getDefault().matchFamilyStyle(null, FontStyle.NORMAL);
        }
    }

    public static Font create(Typeface typeface, float size) {
        Font font = new Font(typeface, size);
        font.setSubpixel(true);
        font.setMetricsLinear(true);
        font.setBaselineSnapped(false);
        font.setHinting(FontHinting.NONE);
        font.setEdging(FontEdging.SUBPIXEL_ANTI_ALIAS);
        return font;
    }
}
