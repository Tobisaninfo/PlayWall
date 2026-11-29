package de.tobias.playwall.client.domain.project.view.main;

import de.thecodelabs.utils.util.Localization;
import de.tobias.playwall.client.Strings;
import de.tobias.playwall.client.domain.pad.ClientPadController;
import de.tobias.playwall.client.domain.pad.Pad;
import de.tobias.playwall.client.domain.pad.view.PadView;
import de.tobias.playwall.client.domain.page.Page;
import de.tobias.playwall.client.domain.page.view.PageButtons;
import de.tobias.playwall.client.domain.project.ClientProjectController;
import de.tobias.playwall.client.domain.project.Project;
import de.tobias.playwall.client.view.components.PlayWallButton;
import de.tobias.playwall.client.view.components.ViewConstants;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import lombok.AccessLevel;
import lombok.Getter;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

@Getter(AccessLevel.PACKAGE)
public class PadSearchController
{
	public static final String SEARCH_DIMMED_STYLECLASS = "search-dimmed";

	@FXML
	private HBox root;
	@FXML
	private TextField searchTextField;
	@FXML
	private Label searchResultLabel;
	@FXML
	private PlayWallButton closeButton;

	private ClientProjectController projectController;
	private List<PadView> padViews;
	private PageButtons pageButtons;
	private MenuItem undoMenuItem;
	private MenuItem redoMenuItem;
	private Consumer<Boolean> onVisibilityChanged;

	private final Set<UUID> matchingPadIds = new HashSet<>();
	private final Set<UUID> matchingPageIds = new HashSet<>();
	private boolean active;

	@FXML
	private void initialize()
	{
		searchTextField.textProperty().addListener((_, _, _) -> refresh());
		searchTextField.addEventFilter(KeyEvent.KEY_PRESSED, this::onKeyPressed);
	}

	void configure(ClientProjectController projectController,
				   List<PadView> padViews,
				   PageButtons pageButtons,
				   MenuItem undoMenuItem,
				   MenuItem redoMenuItem,
				   Consumer<Boolean> onVisibilityChanged)
	{
		this.projectController = projectController;
		this.padViews = padViews;
		this.pageButtons = pageButtons;
		this.undoMenuItem = undoMenuItem;
		this.redoMenuItem = redoMenuItem;
		this.onVisibilityChanged = onVisibilityChanged;
	}

	void toggle()
	{
		if(root.isVisible())
		{
			close();
			return;
		}

		root.setVisible(true);
		root.setManaged(true);
		onVisibilityChanged.accept(true);
		refresh();
		searchTextField.requestFocus();
	}

	void close()
	{
		searchTextField.clear();
		root.setVisible(false);
		root.setManaged(false);
		onVisibilityChanged.accept(false);
	}

	@FXML
	private void onClose(ActionEvent event)
	{
		close();
	}

	void refresh()
	{
		final Project project = projectController.getProject();
		final String text = searchTextField.getText();

		searchResultLabel.setText(Localization.getString(Strings.UI_PAD_SEARCH_NO_RESULTS));
		matchingPadIds.clear();
		matchingPageIds.clear();
		active = false;

		if(project == null || text == null || text.isBlank())
		{
			applyVisualState();
			return;
		}

		active = true;
		final String query = text.trim().toLowerCase();
		int matchCount = 0;
		int pageCount = 0;

		for(Page page : project.getPages())
		{
			boolean pageHasMatch = false;
			for(Pad pad : page.getPads())
			{
				final String name = pad.getName();
				if(name != null && name.toLowerCase().contains(query))
				{
					matchCount++;
					pageHasMatch = true;
					matchingPadIds.add(pad.getId());
				}
			}

			if(pageHasMatch)
			{
				pageCount++;
				matchingPageIds.add(page.getId());
			}
		}

		if(matchCount > 0)
		{
			searchResultLabel.setText(Localization.getString(Strings.UI_PAD_SEARCH_RESULT, matchCount, pageCount));
		}
		applyVisualState();
	}

	void applyVisualState()
	{
		for(PadView padView : padViews)
		{
			final ClientPadController padController = padView.getPadController();
			final Pad pad = padController == null ? null : padController.getPad();
			final boolean isMatch = pad != null && matchingPadIds.contains(pad.getId());
			setDimmed(padView.getRootNode(), active && !isMatch);
		}

		for(Node node : pageButtons.getChildren())
		{
			if(node.getUserData() instanceof Page page)
			{
				setDimmed(node, active && !matchingPageIds.contains(page.getId()));
			}
		}
	}

	private void setDimmed(Node node, boolean dimmed)
	{
		node.getStyleClass().remove(SEARCH_DIMMED_STYLECLASS);
		if(dimmed)
		{
			node.getStyleClass().add(SEARCH_DIMMED_STYLECLASS);
		}
	}

	private void onKeyPressed(KeyEvent event)
	{
		if(event.getCode() == KeyCode.ESCAPE && root.isVisible())
		{
			event.consume();
			close();
			return;
		}

		if(undoMenuItem.getAccelerator().match(event) && !undoMenuItem.isDisable())
		{
			event.consume();
			undoMenuItem.fire();
			return;
		}

		if(redoMenuItem.getAccelerator().match(event) && !redoMenuItem.isDisable())
		{
			event.consume();
			redoMenuItem.fire();
		}
	}
}
