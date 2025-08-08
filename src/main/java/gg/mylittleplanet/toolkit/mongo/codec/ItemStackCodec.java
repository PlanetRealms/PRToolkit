package gg.mylittleplanet.toolkit.mongo.codec;

import gg.mylittleplanet.toolkit.utils.ItemStackUtils;
import org.bson.BsonReader;
import org.bson.BsonWriter;
import org.bson.codecs.Codec;
import org.bson.codecs.DecoderContext;
import org.bson.codecs.EncoderContext;
import org.bukkit.inventory.ItemStack;

public class ItemStackCodec implements Codec<ItemStack> {

    @Override
    public void encode(BsonWriter writer, ItemStack value, EncoderContext encoderContext) {
        writer.writeString(ItemStackUtils.toNBTString(value));
    }

    @Override
    public ItemStack decode(BsonReader reader, DecoderContext decoderContext) {
        String nbtString = reader.readString();
        return ItemStackUtils.fromNBTString(nbtString);
    }

    @Override
    public Class<ItemStack> getEncoderClass() {
        return ItemStack.class;
    }
}