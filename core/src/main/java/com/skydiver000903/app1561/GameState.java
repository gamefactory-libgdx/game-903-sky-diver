package com.skydiver000903.app1561;

public class GameState {
    public int score;
    public float distanceFallen;
    public int coinsCollected;
    public int gemsCollected;
    public ZoneType currentZone;
    public boolean newHighScore;

    public GameState() {}

    public GameState(int score, float distanceFallen, int coins, int gems, ZoneType zone) {
        this.score = score;
        this.distanceFallen = distanceFallen;
        this.coinsCollected = coins;
        this.gemsCollected = gems;
        this.currentZone = zone;
    }
}
