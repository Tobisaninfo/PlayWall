package de.tobias.playwall.client.domain.midi.device.launchpad;

import de.thecodelabs.midi.mapping.action.ActionHandlerResolver;
import de.thecodelabs.midi.mapping.input.MidiInputKey;
import de.thecodelabs.midi.midi.Midi;
import de.tobias.playwall.client.appcontext.AppContextHolder;
import de.tobias.playwall.client.domain.mapping.action.GlobalVolumeAction;
import de.tobias.playwall.client.domain.mapping.action.PadAction;
import de.tobias.playwall.client.domain.mapping.action.PageAction;
import de.tobias.playwall.client.domain.midi.feedback.DefaultFeedbackState;
import de.tobias.playwall.client.domain.pad.PadStatus;
import de.tobias.playwall.client.domain.project.ClientProjectController;
import de.tobias.playwall.client.domain.project.Project;
import de.tobias.playwall.utils.AbstractTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class LPFeedbackValueWriterTest extends AbstractTest
{
	private Project project;

	private ClientProjectController controller;

	private ActionHandlerResolver actionHandlerResolver;

	private Midi midi;

	@BeforeEach
	void init()
	{
		project = loadProject("projects/project_1.json");
		controller = AppContextHolder.getInstance().get(ClientProjectController.class);
		controller.loadProject(project);

		actionHandlerResolver = AppContextHolder.getInstance().get(ActionHandlerResolver.class);
		midi = Mockito.mock(Midi.class);
	}

	// Pad

	@Test
	void testComputeWithAutoColorModeForPadAction()
	{
		controller.getPadController(UUID.fromString("fc427184-2e55-4734-8148-5fb657963616")).setStatus(PadStatus.READY);

		final MidiInputKey midiKey = new MidiInputKey((byte) 81, Map.of(DefaultFeedbackState.NORMAL, new LPFeedbackValue(10), DefaultFeedbackState.ACTIVE, new LPFeedbackValue(8)));
		final PadAction action = new PadAction(PadAction.PadActionMode.PLAY_STOP, null, 0, true);
		project.getMetadata().getActiveMapping().addInputKeyWithAction(midiKey, action);

		final LPFeedbackValueWriter writer = new LPFeedbackValueWriter(midi, actionHandlerResolver);
		final Byte result = writer.computeFeedback(midiKey, action, (LPFeedbackValue) midiKey.getFeedbackValueForState(actionHandlerResolver.resolve(action).getCurrentState(action)));

		assertThat(result).isEqualTo((byte) 3);
	}

	@Test
	void testComputeWithoutAutoColorModeForPadAction()
	{
		controller.getPadController(UUID.fromString("fc427184-2e55-4734-8148-5fb657963616")).setStatus(PadStatus.READY);

		final MidiInputKey midiKey = new MidiInputKey((byte) 81, Map.of(DefaultFeedbackState.NORMAL, new LPFeedbackValue(10), DefaultFeedbackState.ACTIVE, new LPFeedbackValue(8)));
		final PadAction action = new PadAction(PadAction.PadActionMode.PLAY_STOP, null, 0, false);
		project.getMetadata().getActiveMapping().addInputKeyWithAction(midiKey, action);

		final LPFeedbackValueWriter writer = new LPFeedbackValueWriter(midi, actionHandlerResolver);
		final Byte result = writer.computeFeedback(midiKey, action, (LPFeedbackValue) midiKey.getFeedbackValueForState(actionHandlerResolver.resolve(action).getCurrentState(action)));

		assertThat(result).isEqualTo((byte) 10);
	}

	// Page

	// Page action jump to 0, current page 1, auto mode enabled
	@Test
	void testComputeWithAutoColorModeForPageActionJump()
	{
		controller.setCurrentPageIndex(1);

		final MidiInputKey midiKey = new MidiInputKey((byte) 81, Map.of(DefaultFeedbackState.NORMAL, new LPFeedbackValue(10), DefaultFeedbackState.ACTIVE, new LPFeedbackValue(8)));
		final PageAction action = new PageAction(PageAction.PageActionMode.JUMP, 0, true);
		project.getMetadata().getActiveMapping().addInputKeyWithAction(midiKey, action);

		final LPFeedbackValueWriter writer = new LPFeedbackValueWriter(midi, actionHandlerResolver);
		final Byte result = writer.computeFeedback(midiKey, action, (LPFeedbackValue) midiKey.getFeedbackValueForState(actionHandlerResolver.resolve(action).getCurrentState(action)));

		assertThat(result).isEqualTo((byte) 3);
	}

	// Page action jump to 0, current page 1, auto mode disabled
	@Test
	void testComputeWithoutAutoColorModeForPageActionJump()
	{
		controller.setCurrentPageIndex(1);

		final MidiInputKey midiKey = new MidiInputKey((byte) 81, Map.of(DefaultFeedbackState.NORMAL, new LPFeedbackValue(10), DefaultFeedbackState.ACTIVE, new LPFeedbackValue(8)));
		final PageAction action = new PageAction(PageAction.PageActionMode.JUMP, 0, false);
		project.getMetadata().getActiveMapping().addInputKeyWithAction(midiKey, action);

		final LPFeedbackValueWriter writer = new LPFeedbackValueWriter(midi, actionHandlerResolver);
		final Byte result = writer.computeFeedback(midiKey, action, (LPFeedbackValue) midiKey.getFeedbackValueForState(actionHandlerResolver.resolve(action).getCurrentState(action)));

		assertThat(result).isEqualTo((byte) 10);
	}

	// Page action jump to 0, current page 0, auto mode enabled
	@Test
	void testComputeWithAutoColorModeForPageActionJumpCurrentPage()
	{
		controller.setCurrentPageIndex(0);

		final MidiInputKey midiKey = new MidiInputKey((byte) 81, Map.of(DefaultFeedbackState.NORMAL, new LPFeedbackValue(10), DefaultFeedbackState.ACTIVE, new LPFeedbackValue(8)));
		final PageAction action = new PageAction(PageAction.PageActionMode.JUMP, 0, true);
		project.getMetadata().getActiveMapping().addInputKeyWithAction(midiKey, action);

		final LPFeedbackValueWriter writer = new LPFeedbackValueWriter(midi, actionHandlerResolver);
		final Byte result = writer.computeFeedback(midiKey, action, (LPFeedbackValue) midiKey.getFeedbackValueForState(actionHandlerResolver.resolve(action).getCurrentState(action)));

		assertThat(result).isEqualTo((byte) 5);
	}

	// Page action jump to 0, current page 0, auto mode disabled
	@Test
	void testComputeWithoutAutoColorModeForPageActionJumpCurrentPage()
	{
		controller.setCurrentPageIndex(0);

		final MidiInputKey midiKey = new MidiInputKey((byte) 81, Map.of(DefaultFeedbackState.NORMAL, new LPFeedbackValue(10), DefaultFeedbackState.ACTIVE, new LPFeedbackValue(8)));
		final PageAction action = new PageAction(PageAction.PageActionMode.JUMP, 0, false);
		project.getMetadata().getActiveMapping().addInputKeyWithAction(midiKey, action);

		final LPFeedbackValueWriter writer = new LPFeedbackValueWriter(midi, actionHandlerResolver);
		final Byte result = writer.computeFeedback(midiKey, action, (LPFeedbackValue) midiKey.getFeedbackValueForState(actionHandlerResolver.resolve(action).getCurrentState(action)));

		assertThat(result).isEqualTo((byte) 8);
	}

	// Page action previous to 0, current page 0, auto mode not supported
	@Test
	void testComputeWithoutAutoColorModeForPageActionPrevious()
	{
		final MidiInputKey midiKey = new MidiInputKey((byte) 81, Map.of(DefaultFeedbackState.NORMAL, new LPFeedbackValue(10)));
		final PageAction action = new PageAction(PageAction.PageActionMode.PREVIOUS, 0, true);
		project.getMetadata().getActiveMapping().addInputKeyWithAction(midiKey, action);

		final LPFeedbackValueWriter writer = new LPFeedbackValueWriter(midi, actionHandlerResolver);
		final Byte result = writer.computeFeedback(midiKey, action, (LPFeedbackValue) midiKey.getFeedbackValueForState(actionHandlerResolver.resolve(action).getCurrentState(action)));

		assertThat(result).isEqualTo((byte) 10);
	}

	// Global volume

	@Test
	void testComputeWithoutAutoColorModeForGlobalVolumeAction()
	{
		final MidiInputKey midiKey = new MidiInputKey((byte) 81, Map.of(DefaultFeedbackState.NORMAL, new LPFeedbackValue(10)));
		final GlobalVolumeAction action = new GlobalVolumeAction(GlobalVolumeAction.VolumeChangeMode.DECREASE, GlobalVolumeAction.VolumeChangeDelta.FIVE);
		project.getMetadata().getActiveMapping().addInputKeyWithAction(midiKey, action);

		final LPFeedbackValueWriter writer = new LPFeedbackValueWriter(midi, actionHandlerResolver);
		final Byte result = writer.computeFeedback(midiKey, action, (LPFeedbackValue) midiKey.getFeedbackValueForState(actionHandlerResolver.resolve(action).getCurrentState(action)));

		assertThat(result).isEqualTo((byte) 10);
	}
}