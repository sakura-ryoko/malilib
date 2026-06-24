package fi.dy.masa.malilib.util.position;

import javax.annotation.Nullable;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.PrimitiveCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.entity.Entity;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.interfaces.IRangeChangeListener;
import fi.dy.masa.malilib.util.*;
import fi.dy.masa.malilib.util.data.json.JsonUtils;

public class LayerRange
{
    public static final Codec<LayerRange> CODEC = RecordCodecBuilder.create(
            inst -> inst.group(
		            LayerMode.CODEC.fieldOf("mode").forGetter(get -> get.layerMode),
		            Direction.Axis.CODEC.fieldOf("axis").forGetter(get -> get.axis),
		            PrimitiveCodec.INT.fieldOf("layer_single").forGetter(get -> get.layerSingle),
		            PrimitiveCodec.INT.fieldOf("layer_above").forGetter(get -> get.layerAbove),
		            PrimitiveCodec.INT.fieldOf("layer_below").forGetter(get -> get.layerBelow),
		            PrimitiveCodec.INT.fieldOf("layer_range_min").forGetter(get -> get.layerRangeMin),
		            PrimitiveCodec.INT.fieldOf("layer_range_max").forGetter(get -> get.layerRangeMax),
		            PrimitiveCodec.INT.fieldOf("follow_player_offset").forGetter(get -> get.playerFollowOffset),
		            PrimitiveCodec.BOOL.fieldOf("hotkey_range_min").forGetter(get -> get.hotkeyRangeMin),
		            PrimitiveCodec.BOOL.fieldOf("hotkey_range_max").forGetter(get -> get.hotkeyRangeMax),
		            PrimitiveCodec.BOOL.fieldOf("follow_player").forGetter(get -> get.followPlayer)
            ).apply(inst, LayerRange::new)
    );
    public static final PacketCodec<@NotNull ByteBuf, @NotNull LayerRange> PACKET_CODEC = new PacketCodec<>()
    {
	    @Override
	    public void encode(@NonNull ByteBuf buf, LayerRange value)
	    {
		    LayerMode.PACKET_CODEC.encode(buf, value.layerMode);
		    PacketCodecs.STRING.encode(buf, value.axis.asString());
            PacketCodecs.INTEGER.encode(buf, value.layerSingle);
            PacketCodecs.INTEGER.encode(buf, value.layerAbove);
		    PacketCodecs.INTEGER.encode(buf, value.layerBelow);
		    PacketCodecs.INTEGER.encode(buf, value.layerRangeMin);
		    PacketCodecs.INTEGER.encode(buf, value.layerRangeMax);
            PacketCodecs.INTEGER.encode(buf, value.playerFollowOffset);
		    PacketCodecs.BOOLEAN.encode(buf, value.hotkeyRangeMin);
		    PacketCodecs.BOOLEAN.encode(buf, value.hotkeyRangeMax);
            PacketCodecs.BOOLEAN.encode(buf, value.followPlayer);
	    }

	    @Override
	    public @NonNull LayerRange decode(@NonNull ByteBuf buf)
	    {
		    return new LayerRange(
                    LayerMode.PACKET_CODEC.decode(buf),
                    Direction.Axis.fromId(PacketCodecs.STRING.decode(buf)),
                    PacketCodecs.INTEGER.decode(buf),
                    PacketCodecs.INTEGER.decode(buf),
                    PacketCodecs.INTEGER.decode(buf),
                    PacketCodecs.INTEGER.decode(buf),
                    PacketCodecs.INTEGER.decode(buf),
                    PacketCodecs.INTEGER.decode(buf),
                    PacketCodecs.BOOLEAN.decode(buf),
                    PacketCodecs.BOOLEAN.decode(buf),
                    PacketCodecs.BOOLEAN.decode(buf)
		    );
	    }
    };

    public static final LayerRange EMPTY = new LayerRange(null);
//    public static final int WORLD_VERTICAL_SIZE_MAX = 255;
//    public static final int WORLD_VERTICAL_SIZE_MIN = 0;

    protected IRangeChangeListener refresher;
    protected LayerMode layerMode = LayerMode.ALL;
    protected Direction.Axis axis = Direction.Axis.Y;
    protected int layerSingle = 0;
    protected int layerAbove = 0;
    protected int layerBelow = 0;
    protected int layerRangeMin = 0;
    protected int layerRangeMax = 0;
    protected int playerFollowOffset = 0;
    protected boolean hotkeyRangeMin;
    protected boolean hotkeyRangeMax;
    protected boolean followPlayer;

