package racinggame.ui;

import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;

/**
 * Keeps a fixed-size screen fully visible when the window is resized.
 * The content is drawn at its design size and scaled up or down evenly,
 * with dark bars filling any leftover space.
 */
public class FitToWindow {

    public static StackPane wrap(Pane content, double designWidth, double designHeight) {
        content.setMinSize(designWidth, designHeight);
        content.setPrefSize(designWidth, designHeight);
        content.setMaxSize(designWidth, designHeight);

        StackPane holder = new StackPane(content);
        holder.setStyle("-fx-background-color: #0b0f1a;");
        holder.setMinSize(0, 0);

        Runnable fit = () -> {
            double scale = Math.min(holder.getWidth() / designWidth, holder.getHeight() / designHeight);
            if (scale > 0) {
                content.setScaleX(scale);
                content.setScaleY(scale);
            }
        };
        holder.widthProperty().addListener((obs, oldValue, newValue) -> fit.run());
        holder.heightProperty().addListener((obs, oldValue, newValue) -> fit.run());
        return holder;
    }
}
