package de.tobias.playwall.client.domain.pad.view;

import de.tobias.playwall.client.domain.pad.ClientPadController;
import de.tobias.playwall.client.domain.pad.PadIndex;
import de.tobias.playwall.client.domain.pad.PadStatus;
import de.tobias.playwall.client.view.components.drag.DropOptionSelect;
import javafx.scene.Node;

import java.nio.file.Path;

public interface PadView
{
	Node getRootNode();

	ClientPadController getPadController();

	PadIndex getCurrentPadIndex();

	void updateFromPad(int currentPage, ClientPadController controller);

	void showLoading(boolean isLoading);

	void updateStatus(PadStatus status);

	void updateTimeNodes();

	void disableSettingsButton(boolean disabled);

	DropOptionSelect getDropOptionSelect();

	void handleNewMediaPath(Path path);
}
