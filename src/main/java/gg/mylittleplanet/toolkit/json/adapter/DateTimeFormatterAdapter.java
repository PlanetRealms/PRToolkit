package gg.mylittleplanet.toolkit.json.adapter;

import com.google.gson.*;

import java.lang.reflect.Type;
import java.time.format.DateTimeFormatter;

public class DateTimeFormatterAdapter implements JsonDeserializer<DateTimeFormatter> {

    @Override
    public DateTimeFormatter deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext context) throws JsonParseException {
        return DateTimeFormatter.ofPattern(jsonElement.getAsString());
    }
}