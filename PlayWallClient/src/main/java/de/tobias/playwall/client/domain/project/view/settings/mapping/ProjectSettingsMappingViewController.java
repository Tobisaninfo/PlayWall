package de.tobias.playwall.client.domain.project.view.settings.mapping;

import de.thecodelabs.midi.mapping.Mapping;
import de.thecodelabs.midi.mapping.MappingRegistry;
import de.thecodelabs.midi.mapping.action.Action;
import de.thecodelabs.midi.mapping.feedback.FeedbackState;
import de.thecodelabs.midi.mapping.input.InputKey;
import de.thecodelabs.midi.mapping.input.KeyboardInputKey;
import de.thecodelabs.midi.mapping.input.MidiInputKey;
import de.thecodelabs.midi.midi.Midi;
import de.thecodelabs.midi.midi.message.MidiMessageListener;
import de.thecodelabs.utils.ui.Alerts;
import de.thecodelabs.utils.ui.icon.FontAwesomeType;
import de.thecodelabs.utils.ui.icon.FontIcon;
import de.thecodelabs.utils.util.Localization;
import de.tobias.playwall.client.Strings;
import de.tobias.playwall.client.appcontext.AppContextHolder;
import de.tobias.playwall.client.appcontext.InjectConstructor;
import de.tobias.playwall.client.appcontext.ViewController;
import de.tobias.playwall.client.domain.mapping.KeyNameLocalizer;
import de.tobias.playwall.client.domain.mapping.action.ActionDescription;
import de.tobias.playwall.client.domain.mapping.action.ActionSettingsViewController;
import de.tobias.playwall.client.domain.mapping.action.ActionStringify;
import de.tobias.playwall.client.domain.midi.MidiCoordinator;
import de.tobias.playwall.client.domain.midi.MidiListenerPriority;
import de.tobias.playwall.client.domain.midi.event.MidiDeviceSelected;
import de.tobias.playwall.client.domain.project.ClientProjectController;
import de.tobias.playwall.client.domain.project.view.settings.BaseProjectSettingsViewController;
import de.tobias.playwall.client.domain.project.view.settings.InputKeyLocalizer;
import de.tobias.playwall.client.domain.project.view.settings.mapping.cell.InputKeyCell;
import de.tobias.playwall.client.domain.project.view.settings.mapping.cell.MidiDeviceInfoCell;
import de.tobias.playwall.client.domain.project.view.settings.mapping.cell.MidiDeviceInfoCell.MidiDeviceInfoCellData;
import de.tobias.playwall.client.event.UpdateMessageEventHandler;
import de.tobias.playwall.client.net.FluentClient;
import de.tobias.playwall.client.view.components.PlayWallButton;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Modality;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

/**
 * Viewcontroller for the mapping page in the project settings dialog.
 */
@Slf4j
@SuppressWarnings("java:S110")
@ViewController(path = "de/tobias/playwall/client/view/settings/project", view = "ProjectSettingsMappingPageView", applyToStage = false)
public class ProjectSettingsMappingViewController extends BaseProjectSettingsViewController
{
	private static class InputKeyComparator implements Comparator<InputKey>
	{
		@Override
		public int compare(InputKey o1, InputKey o2)
		{
			return InputKeyLocalizer.localize(o1).compareTo(InputKeyLocalizer.localize(o2));
		}
	}

	private record ActionTab(Tab tab, int order, ActionSettingsViewController actionSettingsViewController,
							 List<? extends FeedbackState> feedbackStates)
	{
	}

	@FXML
	@Getter(AccessLevel.PACKAGE)
	private ListView<InputKey> mappingListView;
	@FXML
	@Getter(AccessLevel.PACKAGE)
	private TabPane actionTabs;

	@FXML
	private ComboBox<MidiDeviceInfoCellData> midiDeviceComboBox;

	@FXML
	@Getter(AccessLevel.PACKAGE)
	private TextField searchTextField;

	@FXML
	@Getter(AccessLevel.PACKAGE)
	private MenuButton searchByKeyButton;

	@FXML
	@Getter(AccessLevel.PACKAGE)
	private PlayWallButton searchByKeyClearButton;

