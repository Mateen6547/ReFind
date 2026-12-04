/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package claimsrecovery;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Graphical interface for the Claims/Recovery section of ReFind.
 * Contains separate forms for submitting claims, reviewing claims and
 * processing unclaimed items.
 * Claim and recovery IDs are generated automatically, so the forms do not ask for them.
 *@author Mateen
 */

public class ClaimsRecoveryGUI extends JFrame {
    // The manager holds the data and the rules. The GUI only displays the data and passes on the user's input.
    private final ClaimsRecovery manager;
    // The table models hold the rows that each table displays.
    private final DefaultTableModel claimModel;
    private final DefaultTableModel recoveryModel;
    private final JTable claimTable;
    private final JTable recoveryTable;

    /**
     * The constructor creates the window, the two tables and the four tabs.
     * The tables are filled from the saved records when the window opens.
     */
    public ClaimsRecoveryGUI() {
        manager = new ClaimsRecovery();

        setTitle("ReFind - Claims & Recovery");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 680);
        // The window is centred on the screen.
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();

        // The cells are not editable, so the user can only change records through the buttons.
        claimModel = new DefaultTableModel(
                new String[]{"Claim ID", "Item ID", "Claimant", "Evidence", "Status", "Decision"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        recoveryModel = new DefaultTableModel(
                new String[]{"Recovery ID", "Item ID", "Condition", "Destination", "Handling"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        claimTable = new JTable(claimModel);
        recoveryTable = new JTable(recoveryModel);

        // Each tab is built by its own method, which keeps the constructor short and readable.
        tabs.addTab("Submit a Claim", createSubmitClaimPanel());
        tabs.addTab("Review & Manage Claims", createReviewPanel());
        tabs.addTab("Unclaimed Item Recovery", createRecoveryPanel());
        tabs.addTab("Tracking", createTrackingPanel());

        add(tabs, BorderLayout.CENTER);
        refreshTables();
    }

    // FORM 1: A user submits a claim and provides ownership evidence.
    // The claim ID is not entered by the user because the system generates it.
    private JPanel createSubmitClaimPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        // The form uses a grid with two columns: a label on the left and an input on the right.
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 12));
        JTextField itemId = new JTextField();
        JTextField claimant = new JTextField();
        // The evidence box is a text area because the evidence may be several sentences long.
        JTextArea evidence = new JTextArea(4, 25);
        evidence.setLineWrap(true);
        evidence.setWrapStyleWord(true);

        form.add(new JLabel("Found Item ID (e.g. F1):"));
        form.add(itemId);
        form.add(new JLabel("Claimant name:"));
        form.add(claimant);
        form.add(new JLabel("Ownership evidence:"));
        form.add(new JScrollPane(evidence));

        JButton submit = new JButton("Submit Claim");
        submit.addActionListener(e -> {
            try {
                // The manager validates the input. An invalid value causes an exception, which is shown below.
                Claim created = manager.addClaim(
                        itemId.getText().trim(),
                        claimant.getText(),
                        evidence.getText());
                // The message shows the generated claim ID so the user can refer to it later.
                showMessage("Your claim " + created.getClaimId()
                        + " has been submitted and is pending review.");
                // The form is cleared so the next claim starts with empty fields.
                itemId.setText("");
                claimant.setText("");
                evidence.setText("");
                refreshTables();
            } catch (RuntimeException ex) {
                // The error message comes from the validation rules, so the user sees a clear reason.
                showError(ex.getMessage());
            }
        });

        panel.add(titlePanel("Submit a claim", "Enter the found item's ID and evidence that helps establish ownership."), BorderLayout.NORTH);
        panel.add(form, BorderLayout.CENTER);
        panel.add(submit, BorderLayout.SOUTH);
        return panel;
    }

    // FORM 2: An authorised reviewer searches for and decides a claim.
    private JPanel createReviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // The controls sit in a row at the bottom of the panel.
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField searchId = new JTextField(8);
        JButton search = new JButton("Search Claim ID");
        JButton showAll = new JButton("Show All");
        JButton approve = new JButton("Approve Selected");
        JButton reject = new JButton("Reject Selected");
        JButton delete = new JButton("Delete Selected");

