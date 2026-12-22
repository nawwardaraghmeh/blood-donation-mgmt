package ast.blood.donation.mgmt.view.swing;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import ast.blood.donation.mgmt.controller.BloodMGMTController;
import ast.blood.donation.mgmt.model.BloodUnit;
import ast.blood.donation.mgmt.model.Reservation;
import ast.blood.donation.mgmt.view.BloodMGMTView;

public class BloodMGMTSwingView extends JFrame implements BloodMGMTView {

	private static final long serialVersionUID = 1L;

	private JPanel contentPane;

	private JTextField txtBloodUnitId;
	private JTextField txtDonorName;
	private JTextField txtBloodType;
	private JTextField txtVolume;
	private JTextField txtExpiryDate;

	private JButton btnAddBloodUnit;
	private JButton btnDeleteBloodUnit;

	private DefaultListModel<BloodUnit> bloodUnitsListModel;
	private JList<BloodUnit> bloodUnitsList;

	private JTextField txtReservationId;
	private JTextField txtReservationBloodUnitId;
	private JTextField txtRequestingWardName;

	private JButton btnAddReservation;
	private JButton btnDeleteReservation;

	private DefaultListModel<Reservation> reservationsListModel;
	private JList<Reservation> reservationsList;

	private JLabel errorMessageLabel;

	private BloodMGMTController bloodMGMTController;

	public void setBloodMGMTController(BloodMGMTController bloodMGMTController) {
		this.bloodMGMTController = bloodMGMTController;
	}