	@FXML
	@Getter(AccessLevel.PACKAGE)
	private Label searchByKeyLabel;

	@FXML
	@Getter(AccessLevel.PACKAGE)
	private PlayWallButton keyboardAddButton;
	@FXML
	private PlayWallButton midiAddButton;

	private final ClientProjectController projectController;
	private final UpdateMessageEventHandler eventHandler;
	private final MidiCoordinator midiCoordinator;
	private final Midi midi;
	private final MappingRegistry mappingRegistry;

	private final Map<Class<? extends Action>, ActionTab> actionTabMap = FXCollections.observableHashMap();
	private final ObservableList<InputKey> inputKeyList = FXCollections.observableArrayList();

	private final ProjectSettingsMappingPageListener projectSettingsMappingPageListener = new ProjectSettingsMappingPageListener(this);

	private InputKey searchKey;

	private boolean updatingActionTabs;
	private InputKey activeSettingsKey;

	private Map<UUID, Mapping> mappings;
	private UUID selectedMapping;

	private final MidiMessageListener midiMessageListener;

	@InjectConstructor
	public ProjectSettingsMappingViewController(FluentClient client, UpdateMessageEventHandler eventHandler, ClientProjectController projectController, MidiCoordinator midiCoordinator, Midi midi, MappingRegistry mappingRegistry)
	{
		super(client);
		this.projectController = projectController;
		this.eventHandler = eventHandler;
		this.midiCoordinator = midiCoordinator;
		this.midi = midi;
		this.mappingRegistry = mappingRegistry;

		this.midiMessageListener = midiMessage -> {
			final MidiInputKey key = new MidiInputKey(midiMessage.getPayload()[0]);
			Platform.runLater(() -> {
				if(inputKeyList.contains(key))
				{
					mappingListView.getSelectionModel().select(key);
				}
			});
			midiMessage.consume();
		};
	}

	@Override
	protected void init()
	{
		super.init();

		searchByKeyButton.setGraphic(new FontIcon(FontAwesomeType.MAGNIFYING_GLASS_SOLID));

		mappingListView.setCellFactory(_ -> new InputKeyCell(projectController.getProject(), key -> {
			final Mapping mapping = getActiveMapping();
			return mapping == null ? null : mapping.getAction(key);
		}, this::onInputKeyDeleted));
		mappingListView.getSelectionModel().selectedItemProperty()
				.addListener((_, oldValue, newValue) -> onInputKeySelected(oldValue, newValue));

		actionTabs.disableProperty().bind(mappingListView.getSelectionModel().selectedItemProperty().isNull());
		actionTabs.getSelectionModel().selectedItemProperty().addListener((_, _, newValue) -> onTabChanged(newValue));

		midiDeviceComboBox.getItems().add(new MidiDeviceInfoCellData(null, null, false));
		midiDeviceComboBox.getItems().addAll(midiCoordinator.getMidiDevices().stream().map(device -> new MidiDeviceInfoCellData(device.name(), device, false)).toList());
		midiDeviceComboBox.setCellFactory(_ -> new MidiDeviceInfoCell());
		midiDeviceComboBox.setButtonCell(new MidiDeviceInfoCell());
		midiDeviceComboBox.getSelectionModel().selectedItemProperty().addListener((_, _, newValue) -> {
			try
			{
				if(newValue.isError())
				{
					return;
				}
				eventHandler.fireEvent(new MidiDeviceSelected(newValue.deviceName()));
			}
			catch(RuntimeException e)
			{
				final Alert alert = Alerts.getInstance().createAlert(Alert.AlertType.ERROR,
						Localization.getString(Strings.UI_ERRORS_MIDI_DEVICE_ERRORS_TITLE),
						Localization.getString(Strings.UI_ERRORS_MIDI_DEVICE_ERRORS_MESSAGE, newValue.deviceName()));
				if(getParent().getParent() != null)
				{
					alert.initOwner(getParent().getParent().getScene().getWindow());
				}
				alert.initModality(Modality.WINDOW_MODAL);
				alert.showAndWait();
				throw new RuntimeException(e);
			}
		});

		mappingListView.setItems(inputKeyList);
		searchTextField.textProperty().addListener((_, _, newValue) ->
		{
			if(newValue != null && !newValue.isBlank())
			{
				onSearchByKeyClear();
			}
			rebuildInputListView();
		});

		for(Class<? extends Action> action : mappingRegistry.getRegisteredActions())
		{
			final ActionDescription actionDescription = action.getAnnotation(ActionDescription.class);
			final ActionSettingsViewController controller = AppContextHolder.getInstance().get(actionDescription.settingsViewController());
			final Tab tab = new Tab(Localization.getString(actionDescription.nameKey()), controller.getParent());

			final ActionTab actionTab = new ActionTab(tab, actionDescription.order(), controller, List.of(actionDescription.feedbackTypes()));
			tab.setUserData(actionTab);
			actionTabMap.put(action, actionTab);
		}

		actionTabMap.values().stream().sorted(Comparator.comparingInt(tab -> tab.order))
				.forEach(tab -> actionTabs.getTabs().add(tab.tab));

		eventHandler.registerListener(projectSettingsMappingPageListener);
	}

