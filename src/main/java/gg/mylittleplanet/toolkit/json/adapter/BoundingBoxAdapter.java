package gg.mylittleplanet.toolkit.json.adapter;

import com.google.gson.*;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;

import java.lang.reflect.Type;

public class BoundingBoxAdapter implements JsonSerializer<BoundingBox>, JsonDeserializer<BoundingBox> {

    @Override
    public JsonElement serialize(BoundingBox box, Type type, JsonSerializationContext context) {
        JsonObject jsonObject = new JsonObject();

        JsonObject min = jsonObject.getAsJsonObject("min");
        min.addProperty("x", box.getMinX());
        min.addProperty("y", box.getMinY());
        min.addProperty("z", box.getMinZ());

        JsonObject max = jsonObject.getAsJsonObject("max");
        max.addProperty("x", box.getMaxX());
        max.addProperty("y", box.getMaxY());
        max.addProperty("z", box.getMaxZ());
        return jsonObject;
    }

    @Override
    public BoundingBox deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext context) {
        JsonObject jsonObject = jsonElement.getAsJsonObject();
        JsonObject min = jsonObject.getAsJsonObject("min");
        JsonObject max = jsonObject.getAsJsonObject("max");
        Vector minVector = new Vector(
                min.get("x").getAsDouble(),
                min.get("y").getAsDouble(),
                min.get("z").getAsDouble()
        );
        Vector maxVector = new Vector(
                max.get("x").getAsDouble(),
                max.get("y").getAsDouble(),
                max.get("z").getAsDouble()
        );
        return new BoundingBox(
                minVector.getX(), minVector.getY(), minVector.getZ(),
                maxVector.getX(), maxVector.getY(), maxVector.getZ()
        );
    }
}