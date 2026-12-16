package de.tobias.playwall.server.config;

import de.tobias.playwall.server.common.migration.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@SuppressWarnings("java:S1192")
class MigrationConfiguration
{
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
								JsonMigrationStepAddToTypedObject.of("/action", "/type", "page", "/autoColorMode", false)))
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