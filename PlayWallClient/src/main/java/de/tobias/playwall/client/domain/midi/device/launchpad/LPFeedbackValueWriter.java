package de.tobias.playwall.client.domain.midi.device.launchpad;

import de.thecodelabs.midi.mapping.action.Action;
import de.thecodelabs.midi.mapping.action.ActionHandler;
import de.thecodelabs.midi.mapping.action.ActionHandlerResolver;
import de.thecodelabs.midi.mapping.feedback.FeedbackValueWriter;
import de.thecodelabs.midi.mapping.input.MidiInputKey;
import de.thecodelabs.midi.midi.Midi;
import de.thecodelabs.midi.midi.message.MidiMessage;
import de.thecodelabs.midi.midi.message.MidiMessageType;
import de.tobias.playwall.client.domain.mapping.action.AutoFeedbackColor;
import de.tobias.playwall.client.domain.mapping.action.AutoFeedbackColorProvider;
import de.tobias.playwall.client.view.style.color.ModernColor;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class LPFeedbackValueWriter implements FeedbackValueWriter<MidiInputKey, LPFeedbackValue, Byte>
{
	private final Midi midi;
	private final ActionHandlerResolver actionHandlerResolver;

	@Override
	public Byte computeFeedback(MidiInputKey midiInputKey, Action action, LPFeedbackValue value)
	{
		int feedbackValue = value.getValue();

		if((action instanceof AutoFeedbackColor autoFeedbackColor) && autoFeedbackColor.isAutoColorMode())
		{
			final ActionHandler actionHandler = actionHandlerResolver.resolve(action);
			if(actionHandler instanceof AutoFeedbackColorProvider colorProvider)
			{
				final ModernColor color = colorProvider.getActiveColor(action);
				if(color != null)
				{
					feedbackValue = LPColor.fromModernColor(color).getMidiValue();
				}
			}
		}
		return (byte) feedbackValue;
	}

	@Override
	public void writeFeedback(MidiInputKey key, Byte feedbackValue)
	{
		midi.getDevice().sendMidiMessage(new MidiMessage(MidiMessageType.NOTE_ON, (byte) LPMKBase.FEEDBACK_LIGHT, key.value(), feedbackValue));
	}
}
