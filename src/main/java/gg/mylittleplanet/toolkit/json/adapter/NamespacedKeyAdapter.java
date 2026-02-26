package gg.mylittleplanet.toolkit.json.adapter;

import com.google.gson.*;
import org.bukkit.NamespacedKey;

import java.lang.reflect.Type;

public class NamespacedKeyAdapter implements JsonSerializer<NamespacedKey>, JsonDeserializer<NamespacedKey> {

    @Override
    public JsonElement serialize(NamespacedKey key, Type type, JsonSerializationContext jsonSerializationContext) {
        return new JsonPrimitive(key.toString());
    }

    @Override
    public NamespacedKey deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) {
        return NamespacedKey.fromString(jsonElement.getAsString().toLowerCase());
    }
}