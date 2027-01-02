package com.Nxer.TwistSpaceTechnology.common.machine.UI.MUI2;

import static com.Nxer.TwistSpaceTechnology.TwistSpaceTechnology.RESOURCE_ROOT_ID;

import com.cleanroommc.modularui.api.drawable.IDrawable;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.api.value.IBoolValue;
import com.cleanroommc.modularui.drawable.GuiDraw;
import com.cleanroommc.modularui.drawable.Rectangle;
import com.cleanroommc.modularui.drawable.UITexture;
import com.cleanroommc.modularui.widget.ParentWidget;
import com.cleanroommc.modularui.widgets.ToggleButton;

/** A 16x16 MUI2 checkbox with an optional read-only placeholder. */
public final class TSTCheckBox {

    private static final UITexture EMPTY = UITexture.fullImage(RESOURCE_ROOT_ID, "icons/UITextures/checkbox_empty");
    private static final UITexture CHECKED = UITexture.builder()
        .location(RESOURCE_ROOT_ID, "icons/UITextures/checkbox_checked")
        .nonOpaque()
        .build();

    /** Keep the binding intact while showing a non-interactive, empty box with a tooltip. */
    public static ParentWidget<?> create(int rgb, IBoolValue<?> value, IBoolValue<?> enabled, IKey disabledHint) {
        return new ParentWidget<>().size(16, 16)
            .child(
                create(rgb).value(value)
                    .setEnabledIf(w -> enabled.getBoolValue()))
            .child(
                EMPTY.asWidget()
                    .size(16, 16)
                    .overlay(new Rectangle().color(0xA0444444))
                    .tooltipBuilder(t -> t.addLine(disabledHint))
                    .setEnabledIf(w -> !enabled.getBoolValue()));
    }

    /** Accepts RGB or ARGB. The mask supplies the shading and opacity for every accent color. */
    public static ToggleButton create(int rgb) {
        int accent = rgb | 0xFF000000;
        IDrawable tint = (context, x, y, width, height, theme) -> GuiDraw
            .drawRect(x + 2, y + 2, width - 4, height - 4, accent);
        IDrawable outline = new Rectangle().color(accent)
            .hollow(1);
        return new ToggleButton().size(16, 16)
            .background(false, EMPTY)
            .background(true, tint, CHECKED)
            .hoverBackground(false, EMPTY, outline)
            .hoverBackground(true, tint, CHECKED, outline);
    }
}
