package ru.permasha.defender.data;

import net.minecraft.nbt.CompoundTag;

public class PlayerData {

    private boolean stateActive = false;

    public boolean isStateActive() {
        return stateActive;
    }

    public void setStateActive(boolean active) {
        stateActive = active;
    }

    public void saveNBTData(CompoundTag nbt) {
        nbt.putBoolean("pvp", stateActive);
    }

    public void loadNBTData(CompoundTag nbt) {
        stateActive = nbt.getBoolean("pvp");
    }

    public void copyFrom(PlayerData source) {
        this.stateActive = source.stateActive;
    }

}
