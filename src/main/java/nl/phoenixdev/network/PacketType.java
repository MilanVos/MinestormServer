package nl.phoenixdev.network;

public enum PacketType {
    HANDSHAKE,
    LOGIN,
    LOGIN_SUCCESS,
    LOGIN_FAILURE,
    DISCONNECT,
    PLAYER_JOIN,
    PLAYER_LEAVE,
    PLAYER_MOVE,
    PLAYER_ACTION,
    CHAT,
    GAME_STATE,
    PING,
    PONG
}
