package gg.mylittleplanet.toolkit.json.adapter;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.gui.animation.GuiAnimationFrame;

import java.lang.reflect.Type;
import java.util.LinkedHashMap;
import java.util.Map;

public class GuiAnimationFrameAdapter implements JsonDeserializer<GuiAnimationFrame> {

    private static final Type ITEMS_MAP_TYPE = new TypeToken<LinkedHashMap<Character, ConfigItemBuilder>>() {
    }.getType();

    @Override
    public GuiAnimationFrame deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext ctx) throws JsonParseException {

        final JsonObject obj = jsonElement.getAsJsonObject();

        final String layout = obj.get("layout").getAsString();
        final Map<Character, ConfigItemBuilder> items = ctx.deserialize(obj.get("items"), ITEMS_MAP_TYPE);

        return new GuiAnimationFrame(layout, items);
    }
}