	@Override
	public void initParameter(Param parameter)
	{
		this.isValidProperty.set(true);

		// Preselect the midi device or create shallow error device, if not present
		final String selectedMidiDevice = parameter.getProjectMetadata().getMidiDevice();
		midiDeviceComboBox.getItems().stream()
				.filter(deviceData -> Objects.equals(selectedMidiDevice, deviceData.deviceName()))
				.findFirst().ifPresentOrElse(midiDeviceComboBox.getSelectionModel()::select, () -> {
					final MidiDeviceInfoCellData data = new MidiDeviceInfoCellData(selectedMidiDevice, null, true);
					midiDeviceComboBox.getItems().addLast(data);
					midiDeviceComboBox.getSelectionModel().select(data);
				});

		// Copy mappings from the project. Do not edit the original object, otherwise changes won't be discarded on settings cancel action
		mappings = new HashMap<>();
		for(Map.Entry<UUID, Mapping> entry : parameter.getProjectMetadata().getMappings().entrySet())
		{
			mappings.put(entry.getKey(), entry.getValue().copy());
		}

		selectedMapping = parameter.getProjectMetadata().getSelectedMapping();

		if(mappings.isEmpty())
		{
			mappings.put(UUID.randomUUID(), new Mapping());
			selectedMapping = mappings.keySet().iterator().next();
		}
		if(selectedMapping == null)
		{
			selectedMapping = mappings.keySet().iterator().next();
		}

		final InputKey selectedItem = mappingListView.getSelectionModel().getSelectedItem();
		mappingListView.getSelectionModel().select(null);
		rebuildInputListView();
		mappingListView.getSelectionModel().select(selectedItem);
	}

	@Override
	public void applySettings(Param param)
	{
		final Mapping activeMapping = getActiveMapping();
		if(activeMapping == null)
		{
			return;
		}
		final InputKey selectedKey = getSelectedKey();

		if(selectedKey == activeSettingsKey)
		{
			final Action action = activeMapping.getAction(selectedKey);
			final ActionTab actionTab = (ActionTab) actionTabs.getSelectionModel().getSelectedItem().getUserData();
			actionTab.actionSettingsViewController.applySettings(action);
			actionTab.actionSettingsViewController.applySettingsForFeedbackValues(selectedKey, action, actionTab.feedbackStates);
		}

		param.getProjectMetadata().setMidiDevice(Optional.ofNullable(midiDeviceComboBox.getSelectionModel().getSelectedItem())
				.map(MidiDeviceInfoCellData::deviceName)
				.orElse(null));
		param.getProjectMetadata().setMappings(mappings);
		param.getProjectMetadata().setSelectedMapping(selectedMapping);
	}

	@Override
	public void cleanup()
	{
		// Nothing to do
	}

	// Container Event Handler

	@Override
	protected void onPageShown()
	{
		if(midi.getDevice() != null)
		{
			midi.getDevice().getPublisher().addMidiListener(midiMessageListener, MidiListenerPriority.MAPPING_LIST);

			updateHighlightOfSelectedKey(getActiveMapping());
		}
	}

