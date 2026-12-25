package com.tonic.vitablackjack;

import net.runelite.api.coords.WorldArea;
import net.runelite.api.coords.WorldPoint;

/** Pollnivneach blackjack rooms from the Illumine helper: the curtain and the climb-out. */
final class BlackjackHouse
{
	static final int CLOSED_CURTAIN = 1533;
	static final int OPEN_CURTAIN = 1534;
	static final int THUG_STAIRS = 6242;
	static final int BANDIT_LADDER = 6261;
	static final WorldPoint THUG_ESCAPE = new WorldPoint(3353, 2960, 0);
	static final WorldPoint BANDIT_ESCAPE = new WorldPoint(3369, 2991, 0);
	static final WorldPoint BAR = new WorldPoint(3360, 2956, 0);

	private static final Room[] ROOMS = {
		room(3347, 2952, 3352, 2957, 3350, 2957),
		room(3339, 2952, 3345, 2957, 3345, 2955),
		room(3362, 3000, 3366, 3004, 3364, 2999),
		room(3355, 3000, 3360, 3005, 3358, 2999),
		room(3356, 2990, 3361, 2996, 3361, 2993)
	};

	final WorldArea area;
	final WorldPoint curtain;

	private BlackjackHouse(WorldArea area, WorldPoint curtain)
	{
		this.area = area;
		this.curtain = curtain;
	}

	static BlackjackHouse roomAt(WorldPoint point)
	{
		if (point == null)
		{
			return null;
		}
		for (Room room : ROOMS)
		{
			if (room.area.contains(point))
			{
				return room.house;
			}
		}
		return null;
	}

	private static Room room(int x1, int y1, int x2, int y2, int curtainX, int curtainY)
	{
		int minX = Math.min(x1, x2);
		int minY = Math.min(y1, y2);
		WorldArea area = new WorldArea(minX, minY, Math.abs(x2 - x1) + 1, Math.abs(y2 - y1) + 1, 0);
		WorldPoint curtain = new WorldPoint(curtainX, curtainY, 0);
		return new Room(area, new BlackjackHouse(area, curtain));
	}

	private static final class Room
	{
		final WorldArea area;
		final BlackjackHouse house;

		Room(WorldArea area, BlackjackHouse house)
		{
			this.area = area;
			this.house = house;
		}
	}
}
