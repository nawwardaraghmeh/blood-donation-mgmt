package ast.blood.donation.mgmt.view.swing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

import javax.swing.DefaultListModel;

import org.assertj.swing.annotation.GUITest;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.core.matcher.JLabelMatcher;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.fixture.JButtonFixture;
import org.assertj.swing.fixture.JTextComponentFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import ast.blood.donation.mgmt.controller.BloodMGMTController;
import ast.blood.donation.mgmt.model.BloodUnit;
import ast.blood.donation.mgmt.model.Reservation;

@RunWith(GUITestRunner.class)
public class BloodMGMTSwingViewTest extends AssertJSwingJUnitTestCase {

	private static final int TIMEOUT = 5000;

	private FrameFixture window;
	private BloodMGMTSwingView bloodMGMTSwingView;

	@Mock
	private BloodMGMTController bloodMGMTController;

	private AutoCloseable closeable;

	@Override
	protected void onSetUp() {
		closeable = MockitoAnnotations.openMocks(this);

		GuiActionRunner.execute(() -> {
			bloodMGMTSwingView = new BloodMGMTSwingView();
			bloodMGMTSwingView.setBloodMGMTController(bloodMGMTController);
			return bloodMGMTSwingView;
		});

		window = new FrameFixture(robot(), bloodMGMTSwingView);
		window.show();
	}

	@Override
	protected void onTearDown() throws Exception {
		closeable.close();
	}

	@Test
	@GUITest
	public void testControlsInitialStates() {

		// blood unit form
		window.label(JLabelMatcher.withText("Blood Unit ID"));
		window.textBox("bloodUnitIdTextBox").requireEnabled();

		window.label(JLabelMatcher.withText("Donor Name"));
		window.textBox("donorNameTextBox").requireEnabled();

		window.label(JLabelMatcher.withText("Blood Type"));
		window.textBox("typeTextBox").requireEnabled();

		window.label(JLabelMatcher.withText("Volume (mL)"));
		window.textBox("volumeTextBox").requireEnabled();

		window.label(JLabelMatcher.withText("Expiry Date (YYYY/MM/DD)"));
		window.textBox("expiryDateTextBox").requireEnabled();

		window.button(JButtonMatcher.withText("Add Blood Unit")).requireDisabled();
		window.button(JButtonMatcher.withText("Delete Selected Blood Unit")).requireDisabled();
		window.list("bloodUnitsList");

		// res form
		window.label(JLabelMatcher.withText("Reservation ID"));
		window.textBox("reservationIdTextBox").requireEnabled();

		window.label(JLabelMatcher.withText("Blood Unit ID To Be Reserved"));
		window.textBox("reservationBloodUnitIdTextBox").requireEnabled();

		window.label(JLabelMatcher.withText("Requesting Ward"));
		window.textBox("requestingWardNameTextBox").requireEnabled();

		window.button(JButtonMatcher.withText("Add Reservation")).requireDisabled();
		window.button(JButtonMatcher.withText("Delete Selected Reservation")).requireDisabled();
		window.list("reservationsList");

		// error msg
		window.label("errorMessageLabel").requireText(" ");
	}

	@Test
	@GUITest
	public void testAddBloodUnitButtonShouldBeEnabledWhenAllFieldsAreNonEmpty() {
		window.textBox("bloodUnitIdTextBox").enterText("1");
		window.textBox("donorNameTextBox").enterText("Ramiz");
		window.textBox("typeTextBox").enterText("A+");
		window.textBox("volumeTextBox").enterText("450");
		window.textBox("expiryDateTextBox").enterText("2027/01/01");

		window.button(JButtonMatcher.withText("Add Blood Unit")).requireEnabled();
	}