	@Override
	protected void onPageHidden()
	{
		if(midi.getDevice() != null)
		{
			midi.getDevice().getPublisher().removeMidiListener(midiMessageListener);

			stopHighlightingOfSelectedKey(getActiveMapping());
		}
	}

	// Event Handler

	@FXML
	private void onKeyboardAdd()
	{
		final Mapping mapping = getActiveMapping();
		if(mapping == null)
		{
			return;
		}

		final KeyboardInputDialog dialog = AppContextHolder.getInstance().get(KeyboardInputDialog.class);
		final Optional<KeyboardInputKey> result = dialog.showAndWait(new AbstractInputKeyDialog.Param(mapping, false), getContainingWindow());
		result.ifPresent(key -> {
			mapping.addInputKeyWithAction(key, null);
			rebuildInputListView();
			mappingListView.getSelectionModel().select(key);
		});
	}

	@FXML
	private void onMidiAdd()
	{
		final Mapping mapping = getActiveMapping();
		if(mapping == null)
		{
			return;
		}

		final MidiInputDialog dialog = AppContextHolder.getInstance().get(MidiInputDialog.class);
		final Optional<MidiInputKey> result = dialog.showAndWait(new AbstractInputKeyDialog.Param(mapping, false), getContainingWindow());
		result.ifPresent(key -> {
			mapping.addInputKeyWithAction(key, null);
			rebuildInputListView();
			mappingListView.getSelectionModel().select(key);
		});
	}

	@FXML
	private void onSearchByKeyboard()
	{
		final KeyboardInputDialog dialog = AppContextHolder.getInstance().get(KeyboardInputDialog.class);
		final Optional<KeyboardInputKey> result = dialog.showAndWait(new AbstractInputKeyDialog.Param(getActiveMapping(), true), getContainingWindow());
		result.ifPresent(key ->
		{
			searchTextField.clear();

			searchKey = key;
			searchByKeyLabel.setText(KeyNameLocalizer.getKeyName(key.code()));
			searchByKeyLabel.setVisible(true);
			searchByKeyClearButton.setVisible(true);
			rebuildInputListView();
		});
	}

	@FXML
	private void onSearchByMidi()
	{
		final MidiInputDialog dialog = AppContextHolder.getInstance().get(MidiInputDialog.class);
		final Optional<MidiInputKey> result = dialog.showAndWait(new AbstractInputKeyDialog.Param(getActiveMapping(), true), getContainingWindow());
		result.ifPresent(key ->
		{
			searchTextField.clear();

			searchKey = key;
			searchByKeyLabel.setText(Byte.toString(key.value()));
			searchByKeyLabel.setVisible(true);
			searchByKeyClearButton.setVisible(true);
			rebuildInputListView();
		});
	}

	@FXML
	private void onSearchByKeyClear()
	{
		searchKey = null;
		searchByKeyLabel.setText(null);
		searchByKeyLabel.setVisible(false);
		searchByKeyClearButton.setVisible(false);
		rebuildInputListView();
	}

	private InputKey getSelectedKey()
	{
		return mappingListView.getSelectionModel().getSelectedItem();
	}

	private void onTabChanged(Tab newTab)
	{
		if(newTab == null || updatingActionTabs)
		{
			return;
		}

		final Mapping mapping = getActiveMapping();
		if(mapping == null)
		{
			return;
		}

		final InputKey selectedKey = getSelectedKey();

		final ActionTab actionTab = (ActionTab) newTab.getUserData();
		final Action newAction = actionTab.actionSettingsViewController.createNewAction();
		mapping.addInputKeyWithAction(selectedKey, newAction);
		actionTab.actionSettingsViewController.initSettings(newAction);
		actionTab.actionSettingsViewController.createFeedbackValueViews(selectedKey, newAction, actionTab.feedbackStates, midiCoordinator);
		activeSettingsKey = selectedKey;
		rebuildInputListView();
	}

