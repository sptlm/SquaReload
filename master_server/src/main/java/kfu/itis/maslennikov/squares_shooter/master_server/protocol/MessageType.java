package kfu.itis.maslennikov.squares_shooter.master_server.protocol;

public enum MessageType {
    // Серверные сообщения
    PLAYER_ID, // Назначение ID игроку
    NEW_CYCLE, // Начало нового игрового цикла
    NEW_ROUND, // Начало нового раунда
    GAME_STATE, // Обновление состояния игры
    ROUND_END, // Окончание раунда
    CYCLE_END, // Окончание цикла
    POWERUP_CHOICE, // Предложение выбора усиления
    GAME_END, // Окончание игры

    // Клиентские сообщения
    MOVE, // Движение игрока
    JUMP, // Прыжок
    SHOOT, // Выстрел
    POWERUP_SELECTED, // Выбранное усиление

    // Сообщения мастер-сервера
    CREATE_ROOM, // Создать комнату
    ROOM_CREATED, // Комната создана (ответ)
    GET_ROOMS, // Получить список комнат
    ROOM_LIST, // Список комнат (ответ)
    ROOM_FINISHED; // Комната завершилась

    public static MessageType fromString(String message) {
        String type = message.split(":", 2)[0];
        try {
            return MessageType.valueOf(type);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown message type: " + type);
        }
    }

    public static String getData(String message) {
        String[] parts = message.split(":", 2);
        return parts.length > 1 ? parts[1] : "";
    }
}
