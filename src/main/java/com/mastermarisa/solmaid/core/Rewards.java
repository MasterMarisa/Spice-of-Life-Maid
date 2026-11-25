package com.mastermarisa.solmaid.core;

public record Rewards(int hp, int armor, int attackDamage, int favorability) {
    public static final Rewards NONE = new Rewards(0, 0, 0, 0);

    public Rewards accumulated(int reached) {
        int levels = reached + 1;
        if (levels <= 0) {
            return NONE;
        }
        return new Rewards(this.hp * levels, this.armor * levels, this.attackDamage * levels, 0);
    }
}
