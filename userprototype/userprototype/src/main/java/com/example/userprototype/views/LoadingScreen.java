package com.example.userprototype.views;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.StrokeLineCap;
import javafx.stage.Stage;

public class LoadingScreen extends Application {

    private static final double W  = 1024; // Updated to match HelloApplication
    private static final double H  = 700;
    private static final double CX = W / 2.0;
    private static final double CY = H / 2.0 + 10;

    private static final double BODY_W  = 90;
    private static final double BODY_H  = 120;
    private static final double NECK_W  = 38;
    private static final double NECK_H  = 22;
    private static final double CAP_W   = 30;
    private static final double CAP_H   = 12;
    private static final double BODY_R  = 18;
    private static final double NECK_R  = 7;
    private static final double CAP_R   = 6;

    private static final double ARM_RADIUS  = 74;
    private static final double ARM_SPAN    = 95;
    private static final double ARM_W       = 7.0;

    private double waterLevel  = 0.0;
    private double waveOffset  = 0.0;
    private double flowOffset  = 0.0;
    private double arrowSpin   = 0.0;

    private AnimationTimer timer; // Added for lifecycle management

    @Override
    public void start(final Stage stage) {
        Canvas canvas = new Canvas(W, H);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        final long[] last = {0};

        this.timer = new AnimationTimer() {
            @Override public void handle(long now) {
                double dt = (last[0] == 0) ? 0 : (now - last[0]) / 1_000_000_000.0;
                last[0] = now;

                waterLevel += dt * 0.22;
                if (waterLevel > 1.08) waterLevel = 0.0;
                waveOffset += dt * 2.8;
                arrowSpin = (arrowSpin + dt * 55) % 360;
                flowOffset = (flowOffset + dt * 1.2) % 1.0;

                draw(gc);
            }
        };

        StackPane root = new StackPane(canvas);
        root.setStyle("-fx-background-color: #F2F2F0;");

        stage.setScene(new Scene(root, W, H));
        stage.setTitle("Sprout — Loading");
        try {
            stage.getIcons().add(new javafx.scene.image.Image(getClass().getResourceAsStream("/com/example/userprototype/icons/logo.png")));
        } catch (Exception ignored) {}
        timer.start();
    }

    // Call this from HelloApplication when transitioning
    public void stopAnimation() {
        if (timer != null) {
            timer.stop();
        }
    }

    private void draw(GraphicsContext gc) {
        gc.clearRect(0, 0, W, H);
        gc.setFill(Color.web("#F2F2F0"));
        gc.fillRect(0, 0, W, H);

        double bx = CX - BODY_W / 2.0;
        double by = CY - BODY_H / 2.0;

        drawWater(gc, bx, by);
        drawBottleShell(gc, bx, by);
        drawRecycleArrows(gc);
        drawCapAndEyes(gc, by);
    }

    private void drawWater(GraphicsContext gc, double bx, double by) {
        double clamped    = Math.min(waterLevel, 1.0);
        double bodyBottom = by + BODY_H;
        double waterTop   = bodyBottom - clamped * BODY_H;

        gc.save();
        roundRectPath(gc, bx, by, BODY_W, BODY_H, BODY_R);
        gc.clip();

        double wAmp  = 4.5;
        double wFreq = 2.0 * Math.PI / (BODY_W / 1.4);

        gc.beginPath();
        gc.moveTo(bx, bodyBottom);
        gc.lineTo(bx, waterTop);
        for (int i = 0; i <= (int) BODY_W + 2; i++) {
            double x = bx + i;
            double y = waterTop + Math.sin(waveOffset + x * wFreq) * wAmp;
            gc.lineTo(x, y);
        }
        gc.lineTo(bx + BODY_W, bodyBottom);
        gc.closePath();

        LinearGradient waterGrad = new LinearGradient(
                0, waterTop, 0, bodyBottom, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#6EC0EE", 0.90)),
                new Stop(1.0, Color.web("#2E8CC0", 0.98))
        );
        gc.setFill(waterGrad);
        gc.fill();
        gc.restore();
    }

