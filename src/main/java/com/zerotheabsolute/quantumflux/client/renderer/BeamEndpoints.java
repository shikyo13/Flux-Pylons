package com.zerotheabsolute.quantumflux.client.renderer;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3f;

/** Resolves link endpoints on the receiving block's outline, including thin or inset machines. */
public final class BeamEndpoints {
    private record Entry(BlockPos pos, BlockState state, long refreshAt, Vector3f endpoint) {}

    private Entry[] entries = new Entry[0];

    private static final Vector3f CORE = new Vector3f(0.5f, 1.62f, 0.5f);

    public Vec3 particlePoint(Level level, BlockPos source, BlockPos target, int slot, int count, long tick, double speed) {
        Vector3f end = resolve(level, source, target, CORE, slot, count);
        double x = end.x - CORE.x, y = end.y - CORE.y, z = end.z - CORE.z;
        double length = Math.sqrt(x * x + y * y + z * z);
        // Allow at least six samples even on a short, fast link. Otherwise a
        // repeating tick interval can put every particle at the same point.
        double duration = Math.max(12.0, length / speed);
        double f = (tick % duration) / duration;
        return new Vec3(source.getX() + (double) CORE.x + f * x, source.getY() + (double) CORE.y + f * y,
                source.getZ() + (double) CORE.z + f * z);
    }

    Vector3f resolve(Level level, BlockPos source, BlockPos target, Vector3f start, int slot, int count) {
        if (entries.length != count) entries = new Entry[count];
        Entry old = entries[slot];
        BlockState state = level.getBlockState(target);
        long now = level.getGameTime();
        if (old != null && state == old.state && target.equals(old.pos) && now < old.refreshAt) {
            return old.endpoint;
        }

        // The same state can acquire a different outline when a neighboring block changes.
        VoxelShape outline = state.getShape(level, target);
        Vector3f end = endpoint(outline, source, target, start);
        entries[slot] = new Entry(target, state, now + 8 + (target.hashCode() & 3), end);
        return end;
    }

    private static Vector3f endpoint(VoxelShape outline, BlockPos source, BlockPos target, Vector3f start) {
        Vec3 origin = new Vec3(source.getX() + (double) start.x(), source.getY() + (double) start.y(),
                source.getZ() + (double) start.z());
        if (outline.isEmpty()) outline = Shapes.block();
        Vec3 center = outline.bounds().getCenter().add(target.getX(), target.getY(), target.getZ());
        var hit = outline.clip(origin, center, target);
        if (hit == null) {
            // Hollow receivers may have no solid part on the center line.
            double largest = 0.0;
            for (AABB box : outline.toAabbs()) {
                double volume = box.getXsize() * box.getYsize() * box.getZsize();
                if (volume <= largest) continue;
                largest = volume;
                center = box.getCenter().add(target.getX(), target.getY(), target.getZ());
            }
            hit = outline.clip(origin, center, target);
        }

        Vec3 point = hit == null ? center : hit.getLocation();
        return new Vector3f((float) (point.x - source.getX()), (float) (point.y - source.getY()),
                (float) (point.z - source.getZ()));
    }
}
