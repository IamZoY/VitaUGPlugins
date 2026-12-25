package com.tonic.ugagility;

import net.runelite.api.coords.WorldArea;
import net.runelite.api.coords.WorldPoint;

final class ObstacleStep
{
	final int[] ids;
	final WorldArea area;

	ObstacleStep(int[] ids, WorldArea area)
	{
		this.ids = ids;
		this.area = area;
	}

	boolean contains(WorldPoint point)
	{
		return area.contains(point);
	}

	static ObstacleStep box(int id, int x1, int y1, int x2, int y2, int plane)
	{
		return box(new int[]{id}, x1, y1, x2, y2, plane);
	}

	static ObstacleStep box(int[] ids, int x1, int y1, int x2, int y2, int plane)
	{
		int minX = Math.min(x1, x2);
		int minY = Math.min(y1, y2);
		return new ObstacleStep(ids, new WorldArea(minX, minY, Math.abs(x2 - x1) + 1, Math.abs(y2 - y1) + 1, plane));
	}
}
