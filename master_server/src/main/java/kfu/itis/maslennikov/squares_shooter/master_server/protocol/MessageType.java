package kfu.itis.maslennikov.squares_shooter.master_server.protocol;

public enum MessageType {
    // ============ Серверные сообщения ============

    // Назначение ID игроку при подключении
    // Format: "PLAYER_ID:playerId" где playerId = 0 или 1
    PLAYER_ID,

    // Начало нового игрового цикла
    // Format: "NEW_CYCLE:cycleNumber:mapName:roundsToWin"
    NEW_CYCLE,

    // Начало нового раунда с указанием карты
    // Format: "NEW_ROUND:mapName"
    NEW_ROUND,

    // Обновление состояния игры (позиции, здоровье, пули)
    // Format: "GAME_STATE:p1x,p1y,p1health,p1size,p1reload;p2x,p2y,p2health,p2size,p2reload;bullet1|bullet2|..."
    GAME_STATE,

    // Окончание раунда с результатами
    // Format: "ROUND_END:winnerId:player1Wins:player2Wins"
    ROUND_END,

    // Окончание цикла с объявлением победителя
    // Format: "CYCLE_END:winnerId"
    CYCLE_END,

    // Предложение выбора усиления после цикла
    // Format: "POWERUP_CHOICE:powerup1;powerup2;powerup3;..."
    POWERUP_CHOICE,

    // Окончание игры с финальным счетом
    // Format: "GAME_END:player1Score:player2Score" или "GAME_END:-1:-1" если игрок вышел
    GAME_END,

    // ============ Клиентские сообщения ============

    // Команда движения игрока
    // Format: "MOVE:direction" где direction = LEFT|RIGHT|STOP
    MOVE,

    // Команда прыжка
    // Format: "JUMP:"
    JUMP,

    // Команда выстрела с координатами цели
    // Format: "SHOOT:targetX,targetY"
    SHOOT,

    // Отправка выбранного усиления
    // Format: "POWERUP_SELECTED:powerupData"
    POWERUP_SELECTED,

    // ============ Сообщения мастер-сервера ============

    // Запрос на создание новой комнаты
    // Format: "CREATE_ROOM:roomName;totalCycles;roundsPerCycle;powerupsPerCycle"
    CREATE_ROOM,

    // Ответ о созданной комнате с ID и портом
    // Format: "ROOM_CREATED:roomId:port"
    ROOM_CREATED,

    // Запрос списка доступных комнат
    // Format: "GET_ROOMS:"
    GET_ROOMS,

    // Ответ со списком комнат
    // Format: "ROOM_LIST:EMPTY" или "ROOM_LIST:room1|room2|..." где room = "roomId;name;players;maxPlayers;port"
    ROOM_LIST,

    // Уведомление о завершении комнаты
    // Format: "ROOM_FINISHED:roomId"
    ROOM_FINISHED;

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