	@Test
	@GUITest
	public void testWhenAnyBloodUnitFieldIsBlankThenAddButtonShouldBeDisabled() {

		JTextComponentFixture idTextBox = window.textBox("bloodUnitIdTextBox");
		JTextComponentFixture donorNameTextBox = window.textBox("donorNameTextBox");
		JTextComponentFixture typeTextBox = window.textBox("typeTextBox");
		JTextComponentFixture volumeTextBox = window.textBox("volumeTextBox");
		JTextComponentFixture expiryDateTextBox = window.textBox("expiryDateTextBox");

		idTextBox.enterText("1");
		donorNameTextBox.enterText("Ramiz");
		typeTextBox.enterText("A+");
		volumeTextBox.enterText("450");
		expiryDateTextBox.enterText(" ");
		window.button(JButtonMatcher.withText("Add Blood Unit")).requireDisabled();

		clearTextFields(idTextBox, donorNameTextBox, typeTextBox, volumeTextBox, expiryDateTextBox);

		idTextBox.enterText("1");
		donorNameTextBox.enterText("Ramiz");
		typeTextBox.enterText("A+");
		volumeTextBox.enterText(" ");
		expiryDateTextBox.enterText("2027/01/01");
		window.button(JButtonMatcher.withText("Add Blood Unit")).requireDisabled();

		clearTextFields(idTextBox, donorNameTextBox, typeTextBox, volumeTextBox, expiryDateTextBox);

		idTextBox.enterText("1");
		donorNameTextBox.enterText("Ramiz");
		typeTextBox.enterText(" ");
		volumeTextBox.enterText("450");
		expiryDateTextBox.enterText("2027/01/01");
		window.button(JButtonMatcher.withText("Add Blood Unit")).requireDisabled();

		clearTextFields(idTextBox, donorNameTextBox, typeTextBox, volumeTextBox, expiryDateTextBox);

		idTextBox.enterText("1");
		donorNameTextBox.enterText(" ");
		typeTextBox.enterText("A+");
		volumeTextBox.enterText("450");
		expiryDateTextBox.enterText("2027/01/01");
		window.button(JButtonMatcher.withText("Add Blood Unit")).requireDisabled();

		clearTextFields(idTextBox, donorNameTextBox, typeTextBox, volumeTextBox, expiryDateTextBox);

		idTextBox.enterText(" ");
		donorNameTextBox.enterText("Ramiz");
		typeTextBox.enterText("A+");
		volumeTextBox.enterText("450");
		expiryDateTextBox.enterText("2027/01/01");
		window.button(JButtonMatcher.withText("Add Blood Unit")).requireDisabled();
	}

	@Test
	@GUITest
	public void testDeleteBloodUnitButtonEnabledWhenBloodUnitSelected() {
		BloodUnit bloodUnit = new BloodUnit("1", "Robin", "A+", 450, LocalDate.of(2027, 12, 31));

		GuiActionRunner.execute(() -> bloodMGMTSwingView.getBloodUnitsListModel().addElement(bloodUnit));

		window.list("bloodUnitsList").selectItem(0);

		JButtonFixture deleteButton = window.button(JButtonMatcher.withText("Delete Selected Blood Unit"));
		deleteButton.requireEnabled();

		window.list("bloodUnitsList").clearSelection();

		deleteButton.requireDisabled();
	}

	@Test
	@GUITest
	public void testAddReservationButtonShouldBeEnabledWhenAllFieldsAreNonEmptyAndBloodUnitIsSelected() {

		BloodUnit bloodUnit = new BloodUnit("1", "Robin", "A+", 450, LocalDate.of(2027, 12, 31));

		GuiActionRunner.execute(() -> bloodMGMTSwingView.getBloodUnitsListModel().addElement(bloodUnit));

		window.list("bloodUnitsList").selectItem(0);

		window.button(JButtonMatcher.withText("Add Reservation")).requireDisabled();
		window.textBox("reservationIdTextBox").enterText("res1");
		window.textBox("reservationBloodUnitIdTextBox").enterText("1");
		window.textBox("requestingWardNameTextBox").enterText("ward1");

		window.button(JButtonMatcher.withText("Add Reservation")).requireEnabled();
	}

