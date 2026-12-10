package de.tobias.playwall.client.domain.midi.device.launchpad;

import de.thecodelabs.midi.mapping.feedback.FeedbackState;
import de.thecodelabs.midi.mapping.feedback.FeedbackValue;
import de.thecodelabs.midi.mapping.input.MidiInputKey;
import de.thecodelabs.midi.midi.device.MidiDevice;
import de.thecodelabs.midi.midi.message.MidiMessage;
import de.thecodelabs.midi.midi.message.MidiMessageType;
import de.tobias.playwall.client.domain.midi.device.CustomMidiDevice;
import de.tobias.playwall.client.domain.midi.feedback.DefaultFeedbackState;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public abstract class LPMKBase extends CustomMidiDevice
{
	static final int FEEDBACK_LIGHT = 0;
	static final int FEEDBACK_FLASH = 1;
	static final int FEEDBACK_PULSE = 2;

	@Override
	public Class<? extends FeedbackValue> supportedFeedbackValueForState(FeedbackState state)
	{
		if(state == DefaultFeedbackState.NORMAL || state == DefaultFeedbackState.ACTIVE)
		{
			return LPFeedbackValue.class;
		}
		else if(state == DefaultFeedbackState.WARNING)
		{
			return LPAnimatedFeedbackValue.class;
		}
		return null;
	}

	@Override
	public void highlightKey(MidiDevice midiDevice, MidiInputKey key)
	{
		midiDevice.sendMidiMessage(new MidiMessage(MidiMessageType.NOTE_ON, (byte) LPMKBase.FEEDBACK_LIGHT, key.value(), (byte) 0));
		midiDevice.sendMidiMessage(new MidiMessage(MidiMessageType.NOTE_ON, (byte) LPMKBase.FEEDBACK_FLASH, key.value(), (byte) 3));
	}

	@Override
	public void onFeedbackClear(MidiDevice midiDevice)
	{
		final int maxMainKeyNumber = 89;

		for(byte i = 11; i <= maxMainKeyNumber; i++)
		{
			midiDevice.sendMidiMessage(new MidiMessage(MidiMessageType.NOTE_ON, i, (byte) 0));
		}

		// Obere Reihe an Tasten
		final int liveKeyMin = 91;
		final int liveKeyMax = 98;

		for(byte i = liveKeyMin; i <= liveKeyMax; i++)
		{
			midiDevice.sendMidiMessage(new MidiMessage(MidiMessageType.CONTROL_CHANGE, i, (byte) 0));
		}
	}

	@Override
	public void onFeedbackClearForKey(MidiDevice midiDevice, MidiInputKey key)
	{
		final byte note = key.value();

		if(note < 91)
		{
			midiDevice.sendMidiMessage(new MidiMessage(MidiMessageType.NOTE_ON, note, (byte) 0));
		}
		else
		{
			midiDevice.sendMidiMessage(new MidiMessage(MidiMessageType.CONTROL_CHANGE, note, (byte) 0));
		}
	}
}