    private LayerRange(LayerMode mode, Direction.Axis axis, int single, int above, int below, int min, int max, int playerFollowOffset, boolean minRange, boolean maxRange, boolean followPlayer)
    {
        this.refresher = null;
        this.layerMode = mode;
        this.axis = axis;
        this.layerSingle = single;
        this.layerAbove = above;
        this.layerBelow = below;
        this.layerRangeMin = min;
        this.layerRangeMax = max;
        this.playerFollowOffset = playerFollowOffset;
        this.hotkeyRangeMin = minRange;
        this.hotkeyRangeMax = maxRange;
        this.followPlayer = followPlayer;
    }

    public LayerRange(IRangeChangeListener refresher)
    {
        this.refresher = refresher;
    }

    public LayerRange setRefresher(IRangeChangeListener refresher)
    {
        this.refresher = refresher;
        return this;
    }

    public LayerMode getLayerMode()
    {
        return this.layerMode;
    }

    public Direction.Axis getAxis()
    {
        return this.axis;
    }

    public boolean shouldFollowPlayer()
    {
        return this.followPlayer;
    }

    public boolean getMoveLayerRangeMin()
    {
        return this.hotkeyRangeMin;
    }

    public boolean getMoveLayerRangeMax()
    {
        return this.hotkeyRangeMax;
    }

    public void toggleHotkeyMoveRangeMin()
    {
        this.hotkeyRangeMin = ! this.hotkeyRangeMin;
    }

    public void toggleHotkeyMoveRangeMax()
    {
        this.hotkeyRangeMax = ! this.hotkeyRangeMax;
    }

    public void toggleShouldFollowPlayer()
    {
        this.followPlayer = ! this.followPlayer;
    }

    public int getPlayerFollowOffset()
    {
        return this.playerFollowOffset;
    }

    public int getLayerSingle()
    {
        return this.layerSingle;
    }

    public int getLayerAbove()
    {
        return this.layerAbove;
    }

    public int getLayerBelow()
    {
        return this.layerBelow;
    }

    public int getLayerRangeMin()
    {
        return this.layerRangeMin;
    }

    public int getLayerRangeMax()
    {
        return this.layerRangeMax;
    }

    public int getMinLayerBoundary()
    {
	    return switch (this.layerMode)
	    {
		    case ALL, ALL_BELOW -> -30000000;
		    case SINGLE_LAYER -> this.layerSingle;
		    case ALL_ABOVE -> this.layerAbove;
		    case LAYER_RANGE -> this.layerRangeMin;
	    };
    }

    public int getMaxLayerBoundary()
    {
	    return switch (this.layerMode)
	    {
		    case ALL, ALL_ABOVE -> 30000000;
		    case SINGLE_LAYER -> this.layerSingle;
		    case ALL_BELOW -> this.layerBelow;
		    case LAYER_RANGE -> this.layerRangeMax;
	    };
    }

    public int getCurrentLayerValue(boolean isSecondValue)
    {
	    return switch (this.layerMode)
	    {
		    case SINGLE_LAYER -> this.layerSingle;
		    case ALL_ABOVE -> this.layerAbove;
		    case ALL_BELOW -> this.layerBelow;
		    case LAYER_RANGE -> isSecondValue ? this.layerRangeMax : this.layerRangeMin;
		    default -> 0;
	    };
    }

    public void setLayerMode(LayerMode mode)
    {
        this.setLayerMode(mode, true);
    }

    public void setLayerMode(LayerMode mode, boolean printMessage)
    {
        this.layerMode = mode;

        if (this.refresher != null)
        {
            this.refresher.updateAll();
        }

        if (printMessage)
        {
            String val = GuiBase.TXT_GREEN + mode.getDisplayName();
            InfoUtils.printActionbarMessage("malilib.message.set_layer_mode_to", val);
        }
    }

    public void setAxis(Direction.Axis axis)
    {
        this.axis = axis;

        if (this.refresher != null)
        {
            this.refresher.updateAll();
        }

        String val = GuiBase.TXT_GREEN + axis.name();
        InfoUtils.printActionbarMessage("malilib.message.set_layer_axis_to", val);
    }

    public void setPlayerFollowOffset(int offset)
    {
        this.playerFollowOffset = offset;
    }

