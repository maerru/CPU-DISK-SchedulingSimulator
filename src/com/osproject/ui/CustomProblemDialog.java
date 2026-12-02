package com.osproject.ui;

import com.osproject.cpu.CpuProcess;
import com.osproject.data.CpuProblemSet;
import com.osproject.data.DiskProblemSet;
import com.osproject.data.SampleData;
import com.osproject.disk.DiskDirection;
import com.osproject.disk.DiskRequestInput;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Dialogs for creating, saving, and loading user-defined CPU and Disk problem sets.
 */
public final class CustomProblemDialog {

    private CustomProblemDialog() {
    }

    public static CpuProblemSet showCpuDialog(Window owner, List<CpuProcess> prefill) {
        final CpuCustomDialog dlg = new CpuCustomDialog(owner, prefill);
        dlg.setVisible(true);
        return dlg.getSelectedSet();
    }

    public static DiskProblemSet showDiskDialog(Window owner, DiskRequestInput prefill) {
        final DiskCustomDialog dlg = new DiskCustomDialog(owner, prefill);
        dlg.setVisible(true);
        return dlg.getSelectedSet();
    }

    private static final class CpuCustomDialog extends JDialog {
        private final JTextField nameField = new JTextField(20);
        private final DefaultTableModel tableModel;
        private final JTable table;
        private final DefaultListModel<CpuProblemSet> listModel = new DefaultListModel<CpuProblemSet>();
        private final JList<CpuProblemSet> savedList = new JList<CpuProblemSet>(listModel);
        private CpuProblemSet selectedSet = null;

        CpuCustomDialog(Window owner, List<CpuProcess> prefill) {
            super(owner, "Custom CPU Problem Sets", ModalityType.APPLICATION_MODAL);
            setLayout(new BorderLayout(10, 10));
            setPreferredSize(new Dimension(760, 440));

            tableModel = new DefaultTableModel(new Object[] {"PID", "Arrival Time", "Burst Time"}, 0);
            table = new JTable(tableModel);
            table.setRowHeight(24);
            table.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);

            if (prefill != null && !prefill.isEmpty()) {
                for (CpuProcess p : prefill) {
                    tableModel.addRow(new Object[] {p.getPid(), p.getArrivalTime(), p.getBurstTime()});
                }
            } else {
                tableModel.addRow(new Object[] {1, 0, 4});
                tableModel.addRow(new Object[] {2, 1, 3});
            }

            refreshSavedList();

            // Left: Create new custom set
            JPanel createPanel = new JPanel(new BorderLayout(8, 8));
            createPanel.setBorder(BorderFactory.createTitledBorder("Create & Save New Problem Set"));

            JPanel topForm = new JPanel(new FlowLayout(FlowLayout.LEFT));
            topForm.add(new JLabel("Set Name:"));
            nameField.setText("Custom CPU Set " + (SampleData.getCustomCpuSets().size() + 1));
            topForm.add(nameField);
            createPanel.add(topForm, BorderLayout.NORTH);

            createPanel.add(new JScrollPane(table), BorderLayout.CENTER);

            JPanel createActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
            JButton addRowBtn = new JButton("+ Row");
            JButton removeRowBtn = new JButton("- Row");
            JButton saveAndLoadBtn = new JButton("Save & Load into Simulator");

