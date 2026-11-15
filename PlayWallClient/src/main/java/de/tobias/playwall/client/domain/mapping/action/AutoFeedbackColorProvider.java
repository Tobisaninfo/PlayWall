package de.tobias.playwall.client.domain.mapping.action;

import de.thecodelabs.midi.mapping.action.Action;
import de.tobias.playwall.client.view.style.color.ModernColor;

public interface AutoFeedbackColorProvider
{
	ModernColor getActiveColor(Action action);
}