    private void drawBottleShell(GraphicsContext gc, double bx, double by) {
        Color green = Color.web("#5BAA58");
        gc.setStroke(green);
        gc.setLineWidth(5.0);
        gc.setLineCap(StrokeLineCap.ROUND);
        roundRectStroke(gc, bx, by, BODY_W, BODY_H, BODY_R);
        double nx = CX - NECK_W / 2.0;
        double ny = by - NECK_H;
        roundRectStroke(gc, nx, ny, NECK_W, NECK_H, NECK_R);
    }

    private void drawRecycleArrows(GraphicsContext gc) {
        gc.save();
        gc.translate(CX, CY);
        gc.rotate(arrowSpin);
        Color arrowGreen = Color.web("#5BAA58");
        Color arrowHighlight = Color.web("#8DD68A");
        double r = ARM_RADIUS;
        for (int arm = 0; arm < 3; arm++) {
            double armStart = arm * 120.0;
            gc.setStroke(arrowGreen);
            gc.setLineWidth(ARM_W);
            gc.setLineCap(StrokeLineCap.ROUND);
            gc.strokeArc(-r, -r, r * 2, r * 2, -(armStart), -ARM_SPAN, ArcType.OPEN);
            double hlPos  = (flowOffset + arm / 3.0) % 1.0;
            double hlAngle = Math.toRadians(armStart + hlPos * ARM_SPAN);
            gc.setFill(arrowHighlight);
            gc.fillOval(Math.cos(hlAngle) * r - 4, Math.sin(hlAngle) * r - 4, 8, 8);
            double endRad = Math.toRadians(armStart + ARM_SPAN);
            double tipX   = Math.cos(endRad) * r;
            double tipY   = Math.sin(endRad) * r;
            double tang = endRad + Math.PI / 2.0;
            gc.setFill(arrowGreen);
            gc.fillPolygon(new double[]{tipX, tipX + Math.cos(tang - 0.45) * 13, tipX + Math.cos(tang + 0.45) * 13},
                    new double[]{tipY, tipY + Math.sin(tang - 0.45) * 13, tipY + Math.sin(tang + 0.45) * 13}, 3);
        }
        gc.restore();
    }

    private void drawCapAndEyes(GraphicsContext gc, double by) {
        Color green = Color.web("#5BAA58");
        Color darkGreen = Color.web("#3A7A38");
        double nx = CX - NECK_W / 2.0;
        double ny = by - NECK_H;
        double capX = CX - CAP_W / 2.0;
        double capY = ny - CAP_H;
        gc.setFill(green);
        roundRectFill(gc, capX, capY, CAP_W, CAP_H, CAP_R);
        double eyeR = 7;
        double eyeY = capY - eyeR + 2;
        gc.fillOval(capX + 1, eyeY, eyeR, eyeR);
        gc.fillOval(capX + CAP_W - eyeR - 1, eyeY, eyeR, eyeR);
        gc.setFill(darkGreen);
        double pupilR = 3.5;
        gc.fillOval(capX + 1 + (eyeR - pupilR) / 2, eyeY + (eyeR - pupilR) / 2, pupilR, pupilR);
        gc.fillOval(capX + CAP_W - eyeR - 1 + (eyeR - pupilR) / 2, eyeY + (eyeR - pupilR) / 2, pupilR, pupilR);
    }

    private void roundRectPath(GraphicsContext gc, double x, double y, double w, double h, double r) {
        gc.beginPath();
        gc.moveTo(x + r, y);
        gc.lineTo(x + w - r, y);   gc.arcTo(x+w, y,   x+w, y+r,   r);
        gc.lineTo(x + w, y+h-r);   gc.arcTo(x+w, y+h, x+w-r, y+h, r);
        gc.lineTo(x + r, y + h);   gc.arcTo(x,   y+h, x,   y+h-r, r);
        gc.lineTo(x, y + r);       gc.arcTo(x,   y,   x+r, y,      r);
        gc.closePath();
    }

    private void roundRectStroke(GraphicsContext gc, double x, double y, double w, double h, double r) {
        roundRectPath(gc, x, y, w, h, r); gc.stroke();
    }

    private void roundRectFill(GraphicsContext gc, double x, double y, double w, double h, double r) {
        roundRectPath(gc, x, y, w, h, r); gc.fill();
    }
}