            addRowBtn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    stopEditing();
                    int nextPid = tableModel.getRowCount() + 1;
                    tableModel.addRow(new Object[] {nextPid, 0, 1});
                }
            });
            removeRowBtn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    stopEditing();
                    int row = table.getSelectedRow();
                    if (row >= 0) {
                        tableModel.removeRow(row);
                    } else if (tableModel.getRowCount() > 0) {
                        tableModel.removeRow(tableModel.getRowCount() - 1);
                    }
                }
            });
            saveAndLoadBtn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    onSaveAndLoad();
                }
            });

            createActions.add(addRowBtn);
            createActions.add(removeRowBtn);
            createActions.add(saveAndLoadBtn);
            createPanel.add(createActions, BorderLayout.SOUTH);

            // Right: Saved custom sets
            JPanel savedPanel = new JPanel(new BorderLayout(8, 8));
            savedPanel.setBorder(BorderFactory.createTitledBorder("Saved Custom Sets"));
            savedList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            savedPanel.add(new JScrollPane(savedList), BorderLayout.CENTER);

            JButton loadSelectedBtn = new JButton("Load Selected Set");
            loadSelectedBtn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    CpuProblemSet chosen = savedList.getSelectedValue();
                    if (chosen == null) {
                        JOptionPane.showMessageDialog(
                                CpuCustomDialog.this,
                                "Please select a saved problem set from the list.",
                                "No Selection",
                                JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    selectedSet = chosen;
                    dispose();
                }
            });
            savedPanel.add(loadSelectedBtn, BorderLayout.SOUTH);

            JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, createPanel, savedPanel);
            split.setDividerLocation(460);
            split.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
            add(split, BorderLayout.CENTER);

            JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton cancelBtn = new JButton("Close");
            cancelBtn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    dispose();
                }
            });
            footer.add(cancelBtn);
            add(footer, BorderLayout.SOUTH);

            pack();
            setLocationRelativeTo(owner);
        }

        private void stopEditing() {
            if (table.isEditing() && table.getCellEditor() != null) {
                table.getCellEditor().stopCellEditing();
            }
        }

        private void refreshSavedList() {
            listModel.clear();
            for (CpuProblemSet set : SampleData.getCustomCpuSets()) {
                listModel.addElement(set);
            }
        }

        private void onSaveAndLoad() {
            stopEditing();
            String name = nameField.getText() == null ? "" : nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this, "Please enter a name for the problem set.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (tableModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(
                        this, "Please add at least one process row.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            List<CpuProcess> list = new ArrayList<CpuProcess>();
            Set<Integer> seenPids = new HashSet<Integer>();
            for (int r = 0; r < tableModel.getRowCount(); r++) {
                try {
                    int pid = parseCellInt(tableModel.getValueAt(r, 0), "PID", r + 1);
                    int at = parseCellInt(tableModel.getValueAt(r, 1), "Arrival Time", r + 1);
                    int bt = parseCellInt(tableModel.getValueAt(r, 2), "Burst Time", r + 1);
                    if (!seenPids.add(pid)) {
                        throw new IllegalArgumentException("Duplicate PID " + pid + " at row " + (r + 1) + ".");
                    }
                    list.add(new CpuProcess(pid, at, bt));
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            CpuProblemSet newSet = new CpuProblemSet(name, list);
            SampleData.addCustomCpuSet(newSet);
            refreshSavedList();
            selectedSet = newSet;
            dispose();
        }

        private int parseCellInt(Object val, String colName, int rowNum) {
            if (val == null || val.toString().trim().isEmpty()) {
                throw new IllegalArgumentException(colName + " at row " + rowNum + " cannot be empty.");
            }
            try {
                return Integer.parseInt(val.toString().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(colName + " at row " + rowNum + " must be a whole integer.");
            }
        }

        CpuProblemSet getSelectedSet() {
            return selectedSet;
        }
    }

    private static final class DiskCustomDialog extends JDialog {
        private final JTextField nameField = new JTextField(20);
        private final JTextArea queueArea = new JTextArea(4, 24);
        private final JTextField headField = new JTextField(8);
        private final JTextField diskSizeField = new JTextField(8);
        private final JComboBox<DiskDirection> directionBox = new JComboBox<DiskDirection>(DiskDirection.values());
        private final DefaultListModel<DiskProblemSet> listModel = new DefaultListModel<DiskProblemSet>();
        private final JList<DiskProblemSet> savedList = new JList<DiskProblemSet>(listModel);
        private DiskProblemSet selectedSet = null;

        DiskCustomDialog(Window owner, DiskRequestInput prefill) {
            super(owner, "Custom Disk Problem Sets", ModalityType.APPLICATION_MODAL);
            setLayout(new BorderLayout(10, 10));
            setPreferredSize(new Dimension(760, 420));

            nameField.setText("Custom Disk Set " + (SampleData.getCustomDiskSets().size() + 1));
            if (prefill != null) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < prefill.getRequests().size(); i++) {
                    if (i > 0) {
                        sb.append(", ");
                    }
                    sb.append(prefill.getRequests().get(i));
                }
                queueArea.setText(sb.toString());
                headField.setText(String.valueOf(prefill.getInitialHead()));
                diskSizeField.setText(String.valueOf(prefill.getDiskSize()));
                directionBox.setSelectedItem(prefill.getDirection());
            } else {
                diskSizeField.setText("200");
                headField.setText("50");
                queueArea.setText("82, 170, 43, 140, 24, 16, 190");
            }
            queueArea.setLineWrap(true);
            queueArea.setWrapStyleWord(true);

            refreshSavedList();

            // Left: Create new custom set
            JPanel createPanel = new JPanel(new GridBagLayout());
            createPanel.setBorder(BorderFactory.createTitledBorder("Create & Save New Problem Set"));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 6, 5, 6);
            gbc.anchor = GridBagConstraints.WEST;
            gbc.fill = GridBagConstraints.HORIZONTAL;

            gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
            createPanel.add(new JLabel("Set Name:"), gbc);
            gbc.gridx = 1; gbc.weightx = 1;
            createPanel.add(nameField, gbc);

            gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
            createPanel.add(new JLabel("Disk Size (N):"), gbc);
            gbc.gridx = 1; gbc.weightx = 1;
            createPanel.add(diskSizeField, gbc);

            gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
            createPanel.add(new JLabel("Initial Head:"), gbc);
            gbc.gridx = 1; gbc.weightx = 1;
            createPanel.add(headField, gbc);

            gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
            createPanel.add(new JLabel("Direction:"), gbc);
            gbc.gridx = 1; gbc.weightx = 1;
            createPanel.add(directionBox, gbc);

            gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0; gbc.anchor = GridBagConstraints.NORTHWEST;
            createPanel.add(new JLabel("Request Queue:"), gbc);
            gbc.gridx = 1; gbc.weightx = 1; gbc.weighty = 1; gbc.fill = GridBagConstraints.BOTH;
            createPanel.add(new JScrollPane(queueArea), gbc);

            JButton saveAndLoadBtn = new JButton("Save & Load into Simulator");
            saveAndLoadBtn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    onSaveAndLoad();
                }
            });
            gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; gbc.weighty = 0; gbc.fill = GridBagConstraints.HORIZONTAL;
            createPanel.add(saveAndLoadBtn, gbc);

            // Right: Saved custom sets
            JPanel savedPanel = new JPanel(new BorderLayout(8, 8));
            savedPanel.setBorder(BorderFactory.createTitledBorder("Saved Custom Sets"));
            savedList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            savedPanel.add(new JScrollPane(savedList), BorderLayout.CENTER);

            JButton loadSelectedBtn = new JButton("Load Selected Set");
            loadSelectedBtn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    DiskProblemSet chosen = savedList.getSelectedValue();
                    if (chosen == null) {
                        JOptionPane.showMessageDialog(
                                DiskCustomDialog.this,
                                "Please select a saved problem set from the list.",
                                "No Selection",
                                JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    selectedSet = chosen;
                    dispose();
                }
            });
            savedPanel.add(loadSelectedBtn, BorderLayout.SOUTH);

            JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, createPanel, savedPanel);
            split.setDividerLocation(450);
            split.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
            add(split, BorderLayout.CENTER);

            JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton cancelBtn = new JButton("Close");
            cancelBtn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    dispose();
                }
            });
            footer.add(cancelBtn);
            add(footer, BorderLayout.SOUTH);

            pack();
            setLocationRelativeTo(owner);
        }

        private void refreshSavedList() {
            listModel.clear();
            for (DiskProblemSet set : SampleData.getCustomDiskSets()) {
                listModel.addElement(set);
            }
        }

        private void onSaveAndLoad() {
            String name = nameField.getText() == null ? "" : nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this, "Please enter a name for the problem set.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                int diskSize = parseFieldInt(diskSizeField.getText(), "Disk Size");
                int head = parseFieldInt(headField.getText(), "Initial Head");
                List<Integer> requests = DiskModulePanel.parseQueueText(queueArea.getText(), diskSize);
                DiskDirection dir = (DiskDirection) directionBox.getSelectedItem();
                DiskRequestInput input = new DiskRequestInput(requests, head, diskSize, dir);
                DiskProblemSet newSet = new DiskProblemSet(name, input);
                SampleData.addCustomDiskSet(newSet);
                refreshSavedList();
                selectedSet = newSet;
                dispose();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        private int parseFieldInt(String text, String label) {
            String trimmed = text == null ? "" : text.trim();
            if (trimmed.isEmpty()) {
                throw new IllegalArgumentException(label + " cannot be empty.");
            }
            try {
                return Integer.parseInt(trimmed);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(label + " must be a whole integer.");
            }
        }

        DiskProblemSet getSelectedSet() {
            return selectedSet;
        }
    }
}
