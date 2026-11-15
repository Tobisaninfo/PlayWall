package de.tobias.playwall.client.domain.mapping.action;

import de.thecodelabs.midi.mapping.action.Action;
import javafx.scene.paint.Color;

public interface FeedbackColorProvider
{
	Color getActiveColor(Action action);
}
