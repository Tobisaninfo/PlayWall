package de.tobias.playwall.client.domain.mapping.action;

import com.fasterxml.jackson.annotation.JsonTypeName;
import de.thecodelabs.midi.mapping.action.Action;
import de.thecodelabs.utils.util.Localization;
import de.tobias.playwall.client.Strings;
import de.tobias.playwall.client.domain.midi.feedback.DefaultFeedbackState;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@JsonTypeName("page")
@ActionDescription(nameKey = Strings.UI_ACTION_PAGE_NAME, order = 2, feedbackTypes = {DefaultFeedbackState.NORMAL, DefaultFeedbackState.ACTIVE}, settingsViewController = PageActionSettingsViewController.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PageAction implements Action, AutoFeedbackColor
{
	public enum PageActionMode
	{
		PREVIOUS, NEXT, JUMP
	}

	private PageActionMode pageActionMode;
	private Integer pageNumber;
	private boolean autoColorMode;

	@Override
	public Action copy()
	{
		return new PageAction(pageActionMode, pageNumber, autoColorMode);
	}

	@Override
	public String toString()
	{
		String string = Localization.getString("PageActionMode." + pageActionMode);
		if(pageActionMode == PageActionMode.JUMP)
		{
			string += " " + (pageNumber + 1);
		}
		return string;
	}

	@Override
	public boolean supportAutoFeedback()
	{
		return pageActionMode == PageAction.PageActionMode.JUMP;
	}
}
