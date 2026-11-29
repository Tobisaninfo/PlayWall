package de.tobias.playwall.client.domain.project.view.main;

import de.tobias.playwall.client.AbstractViewControllerTest;
import de.tobias.playwall.client.appcontext.AppContext;
import de.tobias.playwall.client.appcontext.AppContextHolder;
import de.tobias.playwall.client.domain.page.Page;
import de.tobias.playwall.client.domain.project.Project;
import de.tobias.playwall.client.net.Client;
import de.tobias.playwall.client.net.PlayWallApiException;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.Start;
import org.testfx.util.WaitForAsyncUtils;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class MainViewControllerPadSearchTest extends AbstractViewControllerTest
{
	private AppContext context;

	private MainViewController mainViewController;
	private Stage stage;

	private Project project;
	private final Client client = mock(Client.class);

	@Start
	private void start(Stage stage)
	{
		this.stage = stage;
		context = AppContextHolder.getInstance();
		context.registerLazy(Stage.class, _ -> stage);

		context.registerLazySingleton(Client.class, _ -> client);

		project = loadProject("projects/project_1_smaller.json");
		project.getPage(1).getPad(0).setName("Test Pad 2");
	}

	private void showMainView()
	{
		Platform.runLater(() -> {
			mainViewController = context.get(MainViewController.class);
			mainViewController.showProject(project);
			mainViewController.showLoadingOverlay(false);
			stage.show();
		});
		WaitForAsyncUtils.waitForFxEvents();
	}

	private void openSearchBar(FxRobot robot)
	{
		robot.clickOn(robot.lookup(".menu").lookup("Bearbeiten").queryLabeled());
		robot.clickOn(robot.lookup(".menu-item").lookup("Kacheln suchen").queryLabeled());
	}

	private Node getPageButton(Page page)
	{
		return mainViewController.getPageButtons().getChildren().stream()
				.filter(node -> page.equals(node.getUserData()))
				.findFirst()
				.orElseThrow();
	}

	@Test
	void testSearchResults(FxRobot robot)
	{
		showMainView();
		openSearchBar(robot);

		assertThat(mainViewController.getPadSearchResultLabel().getText()).isEqualTo("keine Treffer");

		robot.clickOn(mainViewController.getPadSearchTextField());
		robot.write("test");

		assertThat(mainViewController.getPadSearchResultLabel().getText()).isEqualTo("2 Treffer auf 2 Seiten");

		Platform.runLater(() -> mainViewController.getPadSearchTextField().clear());
		WaitForAsyncUtils.waitForFxEvents();
		assertThat(mainViewController.getPadSearchResultLabel().getText()).isEqualTo("keine Treffer");

		robot.write("unbekannt");
		assertThat(mainViewController.getPadSearchResultLabel().getText()).isEqualTo("keine Treffer");
	}

	@Test
	void testControlZInSearchBarPerformsUndo(FxRobot robot) throws PlayWallApiException
	{
		showMainView();
		mainViewController.getUndoMenuItem().setDisable(false);
		openSearchBar(robot);

		robot.write("Test");
		robot.push(KeyCode.CONTROL, KeyCode.Z);

		verify(client).undo();
		assertThat(mainViewController.getPadSearchTextField().getText()).isEqualTo("Test");
	}

	@Test
	void testControlShiftZInSearchBarPerformsRedo(FxRobot robot) throws PlayWallApiException
	{
		showMainView();
		mainViewController.getRedoMenuItem().setDisable(false);
		openSearchBar(robot);

		robot.write("Test");
		robot.push(KeyCode.CONTROL, KeyCode.SHIFT, KeyCode.Z);

		verify(client).redo();
		assertThat(mainViewController.getPadSearchTextField().getText()).isEqualTo("Test");
	}

	@Test
	void testSearchDimsNonMatchingPadsAndPages(FxRobot robot)
	{
		showMainView();
		openSearchBar(robot);

		robot.write("Pad 2");

		assertThat(mainViewController.getPadSearchResultLabel().getText()).isEqualTo("1 Treffer auf 1 Seiten");
		assertThat(mainViewController.getPadViewForPadId(project.getPage(0).getPad(0).getId()).getRootNode().getOpacity()).isEqualTo(0.5);
		assertThat(getPageButton(project.getPage(0)).getOpacity()).isEqualTo(0.5);
		assertThat(getPageButton(project.getPage(1)).getOpacity()).isEqualTo(1.0);

		Platform.runLater(() -> mainViewController.showPage(1));
		WaitForAsyncUtils.waitForFxEvents();

		assertThat(mainViewController.getPadViewForPadId(project.getPage(1).getPad(0).getId()).getRootNode().getOpacity()).isEqualTo(1.0);
		assertThat(mainViewController.getPadViewForPadId(project.getPage(1).getPad(1).getId()).getRootNode().getOpacity()).isEqualTo(0.5);
	}

	@Test
	void testCloseSearchRestoresOpacity(FxRobot robot)
	{
		showMainView();
		openSearchBar(robot);

		robot.write("Pad 2");
		assertThat(mainViewController.getPadViewForPadId(project.getPage(0).getPad(0).getId()).getRootNode().getOpacity()).isEqualTo(0.5);
		assertThat(getPageButton(project.getPage(0)).getOpacity()).isEqualTo(0.5);

		robot.clickOn(mainViewController.getPadSearchCloseButton());

		assertThat(mainViewController.getPadViewForPadId(project.getPage(0).getPad(0).getId()).getRootNode().getOpacity()).isEqualTo(1.0);
		assertThat(getPageButton(project.getPage(0)).getOpacity()).isEqualTo(1.0);
		assertThat(getPageButton(project.getPage(1)).getOpacity()).isEqualTo(1.0);
	}
}
