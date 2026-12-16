package de.tobias.playwall.client.domain.midi;

/**
 * Priority values for midi listeners. Higher values are called first. (enum ordinal is used)
 */
public enum MidiListenerPriority
{
	MAIN_VIEW_LISTENER,
	MAPPING_LIST,
	MAPPING_ADD_KEY
}