	@Test
	@GUITest
	public void testWhenAnyReservationFieldIsBlankOrNoBloodUnitIsSelectedThenAddButtonShouldBeDisabled() {

		JTextComponentFixture reservationIdTextBox = window.textBox("reservationIdTextBox");
		JTextComponentFixture reservationBloodUnitIdTextBox = window.textBox("reservationBloodUnitIdTextBox");
		JTextComponentFixture requestingWardNameTextBox = window.textBox("requestingWardNameTextBox");

		BloodUnit bloodUnit = new BloodUnit("1", "Robin", "A+", 450, LocalDate.of(2027, 12, 31));

		GuiActionRunner.execute(() -> bloodMGMTSwingView.getBloodUnitsListModel().addElement(bloodUnit));

		window.list("bloodUnitsList").selectItem(0);

		reservationIdTextBox.enterText("res1");
		reservationBloodUnitIdTextBox.enterText("1");
		requestingWardNameTextBox.enterText(" ");
		window.button(JButtonMatcher.withText("Add Reservation")).requireDisabled();

		clearTextFields(reservationIdTextBox, reservationBloodUnitIdTextBox, requestingWardNameTextBox);

		reservationIdTextBox.enterText("res1");
		reservationBloodUnitIdTextBox.enterText(" ");
		requestingWardNameTextBox.enterText("ward2");
		window.button(JButtonMatcher.withText("Add Reservation")).requireDisabled();

		clearTextFields(reservationIdTextBox, reservationBloodUnitIdTextBox, requestingWardNameTextBox);

		reservationIdTextBox.enterText(" ");
		reservationBloodUnitIdTextBox.enterText("1");
		requestingWardNameTextBox.enterText("ward2");
		window.button(JButtonMatcher.withText("Add Reservation")).requireDisabled();

		clearTextFields(reservationIdTextBox, reservationBloodUnitIdTextBox, requestingWardNameTextBox);

		reservationIdTextBox.enterText("res1");
		reservationBloodUnitIdTextBox.enterText("1");
		requestingWardNameTextBox.enterText("ward2");

		window.list("bloodUnitsList").clearSelection();

		window.button(JButtonMatcher.withText("Add Reservation")).requireDisabled();
	}

	@Test
	@GUITest
	public void testDeleteReservationButtonEnabledWhenReservationSelected() {

		Reservation reservation = new Reservation("res1", "1", "ward1");

		GuiActionRunner.execute(() -> bloodMGMTSwingView.getReservationsListModel().addElement(reservation));

		window.list("reservationsList").selectItem(0);

		JButtonFixture deleteButton = window.button(JButtonMatcher.withText("Delete Selected Reservation"));

		deleteButton.requireEnabled();

		window.list("reservationsList").clearSelection();

		deleteButton.requireDisabled();
	}

	@Test
	@GUITest
	public void testShowAvailableBloodUnitsShouldAddBloodUnitsToTheList() {
		BloodUnit bloodUnit1 = new BloodUnit("1", "Robin", "A+", 450, LocalDate.of(2027, 12, 31));
		BloodUnit bloodUnit2 = new BloodUnit("2", "Swift", "B+", 500, LocalDate.of(2028, 1, 15));

		bloodMGMTSwingView.showAvailableBloodUnits(Arrays.asList(bloodUnit1, bloodUnit2));

		await().atMost(TIMEOUT, TimeUnit.MILLISECONDS).untilAsserted(() -> {
			String[] listContents = window.list("bloodUnitsList").contents();
			assertThat(listContents).containsExactly(bloodUnit1.toString(), bloodUnit2.toString());
		});
	}

