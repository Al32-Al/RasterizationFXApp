package com.cgvsu.rasterization;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelWriter;
import javafx.scene.paint.Color;

public class Rasterization {

    public static void drawLineBresenham(
            final GraphicsContext graphicsContext,
            final int x1, final int y1,
            final int x2, final int y2,
            final Color colorStart,
            final Color colorEnd)
    {
        final PixelWriter pixelWriter = graphicsContext.getPixelWriter();

        int dx = Math.abs(x2 - x1);
        int dy = Math.abs(y2 - y1);

        int sx = (x1 < x2) ? 1 : -1;
        int sy = (y1 < y2) ? 1 : -1;

        int err = dx - dy;

        int currentX = x1;
        int currentY = y1;

        double totalDistance = Math.sqrt(dx*dx + dy*dy);
        double currentDistance = 0;

        int prevX = currentX;
        int prevY = currentY;

        while (true) {
            currentDistance += Math.sqrt(
                    (currentX - prevX)*(currentX - prevX) +
                            (currentY - prevY)*(currentY - prevY)
            );

            double t = (totalDistance > 0) ? currentDistance / totalDistance : 0;

            Color currentColor = ColorInterpolator.interpolate(colorStart, colorEnd, t);

            pixelWriter.setColor(currentX, currentY, currentColor);

            prevX = currentX;
            prevY = currentY;

            if (currentX == x2 && currentY == y2) break;

            int err2 = err * 2;

            if (err2 > -dy) {
                err -= dy;
                currentX += sx;
            }

            if (err2 < dx) {
                err += dx;
                currentY += sy;
            }
        }
    }
}