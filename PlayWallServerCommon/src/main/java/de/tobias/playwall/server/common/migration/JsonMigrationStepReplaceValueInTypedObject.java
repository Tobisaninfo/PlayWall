package de.tobias.playwall.server.common.migration;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.JsonNodeFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Replaces the value at the given path inside the object at {@code objectPath} according to a replacement table
 * (old value to new value), but only if that object exists and its type property matches the expected type. Objects
 * that are missing, {@code null} or of another type are skipped, as are values that are missing or not part of the
 * table. Nothing is ever auto-created.
 *
 * <p>Values are compared as JSON nodes, so the node type has to match: {@code 1} (int) does not match {@code 1.0}
 * (double) or {@code "1"} (string).
 *
 * <p>Example: {@code JsonMigrationStepReplaceValueInTypedObject.ofInts("/feedbackValue", "/type", "lp-feedback-value", "/value", Map.of(21, 17))}
 * turns {@code {"type": "lp-feedback-value", "value": 21}} into {@code {"type": "lp-feedback-value", "value": 17}}.
 */
public record JsonMigrationStepReplaceValueInTypedObject(String objectPath, String typeProperty, String typeValue,
														 String path, Map<JsonNode, JsonNode> replacements)
		implements JsonMigrationStep
{
	public JsonMigrationStepReplaceValueInTypedObject
	{
		JsonMigrationStep.validatePath(objectPath);
		JsonMigrationStep.validatePath(typeProperty);
		JsonMigrationStep.validatePath(path);

		if(typeValue == null || typeValue.isBlank())
		{
			throw new IllegalArgumentException("Type value must not be blank: " + typeValue);
		}

		if(replacements == null || replacements.isEmpty())
		{
			throw new IllegalArgumentException("Replacements must not be empty");
		}

		replacements = Map.copyOf(replacements);
	}

	public static JsonMigrationStepReplaceValueInTypedObject of(String objectPath, String typeProperty, String typeValue, String path, Map<JsonNode, JsonNode> replacements)
	{
		return new JsonMigrationStepReplaceValueInTypedObject(objectPath, typeProperty, typeValue, path, replacements);
	}

	public static JsonMigrationStepReplaceValueInTypedObject ofInts(String objectPath, String typeProperty, String typeValue, String path, Map<Integer, Integer> replacements)
	{
		return of(objectPath, typeProperty, typeValue, path, convert(replacements, JsonNodeFactory.instance::numberNode));
	}

	public static JsonMigrationStepReplaceValueInTypedObject ofStrings(String objectPath, String typeProperty, String typeValue, String path, Map<String, String> replacements)
	{
		return of(objectPath, typeProperty, typeValue, path, convert(replacements, JsonNodeFactory.instance::stringNode));
	}

	private static <T> Map<JsonNode, JsonNode> convert(Map<T, T> replacements, java.util.function.Function<T, JsonNode> toNode)
	{
		final Map<JsonNode, JsonNode> result = new HashMap<>();
		replacements.forEach((from, to) -> result.put(toNode.apply(from), toNode.apply(to)));
		return result;
	}
}
