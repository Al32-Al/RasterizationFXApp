package com.cgvsu.rasterizationfxapp;

import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import com.cgvsu.rasterization.*;
import javafx.scene.paint.Color;
import java.util.ArrayList;
import java.util.List;

public class RasterizationController {

    @FXML
    AnchorPane anchorPane;
    @FXML
    private Canvas canvas;

    private List<Point> points = new ArrayList<>();
    private boolean drawingLine = false;
    private Point startPoint = null;

    private final Color[] gradientColors = {
            Color.RED, Color.BLUE, Color.GREEN,
            Color.YELLOW, Color.PURPLE, Color.CYAN,
            Color.ORANGE, Color.PINK, Color.BROWN,
            Color.MAGENTA, Color.LIME, Color.TEAL
    };
    private int currentColorIndex = 0;

    @FXML
    private void initialize() {
        anchorPane.prefWidthProperty().addListener((ov, oldValue, newValue) ->
                canvas.setWidth(newValue.doubleValue()));
        anchorPane.prefHeightProperty().addListener((ov, oldValue, newValue) ->
                canvas.setHeight(newValue.doubleValue()));

        clearCanvas();
        setupMouseHandlers();
    }

    private void setupMouseHandlers() {
        canvas.setOnMouseClicked(this::handleMouseClick);
        canvas.setOnMouseMoved(this::handleMouseMove);

        canvas.setOnContextMenuRequested(event -> clearAll());

        canvas.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case ESCAPE -> clearAll();
                case DELETE -> removeLastLine();
            }
        });

        canvas.setFocusTraversable(true);
    }

    private void handleMouseClick(MouseEvent event) {
        int x = (int) event.getX();
        int y = (int) event.getY();

        if (event.isControlDown()) {
            removeLastPoint();
        } else {
            handlePointClick(x, y);
        }

        canvas.requestFocus();
    }

    private void handlePointClick(int x, int y) {
        if (!drawingLine) {
            startPoint = new Point(x, y);
            points.add(startPoint);
            drawingLine = true;
        } else {
            Point endPoint = new Point(x, y);
            points.add(endPoint);
            drawLineWithGradient(startPoint, endPoint);
            drawingLine = false;
            startPoint = null;
        }
    }

    private void handleMouseMove(MouseEvent event) {
        if (drawingLine && startPoint != null) {
            redrawCanvas();

            int mouseX = (int) event.getX();
            int mouseY = (int) event.getY();

            GraphicsContext gc = canvas.getGraphicsContext2D();
            gc.setStroke(Color.rgb(100, 100, 100, 0.5));
            gc.setLineWidth(1);
            gc.strokeLine(startPoint.x, startPoint.y, mouseX, mouseY);
        }
    }

    private void drawLineWithGradient(Point start, Point end) {
        Color startColor = gradientColors[currentColorIndex];
        Color endColor = gradientColors[(currentColorIndex + 1) % gradientColors.length];

        Rasterization.drawLineBresenham(
                canvas.getGraphicsContext2D(),
                start.x, start.y,
                end.x, end.y,
                startColor,
                endColor
        );

        currentColorIndex = (currentColorIndex + 1) % gradientColors.length;
    }

    private void drawAllLines() {
        for (int i = 0; i < points.size() - 1; i += 2) {
            if (i + 1 < points.size()) {
                Point start = points.get(i);
                Point end = points.get(i + 1);

                int colorIndex = (i / 2) % gradientColors.length;
                Color startColor = gradientColors[colorIndex];
                Color endColor = gradientColors[(colorIndex + 1) % gradientColors.length];

                Rasterization.drawLineBresenham(
                        canvas.getGraphicsContext2D(),
                        start.x, start.y,
                        end.x, end.y,
                        startColor,
                        endColor
                );
            }
        }
    }

    private void removeLastPoint() {
        if (points.isEmpty()) return;

        points.remove(points.size() - 1);

        if (drawingLine) {
            drawingLine = false;
            startPoint = null;
        }

        redrawCanvas();
    }

    private void removeLastLine() {
        if (points.size() >= 2) {
            points.remove(points.size() - 1);
            points.remove(points.size() - 1);
            redrawCanvas();
        }
    }

    private void clearCanvas() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
    }

    private void redrawCanvas() {
        clearCanvas();
        drawAllLines();
    }

    private void clearAll() {
        clearCanvas();
        points.clear();
        drawingLine = false;
        startPoint = null;
        currentColorIndex = 0;
    }

    private static class Point {
        int x, y;
        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }
}