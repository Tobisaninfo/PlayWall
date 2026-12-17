package de.tobias.playwall.server.config;

import de.tobias.playwall.server.common.migration.MigrationRegistry;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;

class MigrationConfigurationTest
{
	private final MigrationRegistry registry = new MigrationConfiguration().projectMigrationRegistry();
	private final JsonMapper mapper = new JsonMapper();

	@Test
	void testRemovedLaunchpadColorsAreMigratedToPickableColors()
	{
		final JsonNode migrated = registry.migrate(project(2,
				midiKey(21), midiKey(25), midiKey(29), midiKey(37), midiKey(41))).node();

		final int[] expected = {17, 17, 17, 33, 33};
		for(int i = 0; i < expected.length; i++)
		{
			assertThat(migrated.at("/metadata/mappings/m1/" + i + "/inputKey/feedbackValues/0/feedbackValue/value").intValue())
					.isEqualTo(expected[i]);
		}
	}

	@Test
	void testRemainingLaunchpadColorsAndOtherFeedbackValuesStayUntouched()
	{
		final JsonNode migrated = registry.migrate(project(2, midiKey(3), midiKey(49), midiKey(17))).node();

		assertThat(migrated.at("/metadata/mappings/m1/0/inputKey/feedbackValues/0/feedbackValue/value").intValue()).isEqualTo(3);
		assertThat(migrated.at("/metadata/mappings/m1/1/inputKey/feedbackValues/0/feedbackValue/value").intValue()).isEqualTo(49);
		assertThat(migrated.at("/metadata/mappings/m1/2/inputKey/feedbackValues/0/feedbackValue/value").intValue()).isEqualTo(17);
	}

	@Test
	void testKeyboardKeysWithoutFeedbackValuesAreSupported()
	{
		final JsonNode migrated = registry.migrate(project(3,
				"""
						{"inputKey": {"type": "keyboard", "value": "A"}, "action": {"type": "stopAll"}}""")).node();

		assertThat(migrated.at("/metadata/mappings/m1/0/inputKey/type").asString()).isEqualTo("keyboard");
	}

	@Test
	void testAnimatedFeedbackValuesAreNotTouched()
	{
		final JsonNode migrated = registry.migrate(project(3,
				"""
						{"inputKey": {"type": "midi", "value": 1, "feedbackValues": [{"state": ["s", "WARNING"], "feedbackValue": {"type": "lp-animated-feedback-value", "flashing": true}}]}, "action": {"type": "stopAll"}}""")).node();

		assertThat(migrated.at("/metadata/mappings/m1/0/inputKey/feedbackValues/0/feedbackValue"))
				.isEqualTo(mapper.readTree("""
						{"type": "lp-animated-feedback-value", "flashing": true}"""));
	}

	private JsonNode project(int version, String... mappings)
	{
		return mapper.readTree("""
				{"metadata": {"VERSION": %d, "mappings": {"m1": [%s]}}, "pages": []}""".formatted(version, String.join(",", mappings)));
	}

	private static String midiKey(int lpValue)
	{
		return """
				{"inputKey": {"type": "midi", "value": 64, "feedbackValues": [{"state": ["default-feedback-state", "NORMAL"], "feedbackValue": {"type": "lp-feedback-value", "value": %d}}]}, "action": {"type": "stopAll"}}""".formatted(lpValue);
	}
}
