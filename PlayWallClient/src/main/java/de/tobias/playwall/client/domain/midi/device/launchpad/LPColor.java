package de.tobias.playwall.client.domain.midi.device.launchpad;

import de.tobias.playwall.client.utils.Paintable;
import de.tobias.playwall.client.view.style.color.ModernColor;
import javafx.scene.paint.Color;
import lombok.AllArgsConstructor;
import lombok.Getter;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;

@Getter
@AllArgsConstructor
public enum LPColor implements Paintable
{
	/*
	COLOR_1: dimmed
	COLOR_3: bright
	 */

	WHITE_1(1, Color.rgb(128, 128, 128), true),
	WHITE_2(2, Color.rgb(255, 255, 255), false),
	WHITE_3(3, Color.rgb(255, 255, 255), true),

	RED_1(7, Color.rgb(255, 0, 0), false),
	RED_2(6, Color.rgb(255, 0, 0), false),
	RED_3(5, Color.rgb(255, 0, 0), true),

	ORANGE_1(11, Color.rgb(255, 127, 0), false),
	ORANGE_2(10, Color.rgb(255, 127, 0), false),
	ORANGE_3(9, Color.rgb(255, 127, 0), true),

	YELLOW_1(15, Color.rgb(235, 255, 39), false),
	YELLOW_2(14, Color.rgb(235, 255, 39), false),
	YELLOW_3(13, Color.rgb(235, 255, 39), true),

	GREEN_1(19, Color.rgb(62, 255, 112), false),
	GREEN_2(18, Color.rgb(62, 255, 112), false),
	GREEN_3(17, Color.rgb(62, 255, 112), true),

	LIGHT_BLUE_1(35, Color.rgb(91, 255, 253), false),
	LIGHT_BLUE_2(34, Color.rgb(91, 255, 253), false),
	LIGHT_BLUE_3(33, Color.rgb(91, 255, 253), true),

	DARK_BLUE_1(47, Color.rgb(30, 67, 255), false),
	DARK_BLUE_2(46, Color.rgb(30, 67, 255), false),
	DARK_BLUE_3(45, Color.rgb(30, 67, 255), true),

	PURPLE_1(51, Color.rgb(125, 73, 255), false),
	PURPLE_2(50, Color.rgb(125, 73, 255), false),
	PURPLE_3(49, Color.rgb(125, 73, 255), true),

	VIOLET_1(55, Color.rgb(254, 85, 255), false),
	VIOLET_2(54, Color.rgb(254, 85, 255), false),
	VIOLET_3(53, Color.rgb(254, 85, 255), true),

	DARK_RED_1(59, Color.rgb(255, 75, 191), false),
	DARK_RED_2(58, Color.rgb(255, 75, 191), false),
	DARK_RED_3(57, Color.rgb(255, 75, 191), true),

	BROWN_1(63, Color.rgb(255, 100, 69), false),
	BROWN_2(62, Color.rgb(255, 100, 69), false),
	BROWN_3(61, Color.rgb(255, 100, 69), true);

	private static final String MAPPING_RESOURCE = "/de/tobias/playwall/client/launchpad/launchpad_colors.json";
	private static final Map<ModernColor, LPColor> MODERN_COLOR_MAPPING = loadMapping();

	private final int midiValue;
	private final Color color;
	private final boolean showInPicker;

	public static LPColor fromMidiValue(int midiValue)
	{
		for(LPColor color : LPColor.values())
		{
			if(color.getMidiValue() == midiValue)
			{
				return color;
			}
		}
		throw new IllegalArgumentException("No LPColor found for " + midiValue);
	}

	public static LPColor[] getPickableColors()
	{
		return Arrays.stream(values()).filter(LPColor::isShowInPicker).toArray(LPColor[]::new);
	}

	/**
	 * Returns the LPColor assigned to the given ModernColor in {@value MAPPING_RESOURCE}.
	 */
	public static LPColor fromModernColor(ModernColor modernColor)
	{
		final LPColor color = MODERN_COLOR_MAPPING.get(modernColor);
		if(color == null)
		{
			throw new IllegalArgumentException("No LPColor mapped for " + modernColor);
		}
		return color;
	}

	private static Map<ModernColor, LPColor> loadMapping()
	{
		try(InputStream inputStream = LPColor.class.getResourceAsStream(MAPPING_RESOURCE))
		{
			if(inputStream == null)
			{
				throw new IllegalStateException("Missing resource " + MAPPING_RESOURCE);
			}
			final JsonMapper mapper = JsonMapper.builder().build();
			return mapper.readValue(inputStream, new TypeReference<EnumMap<ModernColor, LPColor>>()
			{
			});
		}
		catch(IOException e)
		{
			throw new IllegalStateException("Cannot read " + MAPPING_RESOURCE, e);
		}
	}
}
