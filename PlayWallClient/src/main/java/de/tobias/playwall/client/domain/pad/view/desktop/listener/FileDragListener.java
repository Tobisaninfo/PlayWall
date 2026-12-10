package de.tobias.playwall.client.domain.pad.view.desktop.listener;

import de.tobias.playwall.client.domain.pad.ClientPadController;
import de.tobias.playwall.client.domain.pad.view.PadView;
import de.tobias.playwall.client.view.components.drag.DropOption;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FileDragListener implements PadInputListener
{
	@Override
	public void onDragOver(PadView padView, DragEvent event)
	{
		if(event.getDragboard().hasFiles())
		{
			final ClientPadController padController = padView.getPadController();
			if(padController.getStatus() != null && padController.getStatus().isAnyPlayingState())
			{
				event.consume();
				return;
			}

			final List<DropOption> fileDragOptions = new ArrayList<>();
			final Optional<NewFileDragOption> newMediaDragOption = NewFileDragOption.create(event.getDragboard().getFiles().getFirst().toPath());
			newMediaDragOption.ifPresent(fileDragOptions::add);

			if(fileDragOptions.isEmpty())
			{
				return;
			}

			padView.getDropOptionSelect().showOptions(fileDragOptions);
			event.acceptTransferModes(TransferMode.LINK);
			event.consume();
		}
	}

	@Override
	public void onDragExited(PadView padView, DragEvent event)
	{
		if(event.getDragboard().hasFiles())
		{
			padView.getDropOptionSelect().hide();
			event.consume();
		}
	}

	@Override
	public void onDragDropped(PadView padView, DragEvent event)
	{
		final Dragboard dragboard = event.getDragboard();
		if(dragboard.hasFiles())
		{
			final DropOption fileDragOption = padView.getDropOptionSelect().getSelectedOption();
			if(fileDragOption == null)
			{
				return;
			}
			fileDragOption.handleDrag(padView, event);
			event.setDropCompleted(true);
			event.consume();
		}
	}
}
