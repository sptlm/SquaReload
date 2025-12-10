package kfu.itis.maslennikov.app;

import javafx.scene.canvas.Canvas;

public class ResizableCanvas extends Canvas {
    
    public ResizableCanvas() {
        super();
    }

    @Override
    public boolean isResizable() {
        return true;
    }

    @Override
    public double prefWidth(double height) {
        return getWidth();
    }

    @Override
    public double prefHeight(double width) {
        return getHeight();
    }
}