package de.tobias.playwall.client.domain.mapping.action;

public interface AutoFeedbackColor
{
	boolean isAutoColorMode();

	void setAutoColorMode(boolean enabled);

	default boolean supportAutoFeedback()
	{
		return true;
	}
}
