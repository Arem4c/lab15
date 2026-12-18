package ru.guu.lab15;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/**
 * Состояние игры: игрок, препятствия, счёт партии и статистика столкновений.
 * Логика отделена от окна, чтобы её можно было проверить без сцены.
 */
public class Game {

    public static final double WIDTH = 800;
    public static final double HEIGHT = 600;
    public static final double PLAYER_SIZE = 40;
    public static final double STEP = 20;

    private static final double START_X = (WIDTH - PLAYER_SIZE) / 2;
    private static final double START_Y = (HEIGHT - PLAYER_SIZE) / 2;
    private static final int OBSTACLE_COUNT = 8;
    private static final int MAX_PLACEMENT_ATTEMPTS = 200;

    private final Pane pane;
    private final Rectangle player;
    private final List<Rectangle> obstacles = new ArrayList<>();
    private final Random random = new Random(42); // фиксированный seed — воспроизводимая расстановка

    private int score;
    private int collisions;

    public Game(Pane pane) {
        this.pane = pane;
        this.player = new Rectangle(START_X, START_Y, PLAYER_SIZE, PLAYER_SIZE);
        player.setFill(Color.web("#f59e0b"));
        player.setArcWidth(8);
        player.setArcHeight(8);
        pane.getChildren().add(player);
        generateObstacles();
    }

    /** Расставляет препятствия внутри поля, не задевая стартовую площадку и друг друга. */
    private void generateObstacles() {
        Rectangle startZone = new Rectangle(START_X - 60, START_Y - 60,
                PLAYER_SIZE + 120, PLAYER_SIZE + 120);
        for (int i = 0; i < OBSTACLE_COUNT; i++) {
            boolean placed = false;
            for (int attempt = 0; attempt < MAX_PLACEMENT_ATTEMPTS && !placed; attempt++) {
                double width = 60 + random.nextInt(81);
                double height = 60 + random.nextInt(81);
                double x = random.nextDouble() * (WIDTH - width);
                double y = random.nextDouble() * (HEIGHT - height);
                Rectangle obstacle = new Rectangle(x, y, width, height);
                obstacle.setFill(Color.web("#ef4444"));
                obstacle.setArcWidth(10);
                obstacle.setArcHeight(10);

                if (obstacle.getBoundsInParent().intersects(startZone.getBoundsInParent())) {
                    continue;
                }
                boolean overlaps = false;
                for (Rectangle existing : obstacles) {
                    if (obstacle.getBoundsInParent().intersects(existing.getBoundsInParent())) {
                        overlaps = true;
                        break;
                    }
                }
                if (overlaps) {
                    continue;
                }
                obstacles.add(obstacle);
                pane.getChildren().add(obstacle);
                placed = true;
            }
            if (!placed) {
                System.out.println("Не удалось разместить препятствие " + (i + 1)
                        + " за " + MAX_PLACEMENT_ATTEMPTS + " попыток — пропущено.");
            }
        }
    }

    /**
     * Обрабатывает нажатие стрелки.
     *
     * @return true, если клавиша относилась к управлению игроком
     */
    public boolean handleKeyPress(KeyCode keyCode) {
        double dx = 0;
        double dy = 0;
        switch (keyCode) {
            case LEFT -> dx = -STEP;
            case RIGHT -> dx = STEP;
            case UP -> dy = -STEP;
            case DOWN -> dy = STEP;
            default -> {
                return false;
            }
        }

        double newX = clamp(player.getX() + dx, 0, WIDTH - PLAYER_SIZE);
        double newY = clamp(player.getY() + dy, 0, HEIGHT - PLAYER_SIZE);
        if (newX == player.getX() && newY == player.getY()) {
            // Нажатие в стену: позиция не изменилась, очко не начисляется.
            return true;
        }

        player.setX(newX);
        player.setY(newY);

        if (collidesWithObstacle()) {
            // Одно столкновение — одно увеличение статистики и сброс партии.
            reset(true);
        } else {
            score++;
        }
        return true;
    }

    /** Сравнение границ в одной системе координат: оба узла лежат в одном Pane. */
    private boolean collidesWithObstacle() {
        for (Rectangle obstacle : obstacles) {
            if (player.getBoundsInParent().intersects(obstacle.getBoundsInParent())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Возвращает игрока в начало и обнуляет счёт партии.
     *
     * @param countCollision true, если сброс вызван столкновением
     */
    public void reset(boolean countCollision) {
        if (countCollision) {
            collisions++;
        }
        score = 0;
        player.setX(START_X);
        player.setY(START_Y);
    }

    /** Кнопка «Начать заново»: сбрасывает партию, статистика сеанса сохраняется. */
    public void restart() {
        reset(false);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    public int getScore() {
        return score;
    }

    public int getCollisions() {
        return collisions;
    }

    public Rectangle getPlayer() {
        return player;
    }

    public List<Rectangle> getObstacles() {
        return List.copyOf(obstacles);
    }
}