    public void setLayerSingle(int layer)
    {
        int old = this.layerSingle;
        //layer = this.getWorldLimitsClampedValue(layer);

        if (layer != old)
        {
            this.layerSingle = layer;
            this.updateLayersBetween(old, old);
            this.updateLayersBetween(layer, layer);
        }
    }

    public void setLayerAbove(int layer)
    {
        int old = this.layerAbove;
        //layer = this.getWorldLimitsClampedValue(layer);

        if (layer != old)
        {
            this.layerAbove = layer;
            this.updateLayersBetween(old, layer);
        }
    }

    public void setLayerBelow(int layer)
    {
        int old = this.layerBelow;
        //layer = this.getWorldLimitsClampedValue(layer);

        if (layer != old)
        {
            this.layerBelow = layer;
            this.updateLayersBetween(old, layer);
        }
    }

    public boolean setLayerRangeMin(int layer)
    {
        return this.setLayerRangeMin(layer, false);
    }

    public boolean setLayerRangeMax(int layer)
    {
        return this.setLayerRangeMax(layer, false);
    }

    protected boolean setLayerRangeMin(int layer, boolean force)
    {
        int old = this.layerRangeMin;
        //layer = this.getWorldLimitsClampedValue(layer);

        if (force == false)
        {
            layer = Math.min(layer, this.layerRangeMax);
        }

        if (layer != old)
        {
            this.layerRangeMin = layer;
            this.updateLayersBetween(old, layer);
        }

        return layer != old;
    }

    protected boolean setLayerRangeMax(int layer, boolean force)
    {
        int old = this.layerRangeMax;
        //layer = this.getWorldLimitsClampedValue(layer);

        if (force == false)
        {
            layer = Math.max(layer, this.layerRangeMin);
        }

        if (layer != old)
        {
            this.layerRangeMax = layer;
            this.updateLayersBetween(old, layer);
        }

        return layer != old;
    }

    protected int getPositionFromEntity(Entity entity)
    {
	    return switch (this.axis)
	    {
		    case X -> MathUtils.floor(entity.getX());
		    case Y -> MathUtils.floor(entity.getY());
		    case Z -> MathUtils.floor(entity.getZ());
	    };
    }

    public void setToPosition(Entity entity)
    {
        if (this.layerMode == LayerMode.LAYER_RANGE)
        {
            int pos = this.getPositionFromEntity(entity);
            this.setLayerRangeMin(pos, true);
            this.setLayerRangeMax(pos, true);
        }
        else
        {
            this.setSingleBoundaryToPosition(entity);
        }
    }

    public void setSingleBoundaryToPosition(Entity entity)
    {
        int pos = this.getPositionFromEntity(entity);
        this.setSingleBoundaryToPosition(pos);
    }

    protected void setSingleBoundaryToPosition(int pos)
    {
        switch (this.layerMode)
        {
            case SINGLE_LAYER:
                this.setLayerSingle(pos);
                break;
            case ALL_ABOVE:
                this.setLayerAbove(pos);
                break;
            case ALL_BELOW:
                this.setLayerBelow(pos);
                break;
            default:
        }
    }

    public void setLayerRangeToPosition(Entity entity)
    {
        int pos = this.getPositionFromEntity(entity);
        this.setLayerRangeToPosition(pos);
    }

    public void setLayerRangeToPosition(int pos)
    {
        int oldMin = this.layerRangeMin;
        int oldMax = this.layerRangeMax;

        this.layerRangeMin = pos;
        this.layerRangeMax = pos;

        this.updateLayersBetween(oldMin, oldMax);
        this.updateLayersBetween(pos, pos);
    }

    public void followPlayerIfEnabled(Entity entity)
    {
        if (this.followPlayer)
        {
            int newPos = this.getPositionFromEntity(entity) + this.playerFollowOffset;

            if (this.layerMode == LayerMode.LAYER_RANGE)
            {
                int rangeSize = this.layerRangeMax - this.layerRangeMin;

                if (this.layerRangeIsMinClosest(entity))
                {
                    this.setLayerRangeMax(newPos + rangeSize, true);
                    this.setLayerRangeMin(newPos, true);
                }
                else
                {
                    this.setLayerRangeMin(newPos - rangeSize, true);
                    this.setLayerRangeMax(newPos, true);
                }
            }
            else
            {
                this.setSingleBoundaryToPosition(newPos);
            }
        }
    }

