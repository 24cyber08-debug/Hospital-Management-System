package com.hospital.model;

public class Room {
    private int id;
    private int wardId;

    public Room() {}

    public Room(int id, int wardId) {
        this.id = id;
        this.wardId = wardId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getWardId() { return wardId; }
    public void setWardId(int wardId) { this.wardId = wardId; }

    @Override
    public String toString() {
        return "Room [id=" + id + ", wardId=" + wardId + "]";
    }
}