	public BloodMGMTSwingView() {
		setTitle("Blood Donation Management");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 750, 500);

		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(10, 10, 10, 10));
		setContentPane(contentPane);

		GridBagLayout gbl_contentPane = new GridBagLayout();
		gbl_contentPane.columnWidths = new int[] { 0, 0, 0, 0, 0, 0 };
		gbl_contentPane.rowHeights = new int[] { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 };
		gbl_contentPane.columnWeights = new double[] { 0.0, 0.0, 1.0, 0.0, 1.0, Double.MIN_VALUE };
		gbl_contentPane.rowWeights = new double[] { 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0,
				0.0, 1.0, 0.0 };
		contentPane.setLayout(gbl_contentPane);

		// blood unit form
		JLabel lblBloodUnitId = new JLabel("Blood Unit ID");
		GridBagConstraints gbc_lblBloodUnitId = new GridBagConstraints();
		gbc_lblBloodUnitId.anchor = GridBagConstraints.EAST;
		gbc_lblBloodUnitId.insets = new Insets(0, 0, 5, 5);
		gbc_lblBloodUnitId.gridx = 1;
		gbc_lblBloodUnitId.gridy = 1;
		contentPane.add(lblBloodUnitId, gbc_lblBloodUnitId);

		txtBloodUnitId = new JTextField();
		txtBloodUnitId.setName("bloodUnitIdTextBox");
		GridBagConstraints gbc_txtBloodUnitId = new GridBagConstraints();
		gbc_txtBloodUnitId.insets = new Insets(0, 0, 5, 5);
		gbc_txtBloodUnitId.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtBloodUnitId.gridx = 2;
		gbc_txtBloodUnitId.gridy = 1;
		contentPane.add(txtBloodUnitId, gbc_txtBloodUnitId);
		txtBloodUnitId.setColumns(10);

		JLabel lblDonorName = new JLabel("Donor Name");
		GridBagConstraints gbc_lblDonorName = new GridBagConstraints();
		gbc_lblDonorName.anchor = GridBagConstraints.EAST;
		gbc_lblDonorName.insets = new Insets(0, 0, 5, 5);
		gbc_lblDonorName.gridx = 3;
		gbc_lblDonorName.gridy = 1;
		contentPane.add(lblDonorName, gbc_lblDonorName);

		txtDonorName = new JTextField();
		txtDonorName.setName("donorNameTextBox");
		GridBagConstraints gbc_txtDonorName = new GridBagConstraints();
		gbc_txtDonorName.insets = new Insets(0, 0, 5, 5);
		gbc_txtDonorName.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtDonorName.gridx = 4;
		gbc_txtDonorName.gridy = 1;
		contentPane.add(txtDonorName, gbc_txtDonorName);
		txtDonorName.setColumns(10);

		JLabel lblBloodType = new JLabel("Blood Type");
		GridBagConstraints gbc_lblBloodType = new GridBagConstraints();
		gbc_lblBloodType.anchor = GridBagConstraints.EAST;
		gbc_lblBloodType.insets = new Insets(0, 0, 5, 5);
		gbc_lblBloodType.gridx = 1;
		gbc_lblBloodType.gridy = 3;
		contentPane.add(lblBloodType, gbc_lblBloodType);

		txtBloodType = new JTextField();
		txtBloodType.setName("typeTextBox");
		GridBagConstraints gbc_txtBloodType = new GridBagConstraints();
		gbc_txtBloodType.insets = new Insets(0, 0, 5, 5);
		gbc_txtBloodType.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtBloodType.gridx = 2;
		gbc_txtBloodType.gridy = 3;
		contentPane.add(txtBloodType, gbc_txtBloodType);
		txtBloodType.setColumns(10);

		JLabel lblVolume = new JLabel("Volume (mL)");
		GridBagConstraints gbc_lblVolume = new GridBagConstraints();
		gbc_lblVolume.anchor = GridBagConstraints.EAST;
		gbc_lblVolume.insets = new Insets(0, 0, 5, 5);
		gbc_lblVolume.gridx = 3;
		gbc_lblVolume.gridy = 3;
		contentPane.add(lblVolume, gbc_lblVolume);

		txtVolume = new JTextField();
		txtVolume.setName("volumeTextBox");
		GridBagConstraints gbc_txtVolume = new GridBagConstraints();
		gbc_txtVolume.insets = new Insets(0, 0, 5, 5);
		gbc_txtVolume.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtVolume.gridx = 4;
		gbc_txtVolume.gridy = 3;
		contentPane.add(txtVolume, gbc_txtVolume);
		txtVolume.setColumns(10);

		JLabel lblExpiryDate = new JLabel("Expiry Date (YYYY/MM/DD)");
		GridBagConstraints gbc_lblExpiryDate = new GridBagConstraints();
		gbc_lblExpiryDate.anchor = GridBagConstraints.EAST;
		gbc_lblExpiryDate.insets = new Insets(0, 0, 5, 5);
		gbc_lblExpiryDate.gridx = 1;
		gbc_lblExpiryDate.gridy = 5;
		contentPane.add(lblExpiryDate, gbc_lblExpiryDate);

		txtExpiryDate = new JTextField();
		txtExpiryDate.setName("expiryDateTextBox");
		GridBagConstraints gbc_txtExpiryDate = new GridBagConstraints();
		gbc_txtExpiryDate.insets = new Insets(0, 0, 5, 5);
		gbc_txtExpiryDate.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtExpiryDate.gridx = 2;
		gbc_txtExpiryDate.gridy = 5;
		contentPane.add(txtExpiryDate, gbc_txtExpiryDate);
		txtExpiryDate.setColumns(10);

		KeyAdapter bloodUnitAddButtonEnabler = new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
				btnAddBloodUnit.setEnabled(!txtBloodUnitId.getText().trim().isEmpty()
						&& !txtDonorName.getText().trim().isEmpty() && !txtBloodType.getText().trim().isEmpty()
						&& !txtVolume.getText().trim().isEmpty() && !txtExpiryDate.getText().trim().isEmpty());
			}
		};

		txtBloodUnitId.addKeyListener(bloodUnitAddButtonEnabler);
		txtDonorName.addKeyListener(bloodUnitAddButtonEnabler);
		txtBloodType.addKeyListener(bloodUnitAddButtonEnabler);
		txtVolume.addKeyListener(bloodUnitAddButtonEnabler);
		txtExpiryDate.addKeyListener(bloodUnitAddButtonEnabler);

		// blood unit buttons
		btnAddBloodUnit = new JButton("Add Blood Unit");
		btnAddBloodUnit.setEnabled(false);
		GridBagConstraints gbc_btnAddBloodUnit = new GridBagConstraints();
		gbc_btnAddBloodUnit.insets = new Insets(0, 0, 5, 5);
		gbc_btnAddBloodUnit.gridx = 2;
		gbc_btnAddBloodUnit.gridy = 6;
		contentPane.add(btnAddBloodUnit, gbc_btnAddBloodUnit);

		btnDeleteBloodUnit = new JButton("Delete Selected Blood Unit");
		btnDeleteBloodUnit.setEnabled(false);
		GridBagConstraints gbc_btnDeleteBloodUnit = new GridBagConstraints();
		gbc_btnDeleteBloodUnit.insets = new Insets(0, 0, 5, 0);
		gbc_btnDeleteBloodUnit.gridx = 3;
		gbc_btnDeleteBloodUnit.gridy = 6;
		contentPane.add(btnDeleteBloodUnit, gbc_btnDeleteBloodUnit);

		// blood unit list
		bloodUnitsListModel = new DefaultListModel<>();
		bloodUnitsList = new JList<>(bloodUnitsListModel);
		bloodUnitsList.addListSelectionListener(new ListSelectionListener() {
			public void valueChanged(ListSelectionEvent arg0) {
				btnDeleteBloodUnit.setEnabled(bloodUnitsList.getSelectedIndex() != -1);
				updateAddReservationButtonState();
			}
		});
		bloodUnitsList.setName("bloodUnitsList");

		JScrollPane scrollPane = new JScrollPane(bloodUnitsList);
		GridBagConstraints gbc_scrollPane = new GridBagConstraints();
		gbc_scrollPane.gridwidth = 4;
		gbc_scrollPane.insets = new Insets(0, 0, 5, 5);
		gbc_scrollPane.fill = GridBagConstraints.BOTH;
		gbc_scrollPane.gridx = 1;
		gbc_scrollPane.gridy = 8;
		contentPane.add(scrollPane, gbc_scrollPane);

		// res form
		JLabel lblReservationId = new JLabel("Reservation ID");
		GridBagConstraints gbc_lblReservationId = new GridBagConstraints();
		gbc_lblReservationId.anchor = GridBagConstraints.EAST;
		gbc_lblReservationId.insets = new Insets(0, 0, 5, 5);
		gbc_lblReservationId.gridx = 1;
		gbc_lblReservationId.gridy = 10;
		contentPane.add(lblReservationId, gbc_lblReservationId);

		txtReservationId = new JTextField();
		txtReservationId.setName("reservationIdTextBox");
		GridBagConstraints gbc_txtReservationId = new GridBagConstraints();
		gbc_txtReservationId.insets = new Insets(0, 0, 5, 5);
		gbc_txtReservationId.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtReservationId.gridx = 2;
		gbc_txtReservationId.gridy = 10;
		contentPane.add(txtReservationId, gbc_txtReservationId);
		txtReservationId.setColumns(10);

		JLabel lblReservationBloodUnitId = new JLabel("Blood Unit ID To Be Reserved");
		GridBagConstraints gbc_lblReservationBloodUnitId = new GridBagConstraints();
		gbc_lblReservationBloodUnitId.anchor = GridBagConstraints.EAST;
		gbc_lblReservationBloodUnitId.insets = new Insets(0, 0, 5, 5);
		gbc_lblReservationBloodUnitId.gridx = 3;
		gbc_lblReservationBloodUnitId.gridy = 10;
		contentPane.add(lblReservationBloodUnitId, gbc_lblReservationBloodUnitId);

		txtReservationBloodUnitId = new JTextField();
		txtReservationBloodUnitId.setName("reservationBloodUnitIdTextBox");
		GridBagConstraints gbc_txtReservationBloodUnitId = new GridBagConstraints();
		gbc_txtReservationBloodUnitId.insets = new Insets(0, 0, 5, 5);
		gbc_txtReservationBloodUnitId.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtReservationBloodUnitId.gridx = 4;
		gbc_txtReservationBloodUnitId.gridy = 10;
		contentPane.add(txtReservationBloodUnitId, gbc_txtReservationBloodUnitId);
		txtReservationBloodUnitId.setColumns(10);

		JLabel lblRequestingWard = new JLabel("Requesting Ward");
		GridBagConstraints gbc_lblRequestingWard = new GridBagConstraints();
		gbc_lblRequestingWard.anchor = GridBagConstraints.EAST;
		gbc_lblRequestingWard.insets = new Insets(0, 0, 5, 5);
		gbc_lblRequestingWard.gridx = 1;
		gbc_lblRequestingWard.gridy = 11;
		contentPane.add(lblRequestingWard, gbc_lblRequestingWard);

		txtRequestingWardName = new JTextField();
		txtRequestingWardName.setName("requestingWardNameTextBox");
		GridBagConstraints gbc_txtRequestingWardName = new GridBagConstraints();
		gbc_txtRequestingWardName.insets = new Insets(0, 0, 5, 5);
		gbc_txtRequestingWardName.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtRequestingWardName.gridx = 2;
		gbc_txtRequestingWardName.gridy = 11;
		contentPane.add(txtRequestingWardName, gbc_txtRequestingWardName);
		txtRequestingWardName.setColumns(10);

		KeyAdapter reservationAddButtonEnabler = new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
				updateAddReservationButtonState();
			}
		};

		txtReservationId.addKeyListener(reservationAddButtonEnabler);
		txtReservationBloodUnitId.addKeyListener(reservationAddButtonEnabler);
		txtRequestingWardName.addKeyListener(reservationAddButtonEnabler);

		// res buttons
		btnAddReservation = new JButton("Add Reservation");
		btnAddReservation.setEnabled(false);
		GridBagConstraints gbc_btnAddReservation = new GridBagConstraints();
		gbc_btnAddReservation.insets = new Insets(0, 0, 5, 5);
		gbc_btnAddReservation.gridx = 2;
		gbc_btnAddReservation.gridy = 12;
		contentPane.add(btnAddReservation, gbc_btnAddReservation);

		btnDeleteReservation = new JButton("Delete Selected Reservation");
		btnDeleteReservation.setEnabled(false);
		GridBagConstraints gbc_btnDeleteReservation = new GridBagConstraints();
		gbc_btnDeleteReservation.insets = new Insets(0, 0, 5, 0);
		gbc_btnDeleteReservation.gridx = 3;
		gbc_btnDeleteReservation.gridy = 12;
		contentPane.add(btnDeleteReservation, gbc_btnDeleteReservation);

		// res list
		reservationsListModel = new DefaultListModel<>();
		reservationsList = new JList<>(reservationsListModel);
		reservationsList.addListSelectionListener(new ListSelectionListener() {
			public void valueChanged(ListSelectionEvent e) {
				btnDeleteReservation.setEnabled(reservationsList.getSelectedIndex() != -1);
			}
		});
		reservationsList.setName("reservationsList");

		JScrollPane reservationsScrollPane = new JScrollPane(reservationsList);
		GridBagConstraints gbc_reservationsScrollPane = new GridBagConstraints();
		gbc_reservationsScrollPane.gridwidth = 4;
		gbc_reservationsScrollPane.insets = new Insets(0, 0, 5, 5);
		gbc_reservationsScrollPane.fill = GridBagConstraints.BOTH;
		gbc_reservationsScrollPane.gridx = 1;
		gbc_reservationsScrollPane.gridy = 14;
		contentPane.add(reservationsScrollPane, gbc_reservationsScrollPane);

		errorMessageLabel = new JLabel(" ");
		errorMessageLabel.setName("errorMessageLabel");

		GridBagConstraints gbc_errorMessageLabel = new GridBagConstraints();
		gbc_errorMessageLabel.anchor = GridBagConstraints.WEST;
		gbc_errorMessageLabel.gridwidth = 4;
		gbc_errorMessageLabel.insets = new Insets(0, 0, 5, 5);
		gbc_errorMessageLabel.gridx = 1;
		gbc_errorMessageLabel.gridy = 15;
		contentPane.add(errorMessageLabel, gbc_errorMessageLabel);

		// btn delegation
		btnAddBloodUnit.addActionListener(e -> {
			BloodUnit bloodUnit = new BloodUnit(txtBloodUnitId.getText(), txtDonorName.getText(),
					txtBloodType.getText(), Integer.parseInt(txtVolume.getText()),
					LocalDate.parse(txtExpiryDate.getText(), DateTimeFormatter.ofPattern("yyyy/MM/dd")));

			new Thread(() -> bloodMGMTController.newBloodUnit(bloodUnit)).start();
		});

		btnDeleteBloodUnit.addActionListener(e -> {
			BloodUnit bloodUnit = bloodUnitsList.getSelectedValue();

			new Thread(() -> bloodMGMTController.deleteBloodUnit(bloodUnit)).start();
		});

		btnAddReservation.addActionListener(e -> {
			Reservation reservation = new Reservation(txtReservationId.getText(), txtReservationBloodUnitId.getText(),
					txtRequestingWardName.getText());

			new Thread(() -> bloodMGMTController.newReservation(reservation)).start();
		});

		btnDeleteReservation.addActionListener(e -> {
			Reservation reservation = reservationsList.getSelectedValue();

			new Thread(() -> bloodMGMTController.deleteReservation(reservation)).start();
		});
	}

	DefaultListModel<BloodUnit> getBloodUnitsListModel() {
		return bloodUnitsListModel;
	}

	DefaultListModel<Reservation> getReservationsListModel() {
		return reservationsListModel;
	}

	private boolean areReservationFieldsFilled() {
		return !txtReservationId.getText().trim().isEmpty() && !txtReservationBloodUnitId.getText().trim().isEmpty()
				&& !txtRequestingWardName.getText().trim().isEmpty();
	}

	private void updateAddReservationButtonState() {
		btnAddReservation.setEnabled(areReservationFieldsFilled() && bloodUnitsList.getSelectedIndex() != -1);
	}

	@Override
	public void showAvailableBloodUnits(List<BloodUnit> bloodUnits) {
		SwingUtilities.invokeLater(() -> bloodUnits.forEach(bloodUnitsListModel::addElement));
	}

	@Override
	public void showReservations(List<Reservation> reservations) {
		SwingUtilities.invokeLater(() -> reservations.forEach(reservationsListModel::addElement));
	}

	@Override
	public void showError(String message, BloodUnit bloodUnit) {
		SwingUtilities.invokeLater(() -> errorMessageLabel.setText(message + ": " + bloodUnit));
	}

	@Override
	public void bloodUnitAdded(BloodUnit bloodUnit) {
		SwingUtilities.invokeLater(() -> {
			bloodUnitsListModel.addElement(bloodUnit);
			resetErrorLabel();
		});
	}

	@Override
	public void bloodUnitRemoved(BloodUnit bloodUnit) {
		SwingUtilities.invokeLater(() -> {
			bloodUnitsListModel.removeElement(bloodUnit);
			resetErrorLabel();
		});
	}

	@Override
	public void reservationAdded(Reservation reservation) {
		SwingUtilities.invokeLater(() -> {
			reservationsListModel.addElement(reservation);
			resetErrorLabel();
		});
	}

	@Override
	public void reservationRemoved(Reservation reservation) {
		SwingUtilities.invokeLater(() -> {
			reservationsListModel.removeElement(reservation);
			resetErrorLabel();
		});
	}

	private void resetErrorLabel() {
		errorMessageLabel.setText(" ");
	}
}