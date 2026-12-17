package de.tobias.playwall.server.config;

import de.tobias.playwall.server.common.migration.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
@SuppressWarnings("java:S1192")
class MigrationConfiguration
{
	/**
	 * Launchpad colors (midi values) that were removed from LPColor with PW-190, mapped to the closest remaining pickable color.
	 */
	private static final Map<Integer, Integer> REMOVED_LAUNCHPAD_COLORS = Map.of(
			21, 17, // GREEN_1 -> GREEN_3
			25, 17, // GREEN_2 -> GREEN_3
			29, 17, // TURKEY_1 -> GREEN_3
			37, 33, // LIGHT_BLUE -> LIGHT_BLUE_3
			41, 33 // BLUE -> LIGHT_BLUE_3
	);

	@Bean
	public MigrationRegistry projectMigrationRegistry()
	{
		return MigrationRegistry.builder(4, "/metadata/VERSION")
				.migrateTo(2,
						JsonMigrationStepAdd.of("/metadata/isSoloMode", false),
						JsonMigrationStepForEach.of("/pages",
								JsonMigrationStepForEach.of("/pads",
										JsonMigrationStepAddToTypedObject.of("/content", "/@name", "AudioPadContent", "/ignoreSoloMode", false))))
				.migrateTo(3,
						JsonMigrationStepForEachValue.of("/metadata/mappings",
								JsonMigrationStepAddToTypedObject.of("/action", "/type", "stopAll", "/shouldFadeOut", true)))
				.migrateTo(4,
						JsonMigrationStepForEachValue.of("/metadata/mappings",
								JsonMigrationStepAddToTypedObject.of("/action", "/type", "pad", "/autoColorMode", true)),
						JsonMigrationStepForEachValue.of("/metadata/mappings",
								JsonMigrationStepAddToTypedObject.of("/action", "/type", "page", "/autoColorMode", false)),
						JsonMigrationStepForEachValue.of("/metadata/mappings",
								JsonMigrationStepForEach.ofOptional("/inputKey/feedbackValues",
										JsonMigrationStepReplaceValueInTypedObject.ofInts("/feedbackValue", "/type", "lp-feedback-value", "/value", REMOVED_LAUNCHPAD_COLORS))))
				.build();
	}

	@Bean
	public MigrationRegistry allProjectsInfoMigrationRegistry()
	{
		return MigrationRegistry.builder(1, "/VERSION").build();
	}

	@Bean
	public MigrationRegistry settingsMigrationRegistry()
	{
		return MigrationRegistry.builder(3, "/VERSION")
				.migrateTo(2)
				.migrateTo(3, JsonMigrationStepAdd.of("/automaticUpdateSearch", true))
				.build();
	}
}