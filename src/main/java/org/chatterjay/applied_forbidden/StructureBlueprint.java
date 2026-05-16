package org.chatterjay.applied_forbidden;

import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * A structure blueprint defining block positions relative to an anchor.
 * Format matches building gadget-style blueprints:
 * - offsetStart / offsetEnd: bounding box relative to anchor
 * - palette: list of block IDs (index 0 = air, skipped during placement)
 * - blocks: flat array indexed by (x - minX) + (z - minZ) * widthX + (y - minY) * widthX * depthZ
 * - trigger: which blocks right-click starts the build
 * - anchor: [x,y,z] coordinate of the block that maps to the clicked position, or null to center
 */
public record StructureBlueprint(
        String name,
        int[] offsetStart,
        int[] offsetEnd,
        List<String> palette,
        int[] blocks,
        List<String> trigger,
        @Nullable int[] anchor
) {
    public int getMinX() { return Math.min(offsetStart[0], offsetEnd[0]); }
    public int getMinY() { return Math.min(offsetStart[1], offsetEnd[1]); }
    public int getMinZ() { return Math.min(offsetStart[2], offsetEnd[2]); }
    public int getMaxX() { return Math.max(offsetStart[0], offsetEnd[0]); }
    public int getMaxY() { return Math.max(offsetStart[1], offsetEnd[1]); }
    public int getMaxZ() { return Math.max(offsetStart[2], offsetEnd[2]); }
    public int getWidthX() { return getMaxX() - getMinX() + 1; }
    public int getHeightY() { return getMaxY() - getMinY() + 1; }
    public int getDepthZ() { return getMaxZ() - getMinZ() + 1; }

    public int getBlockIndex(int x, int y, int z) {
        return (x - getMinX()) + (z - getMinZ()) * getWidthX() + (y - getMinY()) * getWidthX() * getDepthZ();
    }

    public int getBlockAt(int x, int y, int z) {
        return blocks[getBlockIndex(x, y, z)];
    }

    /**
     * Iterates all non-air positions in the bounding box.
     */
    public Iterable<PlacedBlock> getNonAirBlocks() {
        List<PlacedBlock> result = new java.util.ArrayList<>();
        for (int y = getMinY(); y <= getMaxY(); y++) {
            for (int z = getMinZ(); z <= getMaxZ(); z++) {
                for (int x = getMinX(); x <= getMaxX(); x++) {
                    int paletteIndex = getBlockAt(x, y, z);
                    if (paletteIndex <= 0) continue; // skip air
                    String blockId = palette.get(paletteIndex);
                    result.add(new PlacedBlock(x, y, z, blockId));
                }
            }
        }
        return result;
    }

    /**
     * Returns the anchor position for the given clicked block.
     * If a custom anchor offset is defined, the clicked position maps to that
     * blueprint coordinate. Otherwise the blueprint is centered on the click.
     */
    public BlockPos centerAnchor(BlockPos clickedPos) {
        int ax, ay, az;
        if (anchor != null) {
            ax = anchor[0];
            ay = anchor[1];
            az = anchor[2];
        } else {
            ax = (getMinX() + getMaxX()) / 2;
            ay = (getMinY() + getMaxY()) / 2;
            az = (getMinZ() + getMaxZ()) / 2;
        }
        return clickedPos.offset(-ax, -ay, -az);
    }

    public record PlacedBlock(int offsetX, int offsetY, int offsetZ, String blockId) {
        public BlockPos worldPos(BlockPos anchor) {
            return anchor.offset(offsetX, offsetY, offsetZ);
        }
    }
}
