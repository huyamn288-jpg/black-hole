package com.example;

import java.util.ArrayList;
import java.util.List;

import com.mojang.math.Transformation;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import org.joml.Quaternionf;
import org.joml.Vector3f;

// Builds a solid-looking black sphere from small cubes (one display entity per cube).
// Only the outer shell is built (about one cube thick), which looks solid from outside
// and keeps the number of entities low. Centered on the ground spot: half under, half above.
public final class SphereBuilder {

	private SphereBuilder() {}

	public static List<Display.ItemDisplay> spawn(ServerLevel level, Vec3 center, int radius) {
		List<Display.ItemDisplay> pieces = new ArrayList<>();
		double outer2 = radius * radius;
		double inner2 = (radius - 1.0) * (radius - 1.0);

		for (int dx = -radius; dx <= radius; dx++) {
			for (int dy = -radius; dy <= radius; dy++) {
				for (int dz = -radius; dz <= radius; dz++) {
					double d2 = dx * dx + dy * dy + dz * dz;
					if (d2 > outer2 || d2 < inner2) continue;

					Display.ItemDisplay d = new Display.ItemDisplay(displayType("item_display"), level);
					d.setItemStack(new ItemStack(ExampleMod.BLACK_VOXEL));
					d.setBillboardConstraints(Display.BillboardConstraints.FIXED);
					d.setPos(center.x + dx, center.y + dy, center.z + dz);
					d.setTransformation(new Transformation(
							new Vector3f(-0.5f, -0.5f, -0.5f),
							new Quaternionf(),
							new Vector3f(1f, 1f, 1f),
							new Quaternionf()));
					level.addFreshEntity(d);
					pieces.add(d);
				}
			}
		}
		return pieces;
	}

	@SuppressWarnings("unchecked")
	private static <T extends Display> EntityType<T> displayType(String name) {
		return (EntityType<T>) BuiltInRegistries.ENTITY_TYPE.getValue(
				Identifier.fromNamespaceAndPath("minecraft", name));
	}
}
