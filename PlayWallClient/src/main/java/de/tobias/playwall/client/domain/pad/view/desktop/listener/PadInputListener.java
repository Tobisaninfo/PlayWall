package de.tobias.playwall.client.domain.pad.view.desktop.listener;

import de.tobias.playwall.client.domain.pad.view.PadView;
import javafx.scene.input.DragEvent;
import javafx.scene.input.MouseEvent;

public interface PadInputListener
{
	default void onMouseClicked(PadView padView, MouseEvent event)
	{
	}

	default void onDragDetected(PadView padView, MouseEvent event)
	{
	}

	default void onMouseDragEntered(PadView padView, MouseEvent event)
	{
	}

	default void onDragOver(PadView padView, DragEvent event)
	{
	}

	default void onDragDropped(PadView padView, DragEvent event)
	{
	}

	default void onDragExited(PadView padView, DragEvent event)
	{
	}

	default void onMouseReleased(PadView padView, MouseEvent event)
	{
	}
}
