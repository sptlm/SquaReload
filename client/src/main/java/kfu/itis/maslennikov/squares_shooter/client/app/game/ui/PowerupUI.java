package kfu.itis.maslennikov.squares_shooter.client.app.game.ui;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Line;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import kfu.itis.maslennikov.squares_shooter.client.model.entity.Powerup;

/** Класс для отображения UI выбора усилений. */
public class PowerupUI {

    /**
     * Показывает диалоговое окно выбора усиления
     *
     * @param powerups Список доступных усилений
     * @param parentStage Родительское окно
     * @param onPowerupSelected Callback, вызываемый при выборе усиления
     */
    public void showPowerupChoice(List<Powerup> powerups, Stage parentStage, Consumer<Powerup> onPowerupSelected) {
        // Создаём диалоговое окно
        Stage dialog = new Stage();
        dialog.initOwner(parentStage);
        dialog.initModality(Modality.NONE); // Не блокирует главное окно
        dialog.initStyle(StageStyle.UNDECORATED); // Без системной рамки
        dialog.setTitle("Choose Powerup");

        // Создаём корневой контейнер
        VBox root = new VBox(15);
        root.setStyle("-fx-background-color: #2b2b2b;" + "-fx-border-color: #171717;"
                + "-fx-border-width: 3px;"
                + "-fx-padding: 20;");

        // Заголовок
        Label header = new Label("Choose Your Powerup");
        header.setStyle(
                "-fx-font-size: 20px;" + "-fx-font-weight: bold;" + "-fx-text-fill: white;" + "-fx-alignment: center;");
        header.setMaxWidth(Double.MAX_VALUE);

        // Горизонтальный контейнер для карточек усилений
        HBox cardsBox = new HBox(15);
        cardsBox.setAlignment(Pos.CENTER);
        cardsBox.setStyle("-fx-padding: 10;");

        // Создаём карточку для каждого усиления
        for (Powerup powerup : powerups) {
            VBox card = createPowerupCard(powerup, () -> {
                // При выборе усиления вызываем callback и закрываем окно
                onPowerupSelected.accept(powerup);
                dialog.close();
            });
            cardsBox.getChildren().add(card);
        }

        // Создаём прокручиваемую панель для карточек
        ScrollPane scrollPane = new ScrollPane(cardsBox);
        scrollPane.setMinHeight(350);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setPannable(true); // Можно перетаскивать содержимое
        scrollPane.setStyle(
                "-fx-background: #2b2b2b;" + "-fx-background-color: #2b2b2b;" + "-fx-border-color: transparent;");

        // Настраиваем горизонтальную прокрутку колесом мыши
        scrollPane.setOnScroll(event -> {
            double deltaX = event.getDeltaY() * 2; // Вертикальное колесико
            double width = scrollPane.getContent().getBoundsInLocal().getWidth();

            // Прокручиваем горизонтально
            scrollPane.setHvalue(scrollPane.getHvalue() - deltaX / width);
            event.consume();
        });

        root.getChildren().addAll(header, scrollPane);

        // Рассчитываем размер окна в зависимости от количества усилений
        int cardWidth = 180;
        int maxCardsVisible = 5;
        int windowWidth = (cardWidth + 15) * Math.min(powerups.size(), maxCardsVisible) + 55;

        Scene scene = new Scene(root, windowWidth, 350);
        dialog.setScene(scene);

        // Центрируем окно относительно главного окна
        dialog.setOnShown(e -> {
            dialog.setX(parentStage.getX() + (parentStage.getWidth() - dialog.getWidth()) / 2);
            dialog.setY(parentStage.getY() + (parentStage.getHeight() - dialog.getHeight()) / 2);
        });

        dialog.show();
    }

    /**
     * Создаёт карточку усиления
     *
     * @param powerup Объект усиления
     * @param onSelect Callback при выборе этого усиления
     * @return VBox с карточкой
     */
    private VBox createPowerupCard(Powerup powerup, Runnable onSelect) {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: #1e1e1e;" + "-fx-border-color: "
                + powerup.getRarity().getColorHex() + ";" + "-fx-border-width: 3px;"
                + "-fx-border-radius: 8px;"
                + "-fx-background-radius: 8px;"
                + "-fx-padding: 15;"
                + "-fx-cursor: hand;"
                + "-fx-min-width: 180;"
                + "-fx-max-width: 180;");

        // Название усиления
        Label nameLabel = new Label(powerup.getName());
        nameLabel.setWrapText(true);
        nameLabel.setMaxWidth(150);
        nameLabel.setStyle("-fx-font-weight: bold;" + "-fx-font-size: 16px;"
                + "-fx-text-fill: "
                + powerup.getRarity().getColorHex() + ";" + "-fx-alignment: center;");

        // Редкость усиления
        Label rarityLabel = new Label(powerup.getRarity().toString());
        rarityLabel.setStyle("-fx-font-size: 11px;" + "-fx-font-weight: bold;"
                + "-fx-text-fill: "
                + powerup.getRarity().getColorHex() + ";" + "-fx-padding: 3 8 3 8;"
                + "-fx-background-radius: 3px;"
                + "-fx-alignment: center;");
        rarityLabel.setMaxWidth(Double.MAX_VALUE);

        // Разделитель
        Line separator = new Line(0, 0, 150, 0);
        separator.setStroke(javafx.scene.paint.Color.web(powerup.getRarity().getColorHex(), 0.4));
        separator.setStrokeWidth(2);

        // Контейнер для эффектов усиления
        VBox effectsBox = new VBox(5);
        effectsBox.setStyle("-fx-alignment: center-left;");

        // Добавляем каждый эффект
        for (Map.Entry<Powerup.StatType, Float> effect : powerup.getEffects().entrySet()) {
            int percent = Math.round((effect.getValue() - 1) * 100);
            String sign = percent >= 0 ? "+" : "";
            String color = percent >= 0 ? "#4CAF50" : "#F44336"; // Зелёный/красный
            String statName = formatStatName(effect.getKey());

            Label effectLabel = new Label("• " + statName + ": " + sign + percent + "%");
            effectLabel.setWrapText(true);
            effectLabel.setMaxWidth(150);
            effectLabel.setStyle("-fx-font-size: 12px;" + "-fx-text-fill: " + color + ";");
            effectsBox.getChildren().add(effectLabel);
        }

        card.getChildren().addAll(nameLabel, rarityLabel, separator, effectsBox);

        // Эффект при наведении мыши - увеличение карточки
        card.setOnMouseEntered(e -> {
            card.setStyle(card.getStyle() + "-fx-scale-x: 1.05;" + "-fx-scale-y: 1.05;");
        });

        card.setOnMouseExited(e -> {
            card.setStyle(card.getStyle().replaceAll("-fx-scale-x: 1.05;" + "-fx-scale-y: 1.05;", ""));
        });

        // Обработка клика - выбор усиления
        card.setOnMouseClicked(e -> onSelect.run());

        return card;
    }

    /**
     * Форматирует название характеристики для отображения
     *
     * @param stat Тип характеристики
     * @return Читаемое название
     */
    private String formatStatName(Powerup.StatType stat) {
        switch (stat) {
            case SIZE:
                return "Size";
            case SPEED:
                return "Speed";
            case HEALTH:
                return "Health";
            case BULLET_SPEED:
                return "Bullet Speed";
            case FIRE_RATE:
                return "Fire Rate";
            case DAMAGE:
                return "Damage";
            default:
                return stat.toString();
        }
    }
}
