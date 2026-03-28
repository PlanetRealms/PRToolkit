package gg.mylittleplanet.toolkit.pdc.data;

import com.google.gson.Gson;
import lombok.RequiredArgsConstructor;
import org.bukkit.persistence.PersistentDataAdapterContext;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
public class GsonDataType<T> implements PersistentDataType<String, T> {
    private final Class<T> complexType;
    private final Gson gson;

    @Override
    public @NotNull Class<String> getPrimitiveType() {
        return String.class;
    }

    @Override
    public @NotNull Class<T> getComplexType() {
        return this.complexType;
    }

    @Override
    public @NotNull String toPrimitive(@NotNull T complex, @NotNull PersistentDataAdapterContext context) {
        return this.gson.toJson(complex, this.complexType);
    }

    @Override
    public @NotNull T fromPrimitive(@NotNull String primitive, @NotNull PersistentDataAdapterContext context) {
        return this.gson.fromJson(primitive, this.complexType);
    }
}