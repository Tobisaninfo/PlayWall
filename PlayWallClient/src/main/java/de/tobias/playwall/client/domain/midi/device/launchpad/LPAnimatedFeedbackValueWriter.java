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
import de.tobias.playwall.client.domain.midi.feedback.DefaultFeedbackState;
import de.tobias.playwall.client.view.style.color.ModernColor;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class LPAnimatedFeedbackValueWriter implements FeedbackValueWriter<MidiInputKey, LPAnimatedFeedbackValue, Byte>
{
	private final Midi midi;
	private final ActionHandlerResolver actionHandlerResolver;

	@Override
	public Byte computeFeedback(MidiInputKey key, Action action, LPAnimatedFeedbackValue value)
	{
		if(value.isFlashing())
		{
			final LPFeedbackValue activeFeedbackValue = (LPFeedbackValue) key.getFeedbackValueForState(DefaultFeedbackState.ACTIVE);

			int feedbackValue = activeFeedbackValue.getValue();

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
		return null;
	}

	@Override
	public void writeFeedback(MidiInputKey key, Byte value)
	{
		if(value != null)
		{
			midi.getDevice().sendMidiMessage(new MidiMessage(MidiMessageType.NOTE_ON, (byte) LPMKBase.FEEDBACK_PULSE, key.value(), value));
		}
	}
}