    protected void markAffectedLayersForRenderUpdate(IntBoundingBox limits)
    {
        int val1;
        int val2;

        switch (this.layerMode)
        {
            case ALL:
                if (this.refresher != null)
                {
                    this.refresher.updateAll();
                }
                return;
            case SINGLE_LAYER:
            {
                val1 = this.layerSingle;
                val2 = this.layerSingle;
                break;
            }
            case ALL_ABOVE:
            {
                val1 = this.layerAbove;
                val2 = limits.getMaxValueForAxis(this.axis);
                break;
            }
            case ALL_BELOW:
            {
                val1 = limits.getMinValueForAxis(this.axis);
                val2 = this.layerBelow;
                break;
            }
            case LAYER_RANGE:
            {
                val1 = this.layerRangeMin;
                val2 = this.layerRangeMax;
                break;
            }
            default:
                return;
        }

        this.updateLayersBetween(val1, val2);
    }

    protected void updateLayersBetween(int layer1, int layer2)
    {
        int layerMin = Math.min(layer1, layer2);
        int layerMax = Math.max(layer1, layer2);

        switch (this.axis)
        {
            case X:
                if (this.refresher != null)
                {
                    this.refresher.updateBetweenX(layerMin, layerMax);
                }
                break;
            case Y:
                if (this.refresher != null)
                {
                    this.refresher.updateBetweenY(layerMin, layerMax);
                }
                break;
            case Z:
                if (this.refresher != null)
                {
                    this.refresher.updateBetweenZ(layerMin, layerMax);
                }
                break;
        }
    }

    public boolean moveLayer(int amount)
    {
        String axisName = this.axis.name().toLowerCase();
        String strTo = GuiBase.TXT_GREEN + axisName + " = ";

        switch (this.layerMode)
        {
            case ALL:
                return false;
            case SINGLE_LAYER:
            {
                this.setLayerSingle(this.layerSingle + amount);
                String val = strTo + this.layerSingle;
                InfoUtils.printActionbarMessage("malilib.message.set_layer_to", val);
                break;
            }
            case ALL_ABOVE:
            {
                this.setLayerAbove(this.layerAbove + amount);
                String val = strTo + this.layerAbove;
                InfoUtils.printActionbarMessage("malilib.message.moved_min_layer_to", val);
                break;
            }
            case ALL_BELOW:
            {
                this.setLayerBelow(this.layerBelow + amount);
                String val = strTo + this.layerBelow;
                InfoUtils.printActionbarMessage("malilib.message.moved_max_layer_to", val);
                break;
            }
            case LAYER_RANGE:
            {
                Entity entity = EntityUtils.getCameraEntity();

                if (entity != null)
                {
                    boolean minBoundaryClosest = this.layerRangeIsMinClosest(entity);
                    this.moveLayerRange(amount, minBoundaryClosest);
                }

                break;
            }
            default:
        }

        return true;
    }

    protected void moveLayerRange(int amount, boolean minBoundaryClosest)
    {
        boolean moveMin = this.getMoveMin(minBoundaryClosest);
        boolean moveMax = this.getMoveMax(minBoundaryClosest);

        boolean moved = false;
        boolean force = moveMin && moveMax;

        if (moveMin)
        {
            moved |= this.setLayerRangeMin(this.layerRangeMin + amount, force);
        }

        if (moveMax)
        {
            moved |= this.setLayerRangeMax(this.layerRangeMax + amount, force);
        }

        if (moved)
        {
            String axisName = this.axis.name().toLowerCase();

            if (moveMin && moveMax)
            {
                InfoUtils.printActionbarMessage("malilib.message.moved_layer_range", String.valueOf(amount), axisName);
            }
            else
            {
                String val1;

                if (moveMin)
                {
                    val1 = StringUtils.translate("malilib.message.layer_range.range_min");
                }
                else
                {
                    val1 = StringUtils.translate("malilib.message.layer_range.range_max");
                }

                InfoUtils.printActionbarMessage("malilib.message.moved_layer_range_boundary", val1, String.valueOf(amount), axisName);
            }
        }
    }

    protected boolean getMoveMax(boolean minBoundaryClosest)
    {
        return this.hotkeyRangeMax || (minBoundaryClosest == false && this.hotkeyRangeMin == false);
    }

