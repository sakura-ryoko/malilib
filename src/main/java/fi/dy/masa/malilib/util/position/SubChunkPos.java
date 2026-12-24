package fi.dy.masa.malilib.util.position;

import java.util.Comparator;
import javax.annotation.Nullable;
import com.google.gson.JsonArray;
import com.google.gson.JsonPrimitive;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.PrimitiveCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;

public class SubChunkPos extends Vec3i
{
//    public static final Codec<SubChunkPos> BLOCK_POS_CODEC = RecordCodecBuilder.create(
//            inst -> inst.group(
//                    BlockPos.CODEC.fieldOf("pos").forGetter(BlockPos::new)
//            ).apply(inst, SubChunkPos::new)
//    );
    public static final Codec<SubChunkPos> VEC3I_CODEC = RecordCodecBuilder.create(
            inst -> inst.group(
                    PrimitiveCodec.INT.fieldOf("x").forGetter(Vec3i::getX),
                    PrimitiveCodec.INT.fieldOf("y").forGetter(Vec3i::getY),
                    PrimitiveCodec.INT.fieldOf("z").forGetter(Vec3i::getZ)
            ).apply(inst, SubChunkPos::new)
    );
    public static final Codec<SubChunkPos> CODEC = VEC3I_CODEC;
    public static final SubChunkPos ZERO = new SubChunkPos(0, 0, 0);

    public SubChunkPos(BlockPos pos)
    {
        this(pos.getX() >> 4, pos.getY() >> 4, pos.getZ() >> 4);
    }

    public SubChunkPos(int x, int y, int z)
    {
        super(x, y, z);
    }

    public static class DistanceComparator implements Comparator<SubChunkPos>
    {
        private final SubChunkPos referencePosition;

        public DistanceComparator(SubChunkPos referencePosition)
        {
            this.referencePosition = referencePosition;
        }

        @Override
        public int compare(SubChunkPos pos1, SubChunkPos pos2)
        {
            int x = this.referencePosition.getX();
            int y = this.referencePosition.getY();
            int z = this.referencePosition.getZ();

            double dist1 = pos1.distToLowCornerSqr(x, y, z);
            double dist2 = pos2.distToLowCornerSqr(x, y, z);

            return Double.compare(dist1, dist2);
        }
    }

    public boolean isEmpty()
    {
        return this.equals(ZERO);
    }

    public JsonArray toJson()
    {
        JsonArray arr = new JsonArray();

        if (!this.isEmpty())
        {
            arr.add(new JsonPrimitive(this.getX()));
            arr.add(new JsonPrimitive(this.getY()));
            arr.add(new JsonPrimitive(this.getZ()));
        }

        return arr;
    }

    @Nullable
    public static SubChunkPos fromJson(JsonArray arr)
    {
        if (arr != null && arr.size() == 3)
        {
            final int x = arr.get(0).getAsInt();
            final int y = arr.get(1).getAsInt();
            final int z = arr.get(2).getAsInt();

            return new SubChunkPos(x, y, z);
        }

        return null;
    }

    public static SubChunkPos fromJsonOrEmpty(JsonArray arr)
    {
        SubChunkPos result = fromJson(arr);

        if (result != null)
        {
            return result;
        }

        return ZERO;
    }
}