        // The search reads the claim ID as text, such as C1, instead of converting it to a number.
        search.addActionListener(e -> {
            String id = searchId.getText().trim();
            // An empty search box is rejected before the manager is called.
            if (id.isEmpty()) {
                showError("Enter a claim ID such as C1.");
                return;
            }
            Claim claim = manager.findClaimById(id);
            if (claim == null) {
                showMessage("No claim found with that ID.");
            } else {
                showMessage(claim.getRecordDetails());
            }
        });
        // The remaining buttons call helper methods, so each action is written in one place.
        showAll.addActionListener(e -> refreshTables());
        approve.addActionListener(e -> decideSelectedClaim(true));
        reject.addActionListener(e -> decideSelectedClaim(false));
        delete.addActionListener(e -> deleteSelectedClaim());

        controls.add(new JLabel("Claim ID:"));
        controls.add(searchId);
        controls.add(search);
        controls.add(showAll);
        controls.add(approve);
        controls.add(reject);
        controls.add(delete);

        panel.add(titlePanel("Review claims", "Select a claim from the table. Only authorised users should use the decision controls."), BorderLayout.NORTH);
        panel.add(new JScrollPane(claimTable), BorderLayout.CENTER);
        panel.add(controls, BorderLayout.SOUTH);
        return panel;
    }

    // FORM 3: An authorised user records the route for an item with no active claim.
    // The recovery ID is not entered by the user because the system generates it.
    private JPanel createRecoveryPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 12));
        JTextField itemId = new JTextField();
        // The condition uses a drop-down list, so the user can only choose a valid value.
        JComboBox<String> condition = new JComboBox<String>(
                new String[]{"Undamaged", "Damaged"});

        form.add(new JLabel("Found Item ID (e.g. F1):"));
        form.add(itemId);
        form.add(new JLabel("Item condition:"));
        form.add(condition);

        JButton process = new JButton("Process Unclaimed Item");
        process.addActionListener(e -> {
            try {
                Recovery recovery = manager.processUnclaimedItem(
                        itemId.getText().trim(),
                        condition.getSelectedItem().toString());
                // The message shows the generated recovery ID and the destination chosen for the item.
                showMessage("Item processed. Recovery " + recovery.getRecoveryId()
                        + ". Destination: " + recovery.getDestination());
                itemId.setText("");
                refreshTables();
            } catch (RuntimeException ex) {
                showError(ex.getMessage());
            }
        });

        JButton delete = new JButton("Delete Selected Recovery");
        delete.addActionListener(e -> deleteSelectedRecovery());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(process);
        bottom.add(delete);

        // The form and the table share one panel so that the form stays above the table.
        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.add(form, BorderLayout.NORTH);
        content.add(new JScrollPane(recoveryTable), BorderLayout.CENTER);

        panel.add(titlePanel("Unclaimed item handling", "Undamaged items are directed to handover/reuse; damaged items are directed to recycling."), BorderLayout.NORTH);
        panel.add(content, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    // The tracking tab shows the status of every claim and recovery record in one list.
    private JPanel createTrackingPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        // The output area is read-only, because it is only used to display information.
        JTextArea output = new JTextArea();
        output.setEditable(false);
        output.setLineWrap(true);
        output.setWrapStyleWord(true);

        JButton refresh = new JButton("Refresh Tracking Information");
        refresh.addActionListener(e -> {
            output.setText("");
            // The details come from the Trackable interface, so claims and recoveries are listed together.
            ArrayList<String> details = manager.getAllTrackingDetails();
            if (details.isEmpty()) {
                output.setText("There are currently no claims or recovery records.");
            } else {
                for (String detail : details) {
                    output.append(detail + "\n\n");
                }
            }
        });

        panel.add(titlePanel("Track claims and recovery", "View the current status of claims and the destination of processed items."), BorderLayout.NORTH);
        panel.add(new JScrollPane(output), BorderLayout.CENTER);
        panel.add(refresh, BorderLayout.SOUTH);
        return panel;
    }

    // The helper method builds the heading and sub-heading that appear at the top of every tab.
    // Using one method keeps the look of the tabs consistent.
    private JPanel titlePanel(String heading, String description) {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        JLabel title = new JLabel(heading);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        JLabel subtitle = new JLabel(description);
        subtitle.setForeground(Color.DARK_GRAY);
        panel.add(title, BorderLayout.NORTH);
        panel.add(subtitle, BorderLayout.SOUTH);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        return panel;
    }

    // The method approves or rejects the claim that is selected in the table.
    // The selected row supplies the claim ID as text, so no number conversion is needed.
    private void decideSelectedClaim(boolean approve) {
        int row = claimTable.getSelectedRow();
        // A value of -1 means that no row is selected.
        if (row < 0) {
            showError("Select a claim from the table first.");
            return;
        }
        String claimId = claimModel.getValueAt(row, 0).toString();
        String prompt = approve ? "Enter approval note:" : "Enter reason for rejection:";
        String note = JOptionPane.showInputDialog(this, prompt);
        // A null value means that the user pressed Cancel, so no decision is made.
        if (note == null) return;

        try {
            if (approve) manager.approveClaim(claimId, note);
            else manager.rejectClaim(claimId, note);
            showMessage(approve ? "Claim approved." : "Claim rejected.");
            refreshTables();
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    // The method deletes the selected claim after the user confirms the action.
    private void deleteSelectedClaim() {
        int row = claimTable.getSelectedRow();
        if (row < 0) {
            showError("Select a claim first.");
            return;
        }
        String id = claimModel.getValueAt(row, 0).toString();
        // The confirmation dialog protects against an accidental deletion.
        int answer = JOptionPane.showConfirmDialog(this, "Delete claim " + id + "?",
                "Confirm deletion", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            try {
                if (!manager.deleteClaim(id)) showMessage("Claim not found.");
                refreshTables();
            } catch (RuntimeException ex) {
                // An approved claim cannot be deleted, and the manager's message explains this.
                showError(ex.getMessage());
            }
        }
    }

    // The method deletes the selected recovery record after the user confirms the action.
    private void deleteSelectedRecovery() {
        int row = recoveryTable.getSelectedRow();
        if (row < 0) {
            showError("Select a recovery record first.");
            return;
        }
        String id = recoveryModel.getValueAt(row, 0).toString();
        if (JOptionPane.showConfirmDialog(this, "Delete recovery " + id + "?",
                "Confirm deletion", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            manager.deleteRecovery(id);
            refreshTables();
        }
    }

    // The method clears both tables and fills them again from the saved records.
    // It is called after every change, so the tables always match the data.
    private void refreshTables() {
        claimModel.setRowCount(0);
        for (Claim claim : manager.getClaims()) {
            claimModel.addRow(new Object[]{
                claim.getClaimId(), claim.getItemId(), claim.getClaimantName(),
                claim.getOwnershipEvidence(), claim.getStatus(), claim.getDecisionNote()
            });
        }

        recoveryModel.setRowCount(0);
        for (Recovery recovery : manager.getRecoveries()) {
            recoveryModel.addRow(new Object[]{
                recovery.getRecoveryId(), recovery.getItemId(),
                recovery.getItemCondition(), recovery.getDestination(),
                recovery.getHandlingNote()
            });
        }
    }

    // The method shows an information dialog with the given message.
    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "ReFind", JOptionPane.INFORMATION_MESSAGE);
    }

    // The method shows an error dialog, which uses an error icon so the user notices the problem.
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "ReFind - Error", JOptionPane.ERROR_MESSAGE);
    }

    // The main method starts the program.
    // The window is created on the Swing event thread, which is the safe way to build a Swing interface.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClaimsRecoveryGUI().setVisible(true));
    }
}