    protected boolean getMoveMin(boolean minBoundaryClosest)
    {
        return this.hotkeyRangeMin || (minBoundaryClosest && this.hotkeyRangeMax == false);
    }

    protected boolean layerRangeIsMinClosest(Entity entity)
    {
        double x = entity.getX();
        double y = entity.getY();
        double z = entity.getZ();
        double playerPos = this.axis == Direction.Axis.Y ? y : (this.axis == Direction.Axis.X ? x : z);
        double min = this.layerRangeMin + 0.5D;
        double max = this.layerRangeMax + 0.5D;

        return playerPos < min || (Math.abs(playerPos - min) < Math.abs(playerPos - max));
    }

    public String getCurrentLayerString()
    {
	    return switch (this.layerMode)
	    {
		    case SINGLE_LAYER -> String.valueOf(this.layerSingle);
		    case ALL_ABOVE -> String.valueOf(this.layerAbove);
		    case ALL_BELOW -> String.valueOf(this.layerBelow);
		    case LAYER_RANGE -> String.format("%d ... %s", this.layerRangeMin, this.layerRangeMax);
		    default -> "";
	    };
    }

    protected int getWorldLimitsClampedValue(int value, IntBoundingBox limits)
    {
        return MathUtils.clamp(value,
                                limits.getMinValueForAxis(this.axis),
                                limits.getMaxValueForAxis(this.axis));
    }

    public boolean isPositionWithinRange(BlockPos pos)
    {
        return this.isPositionWithinRange(pos.getX(), pos.getY(), pos.getZ());
    }

    public boolean isPositionWithinRange(long posLong)
    {
        int x = BlockPos.unpackLongX(posLong);
        int y = BlockPos.unpackLongY(posLong);
        int z = BlockPos.unpackLongZ(posLong);

        return this.isPositionWithinRange(x, y, z);
    }

    public boolean isPositionWithinRange(int x, int y, int z)
    {
	    return switch (this.layerMode)
	    {
		    case ALL -> true;
		    case SINGLE_LAYER -> this.isPositionWithinSingleLayerRange(x, y, z);
		    case ALL_ABOVE -> this.isPositionWithinAboveRange(x, y, z);
		    case ALL_BELOW -> this.isPositionWithinBelowRange(x, y, z);
		    case LAYER_RANGE -> this.isPositionWithinLayerRangeRange(x, y, z);
	    };
    }

    protected boolean isPositionWithinSingleLayerRange(int x, int y, int z)
    {
	    return switch (this.axis)
	    {
		    case X -> x == this.layerSingle;
		    case Y -> y == this.layerSingle;
		    case Z -> z == this.layerSingle;
	    };
    }

    protected boolean isPositionWithinAboveRange(int x, int y, int z)
    {
	    return switch (this.axis)
	    {
		    case X -> x >= this.layerAbove;
		    case Y -> y >= this.layerAbove;
		    case Z -> z >= this.layerAbove;
	    };
    }

    protected boolean isPositionWithinBelowRange(int x, int y, int z)
    {
	    return switch (this.axis)
	    {
		    case X -> x <= this.layerBelow;
		    case Y -> y <= this.layerBelow;
		    case Z -> z <= this.layerBelow;
	    };
    }

    protected boolean isPositionWithinLayerRangeRange(int x, int y, int z)
    {
	    return switch (this.axis)
	    {
		    case X -> x >= this.layerRangeMin && x <= this.layerRangeMax;
		    case Y -> y >= this.layerRangeMin && y <= this.layerRangeMax;
		    case Z -> z >= this.layerRangeMin && z <= this.layerRangeMax;
	    };
    }

    public boolean isPositionAtRenderEdgeOnSide(BlockPos pos, Direction side)
    {
	    return switch (this.axis)
	    {
		    case X ->
				    (side == Direction.WEST && pos.getX() == this.getMinLayerBoundary()) || (side == Direction.EAST && pos.getX() == this.getMaxLayerBoundary());
		    case Y ->
				    (side == Direction.DOWN && pos.getY() == this.getMinLayerBoundary()) || (side == Direction.UP && pos.getY() == this.getMaxLayerBoundary());
		    case Z ->
				    (side == Direction.NORTH && pos.getZ() == this.getMinLayerBoundary()) || (side == Direction.SOUTH && pos.getZ() == this.getMaxLayerBoundary());
	    };
    }