	@Test
	@GUITest
	public void testShowReservationsShouldAddReservationsToTheList() {
		Reservation reservation1 = new Reservation("res1", "1", "ward1");
		Reservation reservation2 = new Reservation("res2", "2", "ward2");

		bloodMGMTSwingView.showReservations(Arrays.asList(reservation1, reservation2));

		await().atMost(TIMEOUT, TimeUnit.MILLISECONDS).untilAsserted(() -> {
			String[] listContents = window.list("reservationsList").contents();
			assertThat(listContents).containsExactly(reservation1.toString(), reservation2.toString());
		});
	}

	@Test
	@GUITest
	public void testShowErrorShouldShowTheMessageInTheErrorLabel() {
		BloodUnit bloodUnit = new BloodUnit("1", "Robin", "A+", 450, LocalDate.of(2027, 12, 31));

		bloodMGMTSwingView.showError("error message", bloodUnit);

		await().atMost(TIMEOUT, TimeUnit.MILLISECONDS)
				.untilAsserted(() -> window.label("errorMessageLabel").requireText("error message: " + bloodUnit));
	}

	@Test
	@GUITest
	public void testBloodUnitAddedShouldAddTheBloodUnitToTheListAndResetTheErrorLabel() {
		BloodUnit bloodUnit = new BloodUnit("1", "Robin", "A+", 450, LocalDate.of(2027, 12, 31));

		bloodMGMTSwingView.bloodUnitAdded(bloodUnit);

		await().atMost(TIMEOUT, TimeUnit.MILLISECONDS).untilAsserted(() -> {
			String[] listContents = window.list("bloodUnitsList").contents();
			assertThat(listContents).containsExactly(bloodUnit.toString());
			window.label("errorMessageLabel").requireText(" ");
		});
	}

	@Test
	@GUITest
	public void testBloodUnitRemovedShouldRemoveTheBloodUnitFromTheListAndResetTheErrorLabel() {
		BloodUnit bloodUnit1 = new BloodUnit("1", "Robin", "A+", 450, LocalDate.of(2027, 12, 31));
		BloodUnit bloodUnit2 = new BloodUnit("2", "swift", "O-", 350, LocalDate.of(2028, 1, 15));

		// setup
		GuiActionRunner.execute(() -> {
			DefaultListModel<BloodUnit> listBloodUnitModel = bloodMGMTSwingView.getBloodUnitsListModel();

			listBloodUnitModel.addElement(bloodUnit1);
			listBloodUnitModel.addElement(bloodUnit2);
		});

		// execute
		bloodMGMTSwingView.bloodUnitRemoved(new BloodUnit("1", "Robin", "A+", 450, LocalDate.of(2027, 12, 31)));

		// verify
		await().atMost(TIMEOUT, TimeUnit.MILLISECONDS).untilAsserted(() -> {
			String[] listContents = window.list("bloodUnitsList").contents();
			assertThat(listContents).containsExactly(bloodUnit2.toString());
			window.label("errorMessageLabel").requireText(" ");
		});
	}

	@Test
	@GUITest
	public void testReservationAddedShouldAddTheReservationToTheListAndResetTheErrorLabel() {
		Reservation reservation = new Reservation("res1", "1", "ward1");

		bloodMGMTSwingView.reservationAdded(reservation);

		await().atMost(TIMEOUT, TimeUnit.MILLISECONDS).untilAsserted(() -> {
			String[] listContents = window.list("reservationsList").contents();
			assertThat(listContents).containsExactly(reservation.toString());
			window.label("errorMessageLabel").requireText(" ");
		});
	}

	@Test
	@GUITest
	public void testReservationRemovedShouldRemoveTheReservationFromTheListAndResetTheErrorLabel() {
		Reservation reservation1 = new Reservation("res1", "1", "ward1");
		Reservation reservation2 = new Reservation("res2", "2", "ward2");

		// setup
		GuiActionRunner.execute(() -> {
			DefaultListModel<Reservation> listReservationModel = bloodMGMTSwingView.getReservationsListModel();

			listReservationModel.addElement(reservation1);
			listReservationModel.addElement(reservation2);
		});

		// execute
		bloodMGMTSwingView.reservationRemoved(new Reservation("res1", "1", "ward1"));

		// verify
		await().atMost(TIMEOUT, TimeUnit.MILLISECONDS).untilAsserted(() -> {
			String[] listContents = window.list("reservationsList").contents();
			assertThat(listContents).containsExactly(reservation2.toString());
			window.label("errorMessageLabel").requireText(" ");
		});
	}

