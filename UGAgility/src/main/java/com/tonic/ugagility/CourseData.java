package com.tonic.ugagility;

import java.util.Arrays;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.ObjectID;

/**
 * Rooftop and lap courses. Areas come from the standing tiles used by the chaos agility plugin.
 * Courses without areas are clicked by nearest obstacle id while you are in the region.
 */
enum CourseData
{
	GNOME("Gnome Stronghold", new int[]{9781}, new ObstacleStep[]{
		ObstacleStep.box(ObjectID.GNOME_LOG_BALANCE1, 2470, 3435, 2489, 3447, 0),
		ObstacleStep.box(ObjectID.OBSTICAL_NET2, 2470, 3423, 2477, 3430, 0),
		ObstacleStep.box(ObjectID.CLIMBING_TREE, 2470, 3421, 2476, 3425, 1),
		ObstacleStep.box(ObjectID.BALANCING_ROPE, 2469, 3416, 2479, 3423, 2),
		ObstacleStep.box(ObjectID.CLIMBING_BRANCH, 2482, 3416, 2489, 3423, 2),
		ObstacleStep.box(ObjectID.OBSTICAL_NET3, 2482, 3418, 2489, 3427, 0),
		ObstacleStep.box(new int[]{ObjectID.OBSTICAL_PIPE3_1, ObjectID.OBSTICAL_PIPE3_2}, 2482, 3427, 2489, 3433, 0)
	}),
	DRAYNOR("Draynor Rooftop", new int[]{12338}, new ObstacleStep[]{
		ObstacleStep.box(ObjectID.ROOFTOPS_DRAYNOR_WALLCLIMB, 3082, 3238, 3105, 3293, 0),
		ObstacleStep.box(ObjectID.ROOFTOPS_DRAYNOR_TIGHTROPE_1, 3096, 3275, 3103, 3282, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_DRAYNOR_TIGHTROPE_2, 3086, 3271, 3093, 3279, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_DRAYNOR_WALLCROSSING, 3087, 3263, 3095, 3269, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_DRAYNOR_WALLSCRAMBLE, 3082, 3256, 3089, 3262, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_DRAYNOR_LEAPDOWN, 3087, 3254, 3095, 3256, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_DRAYNOR_CRATE, 3095, 3255, 3102, 3262, 3)
	}),
	AL_KHARID("Al Kharid Rooftop", new int[]{13105}, new ObstacleStep[]{
		ObstacleStep.box(ObjectID.ROOFTOPS_KHARID_WALLCLIMB, 3268, 3159, 3322, 3200, 0),
		ObstacleStep.box(ObjectID.ROOFTOPS_KHARID_TIGHTROPE_1, 3270, 3179, 3278, 3193, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_KHARID_ROPE_SWING, 3263, 3160, 3274, 3174, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_KHARID_SLIDE_SIDE, 3282, 3159, 3303, 3176, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_KHARID_BAMBOO_TREE_TOP, 3312, 3159, 3319, 3166, 1),
		ObstacleStep.box(ObjectID.ROOFTOPS_KHARID_WALLCLIMB_2, 3311, 3172, 3319, 3180, 2),
		ObstacleStep.box(ObjectID.ROOFTOPS_KHARID_TIGHTROPE_4, 3311, 3180, 3319, 3187, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_KHARID_LEAPDOWN, 3296, 3184, 3306, 3194, 3)
	}),
	VARROCK("Varrock Rooftop", new int[]{12853}, new ObstacleStep[]{
		ObstacleStep.box(ObjectID.ROOFTOPS_VARROCK_WALLCLIMB, 3184, 3386, 3258, 3428, 0),
		ObstacleStep.box(ObjectID.ROOFTOPS_VARROCK_CLOTHESLINE, 3213, 3409, 3220, 3420, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_VARROCK_LEAPTORUINS, 3200, 3412, 3209, 3420, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_VARROCK_WALLSWING, 3192, 3415, 3198, 3417, 1),
		ObstacleStep.box(ObjectID.ROOFTOPS_VARROCK_WALLSCRAMBLE, 3191, 3401, 3198, 3407, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_VARROCK_LEAPTOBALCONY, 3181, 3393, 3209, 3401, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_VARROCK_LEAPDOWN, 3217, 3392, 3233, 3404, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_VARROCK_STEPUPROOF, 3235, 3402, 3240, 3409, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_VARROCK_FINISH, 3235, 3410, 3240, 3416, 3)
	}),
	CANIFIS("Canifis Rooftop", new int[]{13878}, new ObstacleStep[]{
		ObstacleStep.box(ObjectID.ROOFTOPS_CANIFIS_START_TREE, 3459, 3464, 3519, 3514, 0),
		ObstacleStep.box(ObjectID.ROOFTOPS_CANIFIS_JUMP, 3504, 3491, 3512, 3499, 2),
		ObstacleStep.box(ObjectID.ROOFTOPS_CANIFIS_JUMP_2, 3495, 3503, 3505, 3508, 2),
		ObstacleStep.box(ObjectID.ROOFTOPS_CANIFIS_JUMP_5, 3484, 3498, 3494, 3506, 2),
		ObstacleStep.box(ObjectID.ROOFTOPS_CANIFIS_JUMP_3, 3474, 3491, 3481, 3501, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_CANIFIS_POLEVAULT, 3477, 3481, 3485, 3488, 2),
		ObstacleStep.box(ObjectID.ROOFTOPS_CANIFIS_JUMP_4, 3488, 3468, 3505, 3480, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_CANIFIS_LEAPDOWN, 3508, 3474, 3517, 3484, 2)
	}),
	APE_ATOLL("Ape Atoll", new int[]{11050}, new ObstacleStep[]{
		ObstacleStep.box(ObjectID._100_ILM_STEPPING_STONE, 2754, 2741, 2784, 2751, 0),
		ObstacleStep.box(ObjectID._100_ILM_CLIMBABLE_TREE, 2751, 2739, 2753, 2742, 0),
		ObstacleStep.box(ObjectID._100_ILM_MONKEYBARS_START, 2752, 2741, 2753, 2742, 2),
		ObstacleStep.box(ObjectID._100_ILM_CLIFF_CLIMB_1, 2746, 2741, 2747, 2741, 0),
		ObstacleStep.box(ObjectID._100_ILM_ROPE_SWING, 2735, 2726, 2754, 2742, 0),
		ObstacleStep.box(ObjectID._100_ILM_AGILITY_TREE_BASE, 2755, 2726, 2760, 2737, 0)
	}),
	FALADOR("Falador Rooftop", new int[]{12084}, new ObstacleStep[]{
		ObstacleStep.box(ObjectID.ROOFTOPS_FALADOR_WALLCLIMB, 3008, 3328, 3071, 3391, 0),
		ObstacleStep.box(ObjectID.ROOFTOPS_FALADOR_TIGHTROPE_1, 3034, 3342, 3040, 3347, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_FALADOR_HANDHOLDS_START, 3043, 3341, 3051, 3350, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_FALADOR_GAP_1, 3047, 3356, 3051, 3359, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_FALADOR_GAP_2, 3044, 3360, 3049, 3367, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_FALADOR_TIGHTROPE_2, 3033, 3360, 3042, 3364, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_FALADOR_TIGHTROPE_3, 3025, 3352, 3029, 3355, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_FALADOR_GAP_3, 3008, 3352, 3021, 3358, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_FALADOR_LEDGE_1, 3015, 3343, 3022, 3350, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_FALADOR_LEDGE_2, 3010, 3343, 3015, 3347, 3),
		ObstacleStep.box(new int[]{ObjectID.ROOFTOPS_FALADOR_LEDGE_3A, ObjectID.ROOFTOPS_FALADOR_LEDGE_3B}, 3008, 3335, 3014, 3343, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_FALADOR_LEDGE_4, 3013, 3331, 3018, 3335, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_FALADOR_EDGE, 3019, 3331, 3027, 3335, 3)
	}),
	SEERS("Seers Rooftop", new int[]{10806}, new ObstacleStep[]{
		ObstacleStep.box(ObjectID.ROOFTOPS_SEERS_WALLCLIMB, 2689, 3457, 2750, 3517, 0),
		ObstacleStep.box(ObjectID.ROOFTOPS_SEERS_JUMP, 2720, 3489, 2731, 3498, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_SEERS_TIGHTROPE, 2702, 3486, 2714, 3499, 2),
		ObstacleStep.box(ObjectID.ROOFTOPS_SEERS_JUMP_1, 2707, 3475, 2717, 3483, 2),
		ObstacleStep.box(ObjectID.ROOFTOPS_SEERS_JUMP_2, 2697, 3468, 2718, 3478, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_SEERS_LEAPDOWN, 2689, 3458, 2704, 3467, 2)
	}),
	POLLNIVNEACH("Pollnivneach Rooftop", new int[]{13358}, new ObstacleStep[]{
		ObstacleStep.box(ObjectID.ROOFTOPS_POLLNIVNEACH_BASKET, 3328, 2944, 3392, 3008, 0),
		ObstacleStep.box(ObjectID.ROOFTOPS_POLLNIVNEACH_MARKETSTALL, 3346, 2963, 3352, 2969, 1),
		ObstacleStep.box(ObjectID.ROOFTOPS_POLLNIVNEACH_HANGINGBANNER, 3352, 2973, 3356, 2977, 1),
		ObstacleStep.box(ObjectID.ROOFTOPS_POLLNIVNEACH_GAP, 3360, 2977, 3363, 2980, 1),
		ObstacleStep.box(ObjectID.ROOFTOPS_POLLNIVNEACH_TREE, 3366, 2976, 3372, 2975, 1),
		ObstacleStep.box(ObjectID.ROOFTOPS_POLLNIVNEACH_WALLCLIMB, 3365, 2982, 3370, 2987, 1),
		ObstacleStep.box(ObjectID.ROOFTOPS_POLLNIVNEACH_MONKEYBARS_START, 3355, 2980, 3366, 2986, 2),
		ObstacleStep.box(ObjectID.ROOFTOPS_POLLNIVNEACH_TREETOP, 3357, 2991, 3367, 2996, 2),
		ObstacleStep.box(ObjectID.ROOFTOPS_POLLNIVNEACH_LINE, 3356, 3000, 3363, 3005, 2)
	}),
	RELLEKKA("Rellekka Rooftop", new int[]{10553}, new ObstacleStep[]{
		ObstacleStep.box(ObjectID.ROOFTOPS_RELLEKKA_WALLCLIMB, 2612, 3654, 2672, 3687, 0),
		ObstacleStep.box(ObjectID.ROOFTOPS_RELLEKKA_GAP_1, 2621, 3671, 2627, 3677, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_RELLEKKA_TIGHTROPE_1, 2614, 3657, 2623, 3669, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_RELLEKKA_GAP_2, 2625, 3649, 2631, 3656, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_RELLEKKA_GAP_3, 2638, 3648, 2645, 3654, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_RELLEKKA_TIGHTROPE_3, 2642, 3656, 2651, 3663, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_RELLEKKA_DROPOFF, 2654, 3663, 2667, 3686, 3)
	}),
	ARDOUGNE("Ardougne Rooftop", new int[]{10547}, new ObstacleStep[]{
		ObstacleStep.box(ObjectID.ROOFTOPS_ARDY_WALLCLIMB, 2640, 3274, 2678, 3321, 0),
		ObstacleStep.box(ObjectID.ROOFTOPS_ARDY_JUMP, 2670, 3298, 2675, 3312, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_ARDY_PLANK, 2660, 3317, 2666, 3323, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_ARDY_JUMP_2, 2652, 3317, 2658, 3322, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_ARDY_JUMP_3, 2647, 3310, 2654, 3315, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_ARDY_WALLCROSSING, 2650, 3299, 2656, 3310, 3),
		ObstacleStep.box(ObjectID.ROOFTOPS_ARDY_JUMP_4, 2653, 3290, 2658, 3298, 3)
	}),
	PRIFDDINAS("Prifddinas", new int[]{12895, 8756, 13151}, new ObstacleStep[]{
		ObstacleStep.box(ObjectID.PRIF_AGILITY_START_LADDER, 3237, 6099, 3275, 6114, 0),
		ObstacleStep.box(ObjectID.PRIF_AGILITY_TIGHTROPE_START1, 3254, 6102, 3259, 6112, 2),
		ObstacleStep.box(ObjectID.PRIF_AGILITY_CHIMNEY_JUMP, 3271, 6104, 3276, 6107, 2),
		ObstacleStep.box(ObjectID.PRIF_AGILITY_ROOF_JUMP, 3268, 6111, 3270, 6116, 2),
		ObstacleStep.box(ObjectID.PRIF_AGILITY_DARK_HOLE_ACTIVE, 3267, 6115, 3271, 6119, 0),
		ObstacleStep.box(ObjectID.PRIF_AGILITY_TREE_LADDER_LONG, 2239, 3386, 2272, 3410, 0),
		ObstacleStep.box(ObjectID.PRIF_AGILITY_TREE_LADDER_SHORT, 3265, 6138, 3276, 6150, 0),
		ObstacleStep.box(ObjectID.PRIF_AGILITY_ROPE_BRIDGE1, 2264, 3388, 2270, 3394, 2),
		ObstacleStep.box(ObjectID.PRIF_AGILITY_TIGHTROPE1, 2252, 3386, 2259, 3391, 2),
		ObstacleStep.box(ObjectID.PRIF_AGILITY_ROPE_BRIDGE2, 2242, 3393, 2248, 3399, 2),
		ObstacleStep.box(ObjectID.PRIF_AGILITY_TIGHTROPE2, 2243, 3404, 2249, 3411, 2),
		ObstacleStep.box(ObjectID.PRIF_AGILITY_TIGHTROPE3, 2248, 3414, 2254, 3420, 2),
		ObstacleStep.box(ObjectID.PRIF_AGILITY_DARK_HOLE_END, 2255, 3424, 2263, 3436, 0)
	}),
	WILDERNESS("Wilderness", new int[]{11837}, ids(
		ObjectID.OBSTICAL_PIPE2, ObjectID.OBSTICAL_ROPESWING2, ObjectID.STEPPINGSTONE1,
		ObjectID.WILDERNESS_LOG_BALANCE1, ObjectID.WILDCLIMBINGROCK)),
	BARBARIAN("Barbarian", new int[]{10039}, ids(
		ObjectID.OBSTICAL_ROPESWING1, ObjectID.BARBARIAN_LOG_BALANCE1, ObjectID.AGILITY_OBSTICAL_NET_BARBARIAN,
		ObjectID.BALANCING_LEDGE1, ObjectID.BARBARIAN_LADDERTOP_NORIM, ObjectID.CASTLECRUMBLY1)),
	WEREWOLF("Werewolf", new int[]{14234}, ids(
		ObjectID.WEREWOLF_STEPING_STONE, ObjectID.WEREWOLF_HURDLE_MID, ObjectID.WEREWOLF_HURDLE_END,
		ObjectID.WEREWOLF_HURDLE_END_MIRROR, ObjectID.WAA_PIPE, ObjectID.WEREWOLF_SLIDE_CENTER,
		ObjectID.WEREWOLF_SLIDE_SIDE, ObjectID.WEREWOLF_SLIDE_SIDE_MIRROR)),
	SHAYZIEN("Shayzien", new int[]{6200, 5944}, ids(
		ObjectID.SHAYZIEN_AGILITY_BOTH_START_LADDER, ObjectID.SHAYZIEN_AGILITY_BOTH_ROPE_CLIMB,
		ObjectID.SHAYZIEN_AGILITY_BOTH_ROPE_WALK, ObjectID.SHAYZIEN_AGILITY_LOW_BAR_CLIMB,
		ObjectID.SHAYZIEN_AGILITY_LOW_ROPE_WALK_1, ObjectID.SHAYZIEN_AGILITY_LOW_ROPE_WALK_2,
		ObjectID.SHAYZIEN_AGILITY_LOW_END_JUMP, ObjectID.SHAYZIEN_AGILITY_UP_SWING_JUMP_1,
		ObjectID.SHAYZIEN_AGILITY_UP_JUMP_PLATFORM_1, ObjectID.SHAYZIEN_AGILITY_UP_JUMP_PLATFORM_2,
		ObjectID.SHAYZIEN_AGILITY_UP_SWING_JUMP_2, ObjectID.SHAYZIEN_AGILITY_UP_END_JUMP)),
	COLOSSAL_WYRM("Colossal Wyrm", new int[]{}, ids(
		ObjectID.VARLAMORE_WYRM_AGILITY_START_LADDER_TRIGGER, ObjectID.VARLAMORE_WYRM_AGILITY_BALANCE_1_TRIGGER,
		ObjectID.VARLAMORE_WYRM_AGILITY_END_ZIPLINE_TRIGGER, ObjectID.VARLAMORE_WYRM_AGILITY_BASIC_BALANCE_1_TRIGGER,
		ObjectID.VARLAMORE_WYRM_AGILITY_BASIC_MONKEYBARS_1_TRIGGER, ObjectID.VARLAMORE_WYRM_AGILITY_BASIC_LADDER_1_TRIGGER,
		ObjectID.VARLAMORE_WYRM_AGILITY_ADVANCED_LADDER_1_TRIGGER, ObjectID.VARLAMORE_WYRM_AGILITY_ADVANCED_JUMP_1_TRIGGER,
		ObjectID.VARLAMORE_WYRM_AGILITY_ADVANCED_BALANCE_1_TRIGGER));