    public boolean intersects(ChunkSectionPos pos)
    {
        switch (this.axis)
        {
            case X:
            {
                final int xMin = (pos.getX() << 4);
                final int xMax = (pos.getX() << 4) + 15;
                return (xMax < this.getMinLayerBoundary() || xMin > this.getMaxLayerBoundary()) == false;
            }
            case Y:
            {
                final int yMin = (pos.getY() << 4);
                final int yMax = (pos.getY() << 4) + 15;
                return (yMax < this.getMinLayerBoundary() || yMin > this.getMaxLayerBoundary()) == false;
            }
            case Z:
            {
                final int zMin = (pos.getZ() << 4);
                final int zMax = (pos.getZ() << 4) + 15;
                return (zMax < this.getMinLayerBoundary() || zMin > this.getMaxLayerBoundary()) == false;
            }
            default:
                return false;
        }
    }

    public boolean intersects(IntBoundingBox box)
    {
        return this.intersectsBox(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ());
    }

    public boolean intersectsBox(BlockPos pos1, BlockPos pos2)
    {
        BlockPos posMin = PositionUtils.getMinCorner(pos1, pos2);
        BlockPos posMax = PositionUtils.getMaxCorner(pos1, pos2);
        return this.intersectsBox(posMin.getX(), posMin.getY(), posMin.getZ(), posMax.getX(), posMax.getY(), posMax.getZ());
    }

    public boolean intersectsBox(int minX, int minY, int minZ, int maxX, int maxY, int maxZ)
    {
        switch (this.axis)
        {
            case X: return (maxX < this.getMinLayerBoundary() || minX > this.getMaxLayerBoundary()) == false;
            case Y: return (maxY < this.getMinLayerBoundary() || minY > this.getMaxLayerBoundary()) == false;
            case Z: return (maxZ < this.getMinLayerBoundary() || minZ > this.getMaxLayerBoundary()) == false;
        }

        return false;
    }

    public int getClampedValue(int value, Direction.Axis axis)
    {
        if (this.axis == axis)
        {
            return MathUtils.clamp(value, this.getMinLayerBoundary(), this.getMaxLayerBoundary());
        }

        //return MathHelper.clamp(value, limits.getMinValueForAxis(axis), limits.getMaxValueForAxis(axis));
        return value;
    }

    /**
     * Clamps the given box to the layer range bounds.
     * @param box -
     * @return the clamped box, or null, if the range does not intersect the original box
     */
    @Nullable
    public IntBoundingBox getClampedBox(IntBoundingBox box)
    {
        return this.getClampedArea(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ());
    }

    /**
     * Clamps the given box to the layer range bounds.
     * @return the clamped box, or null, if the range does not intersect the original box
     */
    @Nullable
    public IntBoundingBox getClampedArea(BlockPos posMin, BlockPos posMax)
    {
        return this.getClampedArea(posMin.getX(), posMin.getY(), posMin.getZ(),
                                   posMax.getX(), posMax.getY(), posMax.getZ());
    }

    /**
     * Clamps the given box to the layer range bounds.
     * @return the clamped box, or null, if the range does not intersect the original box
     */
    @Nullable
    public IntBoundingBox getClampedArea(int minX, int minY, int minZ, int maxX, int maxY, int maxZ)
    {
        if (this.intersectsBox(minX, minY, minZ, maxX, maxY, maxZ) == false)
        {
            return null;
        }

        switch (this.axis)
        {
            case X:
            {
                final int clampedMinX = Math.max(minX, this.getMinLayerBoundary());
                final int clampedMaxX = Math.min(maxX, this.getMaxLayerBoundary());
                return IntBoundingBox.createProper(clampedMinX, minY, minZ, clampedMaxX, maxY, maxZ);
            }
            case Y:
            {
                final int clampedMinY = Math.max(minY, this.getMinLayerBoundary());
                final int clampedMaxY = Math.min(maxY, this.getMaxLayerBoundary());
                return IntBoundingBox.createProper(minX, clampedMinY, minZ, maxX, clampedMaxY, maxZ);
            }
            case Z:
            {
                final int clampedMinZ = Math.max(minZ, this.getMinLayerBoundary());
                final int clampedMaxZ = Math.min(maxZ, this.getMaxLayerBoundary());
                return IntBoundingBox.createProper(minX, minY, clampedMinZ, maxX, maxY, clampedMaxZ);
            }
            default:
                return null;
        }
    }

