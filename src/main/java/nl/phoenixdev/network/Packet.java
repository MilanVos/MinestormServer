package nl.phoenixdev.network;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

public class Packet {

    private static final Gson GSON = new Gson();

    private final PacketType type;
    private final JsonObject data;

    public Packet(PacketType type) {
        this.type = type;
        this.data = new JsonObject();
    }

    public Packet(PacketType type, JsonObject data) {
        this.type = type;
        this.data = data;
    }

    public PacketType getType() {
        return type;
    }

    public JsonObject getData() {
        return data;
    }

    public void set(String key, String value) {
        data.addProperty(key, value);
    }

    public void set(String key, int value) {
        data.addProperty(key, value);
    }

    public void set(String key, double value) {
        data.addProperty(key, value);
    }

    public void set(String key, boolean value) {
        data.addProperty(key, value);
    }

    public String getString(String key) {
        return data.has(key) ? data.get(key).getAsString() : null;
    }

    public int getInt(String key) {
        return data.has(key) ? data.get(key).getAsInt() : 0;
    }

    public double getDouble(String key) {
        return data.has(key) ? data.get(key).getAsDouble() : 0.0;
    }

    public boolean getBoolean(String key) {
        return data.has(key) && data.get(key).getAsBoolean();
    }

    public String toJson() {
        JsonObject wrapper = new JsonObject();
        wrapper.addProperty("type", type.name());
        wrapper.add("data", data);
        return GSON.toJson(wrapper);
    }

    public static Packet fromJson(String json) {
        JsonObject wrapper = GSON.fromJson(json, JsonObject.class);
        PacketType type = PacketType.valueOf(wrapper.get("type").getAsString());
        JsonObject data = wrapper.has("data") ? wrapper.getAsJsonObject("data") : new JsonObject();
        return new Packet(type, data);
    }
}