	final String label;
	final int[] regions;
	final ObstacleStep[] steps;
	final int[] nearestIds;

	CourseData(String label, int[] regions, ObstacleStep[] steps)
	{
		this.label = label;
		this.regions = regions;
		this.steps = steps;
		this.nearestIds = new int[0];
	}

	CourseData(String label, int[] regions, int[] nearestIds)
	{
		this.label = label;
		this.regions = regions;
		this.steps = new ObstacleStep[0];
		this.nearestIds = nearestIds;
	}

	ObstacleStep stepAt(WorldPoint point)
	{
		for (ObstacleStep step : steps)
		{
			if (step.contains(point))
			{
				return step;
			}
		}
		return null;
	}

	boolean inRegion(int region)
	{
		for (int candidate : regions)
		{
			if (candidate == region)
			{
				return true;
			}
		}
		return false;
	}

	boolean hasId(int id)
	{
		if (Arrays.binarySearch(nearestIds, id) >= 0)
		{
			return true;
		}
		for (ObstacleStep step : steps)
		{
			for (int obstacle : step.ids)
			{
				if (obstacle == id)
				{
					return true;
				}
			}
		}
		return false;
	}

	static CourseData at(WorldPoint point)
	{
		if (point == null)
		{
			return null;
		}
		for (CourseData course : values())
		{
			if (course.stepAt(point) != null)
			{
				return course;
			}
		}
		int region = point.getRegionID();
		for (CourseData course : values())
		{
			if (course.inRegion(region))
			{
				return course;
			}
		}
		return null;
	}

	static boolean isKnownObstacle(int id)
	{
		for (CourseData course : values())
		{
			if (course.hasId(id))
			{
				return true;
			}
		}
		return false;
	}

	int bankObjectId()
	{
		switch (this)
		{
			case DRAYNOR:
				return 10355;
			case VARROCK:
				return 10583;
			case CANIFIS:
				return 24347;
			case FALADOR:
				return 24101;
			case SEERS:
				return 25808;
			case ARDOUGNE:
				return 10355;
			default:
				return 0;
		}
	}

	private static int[] ids(int... values)
	{
		int[] copy = Arrays.copyOf(values, values.length);
		Arrays.sort(copy);
		return copy;
	}
}