	private void onInputKeySelected(InputKey oldValue, InputKey newValue)
	{
		final Mapping mapping = getActiveMapping();
		if(mapping == null)
		{
			return;
		}

		// Save old action
		if(oldValue != null && oldValue == activeSettingsKey)
		{
			final Action action = mapping.getAction(oldValue);
			final ActionTab oldActionTab = (ActionTab) actionTabs.getSelectionModel().getSelectedItem().getUserData();
			oldActionTab.actionSettingsViewController.applySettings(action);
			oldActionTab.actionSettingsViewController.applySettingsForFeedbackValues(oldValue, action, oldActionTab.feedbackStates);
		}

		stopHighlightingOfSelectedKey(mapping);

		// Show new action
		if(newValue != null)
		{
			final Action action = mapping.getAction(newValue);
			if(action != null)
			{
				final ActionTab newActionTab = actionTabMap.get(action.getClass());
				updatingActionTabs = true;
				try
				{
					actionTabs.getSelectionModel().select(newActionTab.tab);
				}
				finally
				{
					updatingActionTabs = false;
				}
				newActionTab.actionSettingsViewController.initSettings(action);
				newActionTab.actionSettingsViewController.createFeedbackValueViews(newValue, action, newActionTab.feedbackStates, midiCoordinator);
				activeSettingsKey = newValue;
			}
			else
			{
				// Create a new action if none exists by using the current selected tab
				final ActionTab actionTab = (ActionTab) actionTabs.getSelectionModel().getSelectedItem().getUserData();
				mapping.addInputKeyWithAction(newValue, actionTab.actionSettingsViewController.createNewAction());

				final Action newAction = mapping.getAction(newValue);
				actionTab.actionSettingsViewController.initSettings(newAction);
				actionTab.actionSettingsViewController.createFeedbackValueViews(newValue, newAction, actionTab.feedbackStates, midiCoordinator);
				activeSettingsKey = newValue;
			}

			if(newValue instanceof MidiInputKey key)
			{
				updateHighlightOfSelectedKey(key, mapping);
			}
		}
	}

	private void updateHighlightOfSelectedKey(Mapping mapping)
	{
		if(getSelectedKey() instanceof MidiInputKey key)
		{
			updateHighlightOfSelectedKey(key, mapping);
		}
		else
		{
			updateHighlightOfSelectedKey(null, mapping);
		}
	}

	private void updateHighlightOfSelectedKey(MidiInputKey key, Mapping mapping)
	{
		stopHighlightingOfSelectedKey(mapping);
		if(key != null)
		{
			midiCoordinator.lookupCustomDevice().ifPresent(device -> device.highlightKey(midi.getDevice(), key));
		}
	}

	private void stopHighlightingOfSelectedKey(Mapping mapping)
	{
		midiCoordinator.clearFeedback();
		midiCoordinator.showCurrentFeedback(mapping);
	}

	private void onInputKeyDeleted(InputKey key)
	{
		final Mapping mapping = getActiveMapping();
		if(mapping != null)
		{
			mapping.removeInputKey(key);
			rebuildInputListView();
			updateHighlightOfSelectedKey(mapping);
		}
	}

	private Mapping getActiveMapping()
	{
		if(mappings == null || selectedMapping == null)
		{
			return null;
		}
		return mappings.get(selectedMapping);
	}

	public void rebuildInputListView()
	{
		final Mapping mapping = getActiveMapping();
		if(mapping == null)
		{
			inputKeyList.clear();
			return;
		}

		final String query = searchTextField.getText();
		final List<InputKey> visibleInputKeys = mapping.getAllInputKeys().stream()
				.sorted(new InputKeyComparator())
				.filter(key -> searchKey != null ? Objects.equals(key, searchKey) : matchesSearch(key, query))
				.toList();
		inputKeyList.setAll(visibleInputKeys);
		mappingListView.refresh();
	}

	private boolean matchesSearch(InputKey key, String query)
	{
		if(query == null || query.isBlank())
		{
			return true;
		}
		final Mapping mapping = getActiveMapping();
		if(mapping == null)
		{
			return false;
		}

		final Action action = mapping.getAction(key);
		if(action == null)
		{
			return false;
		}

		if(action instanceof ActionStringify stringify)
		{
			return stringify.stringify(projectController.getProject()).toLowerCase().contains(query.toLowerCase());
		}

		return action.toString().toLowerCase().contains(query.toLowerCase());
	}
}