    @Nullable
    public IntBoundingBox getClampedRenderBoundingBox(IntBoundingBox box)
    {
        if (this.intersects(box) == false)
        {
            return null;
        }

        switch (this.axis)
        {
            case X:
            {
                final int xMin = Math.max(box.minX(), this.getMinLayerBoundary());
                final int xMax = Math.min(box.maxX(), this.getMaxLayerBoundary());
                return IntBoundingBox.createProper(xMin, box.minY(), box.minZ(), xMax, box.maxY(), box.maxZ());
            }
            case Y:
            {
                final int yMin = Math.max(box.minY(), this.getMinLayerBoundary());
                final int yMax = Math.min(box.maxY(), this.getMaxLayerBoundary());
                return IntBoundingBox.createProper(box.minX(), yMin, box.minZ(), box.maxX(), yMax, box.maxZ());
            }
            case Z:
            {
                final int zMin = Math.max(box.minZ(), this.getMinLayerBoundary());
                final int zMax = Math.min(box.maxZ(), this.getMaxLayerBoundary());
                return IntBoundingBox.createProper(box.minX(), box.minY(), zMin, box.maxX(), box.maxY(), zMax);
            }
            default:
                return null;
        }
    }

    /**
     * Returns a box clamped by the world bounds and this LayerRange,
     * which is expanded by the expandAmount (if possible) in both
     * directions on the axis that this LayerRange is set to.
     */
    public IntBoundingBox getExpandedBox(World world, int expandAmount)
    {
        int worldMinH = -30000000;
        int worldMaxH =  30000000;
        int worldMinY = world != null ? world.getBottomY() : WorldUtils.DEFAULT_MIN_WORLD_HEIGHT;
        int worldMaxY = world != null ? world.getTopYInclusive() : WorldUtils.DEFAULT_MAX_WORLD_HEIGHT;
        int minX = worldMinH;
        int minY = worldMinY;
        int minZ = worldMinH;
        int maxX = worldMaxH;
        int maxY = worldMaxY;
        int maxZ = worldMaxH;

        switch (this.axis)
        {
            case X:
                minX = Math.max(minX, this.getMinLayerBoundary() - expandAmount);
                maxX = Math.min(maxX, this.getMaxLayerBoundary() + expandAmount);
                break;

            case Y:
                minY = Math.max(minY, this.getMinLayerBoundary() - expandAmount);
                maxY = Math.min(maxY, this.getMaxLayerBoundary() + expandAmount);
                break;

            case Z:
                minZ = Math.max(minZ, this.getMinLayerBoundary() - expandAmount);
                maxZ = Math.min(maxZ, this.getMaxLayerBoundary() + expandAmount);
                break;
        }

        return IntBoundingBox.createProper(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public LayerRange copy()
    {
        LayerRange newRange = new LayerRange(this.refresher);

        newRange.layerMode = this.layerMode;
        newRange.axis = this.axis;
        newRange.layerSingle = this.layerSingle;
        newRange.layerAbove = this.layerAbove;
        newRange.layerBelow = this.layerBelow;
        newRange.layerRangeMin = this.layerRangeMin;
        newRange.layerRangeMax = this.layerRangeMax;
        newRange.hotkeyRangeMin = this.hotkeyRangeMin;
        newRange.hotkeyRangeMax = this.hotkeyRangeMax;

        return newRange;
    }

    public boolean isEmpty()
    {
        return this.equals(EMPTY);
    }

    public JsonObject toJson()
    {
        JsonObject obj = new JsonObject();

        if (!this.isEmpty())
        {
            obj.add("mode", new JsonPrimitive(this.layerMode.name()));
            obj.add("axis", new JsonPrimitive(this.axis.getId()));
            obj.add("follow_player", new JsonPrimitive(this.followPlayer));
            obj.add("layer_single", new JsonPrimitive(this.layerSingle));
            obj.add("layer_above", new JsonPrimitive(this.layerAbove));
            obj.add("layer_below", new JsonPrimitive(this.layerBelow));
            obj.add("layer_range_min", new JsonPrimitive(this.layerRangeMin));
            obj.add("layer_range_max", new JsonPrimitive(this.layerRangeMax));
            obj.add("player_follow_offset", new JsonPrimitive(this.playerFollowOffset));
            obj.add("hotkey_range_min", new JsonPrimitive(this.hotkeyRangeMin));
            obj.add("hotkey_range_max", new JsonPrimitive(this.hotkeyRangeMax));
        }

        return obj;
    }

    public void fromJson(JsonObject obj)
    {
        this.layerMode = LayerMode.fromStringStatic(JsonUtils.getStringOrDefault(obj, "mode", LayerMode.ALL.getStringValue()));
        final String axis = JsonUtils.getStringOrDefault(obj, "axis", "y");
        this.axis = Direction.Axis.fromId(axis != null ? axis.toLowerCase() : "y");
        if (this.axis == null) { this.axis = Direction.Axis.Y; }

        this.followPlayer = JsonUtils.getBooleanOrDefault(obj, "follow_player", false);
        this.layerSingle = JsonUtils.getIntegerOrDefault(obj, "layer_single", 0);
        this.layerAbove = JsonUtils.getIntegerOrDefault(obj, "layer_above", 0);
        this.layerBelow = JsonUtils.getIntegerOrDefault(obj, "layer_below", 0);
        this.layerRangeMin = JsonUtils.getIntegerOrDefault(obj, "layer_range_min", 0);
        this.layerRangeMax = JsonUtils.getIntegerOrDefault(obj, "layer_range_max", 0);
        this.playerFollowOffset = JsonUtils.getIntegerOrDefault(obj, "player_follow_offset", 0);
        this.hotkeyRangeMin = JsonUtils.getBooleanOrDefault(obj, "hotkey_range_min", false);
        this.hotkeyRangeMax = JsonUtils.getBooleanOrDefault(obj, "hotkey_range_max", false);
    }

    public static LayerRange createFromJson(JsonObject obj, IRangeChangeListener refresher)
    {
        LayerRange range = new LayerRange(refresher);
        range.fromJson(obj);
        return range;
    }

    @Override
    public String toString()
    {
        return "LayerRange{"
                + "layerMode=" + this.layerMode.getStringValue()
                + ", axis=" + this.axis.getId()
                + ", followPlayer=" + this.followPlayer
                + ", layerSingle=" + this.layerSingle
                + ", layerAbove=" + this.layerAbove
                + ", layerBelow=" + this.layerBelow
                + ", layerRangeMin=" + this.layerRangeMin
                + ", layerRangeMax=" + this.layerRangeMax
                + ", hotkeyRangeMin=" + this.hotkeyRangeMin
                + ", hotkeyRangeMax=" + this.hotkeyRangeMax
                + ", playerFollowOffset=" + this.playerFollowOffset
                + ", hotkeyRangeMin=" + this.hotkeyRangeMin
                + ", hotkeyRangeMax=" + this.hotkeyRangeMax
                + '}';
    }

    @Override
    public boolean equals(Object o)
    {
        if (this == o) { return true; }
        if (o == null || getClass() != o.getClass()) { return false; }
        LayerRange that = (LayerRange) o;

        if (this.layerMode != that.layerMode) { return false; }
        if (this.axis != that.axis) { return false; }
        if (this.followPlayer != that.followPlayer) { return false; }
        if (this.layerSingle != that.layerSingle) { return false; }
        if (this.layerAbove != that.layerAbove) { return false; }
        if (this.layerBelow != that.layerBelow) { return false; }
        if (this.layerRangeMin != that.layerRangeMin) { return false; }
        if (this.layerRangeMax != that.layerRangeMax) { return false; }
        if (this.hotkeyRangeMin != that.hotkeyRangeMin) { return false; }
        if (this.hotkeyRangeMax != that.hotkeyRangeMax) { return false; }

        return this.playerFollowOffset == that.playerFollowOffset;
    }

    @Override
    public int hashCode()
    {
        int result = this.layerMode != null ? this.layerMode.hashCode() : 0;

        result = 31 * result + (this.axis != null ? this.axis.hashCode() : 0);
        result = 31 * result + Boolean.hashCode(this.followPlayer);
        result = 31 * result + this.layerSingle;
        result = 31 * result + this.layerAbove;
        result = 31 * result + this.layerBelow;
        result = 31 * result + this.layerRangeMin;
        result = 31 * result + this.layerRangeMax;
        result = 31 * result + Boolean.hashCode(this.hotkeyRangeMin);
        result = 31 * result + Boolean.hashCode(this.hotkeyRangeMax);
        result = 31 * result + this.playerFollowOffset;

        return result;
    }
}
