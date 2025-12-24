package com.cgvsu.rasterization;

import javafx.scene.paint.Color;

public class ColorInterpolator {
    public static Color interpolate(Color startColor, Color endColor, double t) {
        t = Math.max(0, Math.min(1, t));

        double r = startColor.getRed()   + (endColor.getRed()   - startColor.getRed())   * t;
        double g = startColor.getGreen() + (endColor.getGreen() - startColor.getGreen()) * t;
        double b = startColor.getBlue()  + (endColor.getBlue()  - startColor.getBlue())  * t;
        double a = startColor.getOpacity() + (endColor.getOpacity() - startColor.getOpacity()) * t;

        return new Color(r, g, b, a);
    }
}