	@Test
	@GUITest
	public void testAddBloodUnitButtonShouldDelegateToControllerNewBloodUnit() {
		window.textBox("bloodUnitIdTextBox").enterText("1");
		window.textBox("donorNameTextBox").enterText("Robin");
		window.textBox("typeTextBox").enterText("A+");
		window.textBox("volumeTextBox").enterText("450");
		window.textBox("expiryDateTextBox").enterText("2027/12/31");

		window.button(JButtonMatcher.withText("Add Blood Unit")).click();

		verify(bloodMGMTController, timeout(TIMEOUT))
				.newBloodUnit(new BloodUnit("1", "Robin", "A+", 450, LocalDate.of(2027, 12, 31)));
	}

	@Test
	@GUITest
	public void testDeleteBloodUnitButtonShouldDelegateToControllerDeleteBloodUnit() {
		BloodUnit bloodUnit1 = new BloodUnit("1", "Robin", "A+", 450, LocalDate.of(2027, 12, 31));
		BloodUnit bloodUnit2 = new BloodUnit("2", "Swift", "O-", 350, LocalDate.of(2028, 1, 15));

		GuiActionRunner.execute(() -> {
			DefaultListModel<BloodUnit> listBloodUnitModel = bloodMGMTSwingView.getBloodUnitsListModel();

			listBloodUnitModel.addElement(bloodUnit1);
			listBloodUnitModel.addElement(bloodUnit2);
		});

		window.list("bloodUnitsList").selectItem(1);

		window.button(JButtonMatcher.withText("Delete Selected Blood Unit")).click();

		verify(bloodMGMTController, timeout(TIMEOUT)).deleteBloodUnit(bloodUnit2);
	}

	@Test
	@GUITest
	public void testAddReservationButtonShouldDelegateToControllerNewReservation() {
		BloodUnit bloodUnit = new BloodUnit("1", "Robin", "A+", 450, LocalDate.of(2027, 12, 31));

		GuiActionRunner.execute(() -> bloodMGMTSwingView.getBloodUnitsListModel().addElement(bloodUnit));

		window.list("bloodUnitsList").selectItem(0);

		window.textBox("reservationIdTextBox").enterText("res1");
		window.textBox("reservationBloodUnitIdTextBox").enterText("1");
		window.textBox("requestingWardNameTextBox").enterText("ward1");

		window.button(JButtonMatcher.withText("Add Reservation")).click();

		verify(bloodMGMTController, timeout(TIMEOUT)).newReservation(new Reservation("res1", "1", "ward1"));
	}

	@Test
	@GUITest
	public void testDeleteReservationButtonShouldDelegateToControllerDeleteReservation() {
		Reservation reservation1 = new Reservation("res1", "1", "ward1");
		Reservation reservation2 = new Reservation("res2", "2", "ward2");

		GuiActionRunner.execute(() -> {
			DefaultListModel<Reservation> model = bloodMGMTSwingView.getReservationsListModel();

			model.addElement(reservation1);
			model.addElement(reservation2);
		});

		window.list("reservationsList").selectItem(1);

		window.button(JButtonMatcher.withText("Delete Selected Reservation")).click();

		verify(bloodMGMTController, timeout(TIMEOUT)).deleteReservation(reservation2);
	}

	private void clearTextFields(JTextComponentFixture... textFields) {
		for (JTextComponentFixture textField : textFields) {
			textField.setText("");
		}
	}
}