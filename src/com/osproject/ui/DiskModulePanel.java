package com.osproject.ui;

import com.osproject.data.DiskProblemSet;
import com.osproject.data.SampleData;
import com.osproject.disk.DiskDirection;
import com.osproject.disk.DiskRequestInput;
import com.osproject.disk.DiskScheduler;
import com.osproject.disk.DiskSimulationResult;
import com.osproject.disk.DiskStep;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Reusable Swing module panel for Disk Scheduling algorithms (SCAN, C-SCAN).
 */
public class DiskModulePanel extends JPanel {

    private final DiskScheduler scheduler;
    private final Runnable onBackToMenu;

    private final JTextArea queueArea = new JTextArea(4, 24);
    private final JLabel queueCountLabel = new JLabel("Requests: 0");
    private final JTextField headField = new JTextField(10);
    private final JTextField diskSizeField = new JTextField("200", 10);
    private final JComboBox<DiskDirection> directionBox = new JComboBox<DiskDirection>(DiskDirection.values());

    private final DiskPathPanel diskPathPanel = new DiskPathPanel();
    private final JTextArea seekSequenceArea = new JTextArea(2, 40);
    private final DefaultTableModel stepsModel;
    private final JTable stepsTable;

    private final JLabel totalMovementLabel = createMetricValueLabel("-");
    private final JLabel avgSeekLabel = createMetricValueLabel("-");
    private final JLabel requestsServedLabel = createMetricValueLabel("-");

    public DiskModulePanel(DiskScheduler scheduler, Runnable onBackToMenu) {
        this.scheduler = scheduler;
        this.onBackToMenu = onBackToMenu;

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(244, 247, 251));
        setBorder(BorderFactory.createEmptyBorder(10, 14, 12, 14));

        add(buildHeader(), BorderLayout.NORTH);

        stepsModel = new DefaultTableModel(new Object[] {"Step", "From", "To", "Movement", "Type"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        stepsTable = new JTable(stepsModel);
        stepsTable.setRowHeight(23);
        stepsTable.getTableHeader().setReorderingAllowed(false);

        JSplitPane mainSplit = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT, buildInputPanel(), buildOutputPanel());
        mainSplit.setDividerLocation(370);
        mainSplit.setResizeWeight(0.32);
        add(mainSplit, BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 4));
        header.setBackground(new Color(15, 118, 110));
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 2, 2));
        textPanel.setOpaque(false);

        JLabel title = new JLabel(scheduler.getName());
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Assigned Owner: " + scheduler.getOwner() + "  |  " + scheduler.getDescription());
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(new Color(204, 251, 241));

        textPanel.add(title);
        textPanel.add(sub);
        header.add(textPanel, BorderLayout.CENTER);

        JButton backBtn = new JButton("Back to Main Menu");
        backBtn.setFocusPainted(false);
        backBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onBackToMenu.run();
            }
        });
        header.add(backBtn, BorderLayout.EAST);

        return header;
    }

    private JPanel buildInputPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Disk Parameters & Request Queue (Supports 20+ Requests)"),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 4, 5, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        form.add(new JLabel("Disk Size (N, 0..N-1):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(diskSizeField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        form.add(new JLabel("Initial Head Position:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(headField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        form.add(new JLabel("Initial Direction:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(directionBox, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; gbc.weightx = 1;
        JPanel queueHeader = new JPanel(new BorderLayout());
        queueHeader.setOpaque(false);
        queueHeader.add(new JLabel("Request Queue (comma or space separated):"), BorderLayout.WEST);
        queueCountLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        queueCountLabel.setForeground(new Color(15, 118, 110));
        queueHeader.add(queueCountLabel, BorderLayout.EAST);
        form.add(queueHeader, gbc);

        queueArea.setLineWrap(true);
        queueArea.setWrapStyleWord(true);
        queueArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        queueArea.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateQueueCount();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateQueueCount();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateQueueCount();
            }
        });

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.weighty = 1; gbc.fill = GridBagConstraints.BOTH;
        form.add(new JScrollPane(queueArea), gbc);

        panel.add(form, BorderLayout.CENTER);

        // Action buttons
        JPanel actionsPanel = new JPanel(new GridLayout(3, 1, 6, 6));
        actionsPanel.setOpaque(false);

        JPanel setButtons = new JPanel(new GridLayout(1, 2, 6, 6));
        setButtons.setOpaque(false);

        JButton sampleBtn = new JButton("Load Sample Data");
        sampleBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                DiskRequestInput sample = "C-SCAN".equals(scheduler.getShortName())
                        ? SampleData.getCScanSampleInput()
                        : SampleData.getScanSampleInput();
                loadInput(sample);
            }
        });

        JButton randomBtn = new JButton("Randomize");
        randomBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int diskSize = 200;
                try {
                    int parsed = Integer.parseInt(diskSizeField.getText().trim());
                    if (parsed >= 2) {
                        diskSize = parsed;
                    }
                } catch (NumberFormatException ignored) {
                }
                loadInput(SampleData.generateRandomDiskSet(diskSize));
            }
        });

        setButtons.add(sampleBtn);
        setButtons.add(randomBtn);

        JPanel customResetButtons = new JPanel(new GridLayout(1, 2, 6, 6));
        customResetButtons.setOpaque(false);

        JButton customBtn = new JButton("Custom Problem Set...");
        customBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                DiskRequestInput current = tryReadInputQuietly();
                DiskProblemSet chosen = CustomProblemDialog.showDiskDialog(
                        SwingUtilities.getWindowAncestor(DiskModulePanel.this), current);
                if (chosen != null) {
                    loadInput(chosen.getInput());
                }
            }
        });

        JButton clearBtn = new JButton("Reset / Clear");
        clearBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resetAll();
            }
        });

        customResetButtons.add(customBtn);
        customResetButtons.add(clearBtn);

        JButton runBtn = new JButton("Run Simulation");
        runBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        runBtn.setBackground(new Color(15, 118, 110));
        runBtn.setForeground(Color.WHITE);
        runBtn.setOpaque(true);
        runBtn.setPreferredSize(new Dimension(120, 36));
        runBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                runSimulation();
            }
        });

        actionsPanel.add(setButtons);
        actionsPanel.add(customResetButtons);
        actionsPanel.add(runBtn);
        panel.add(actionsPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildOutputPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setOpaque(false);

        // Top: Order of Service
        JPanel seqPanel = new JPanel(new BorderLayout());
        seqPanel.setBackground(Color.WHITE);
        seqPanel.setBorder(BorderFactory.createTitledBorder("Order of Service (Seek Sequence)"));
        seekSequenceArea.setEditable(false);
        seekSequenceArea.setLineWrap(true);
        seekSequenceArea.setWrapStyleWord(true);
        seekSequenceArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        seekSequenceArea.setBackground(new Color(248, 250, 252));
        seqPanel.add(new JScrollPane(seekSequenceArea), BorderLayout.CENTER);
        panel.add(seqPanel, BorderLayout.NORTH);

        // Center: Split between Graph and Step Table
        JPanel graphPanel = new JPanel(new BorderLayout());
        graphPanel.setBackground(Color.WHITE);
        graphPanel.setBorder(BorderFactory.createTitledBorder("Head Movement Path Graph"));
        JScrollPane graphScroll = new JScrollPane(diskPathPanel);
        graphScroll.setBorder(null);
        graphPanel.add(graphScroll, BorderLayout.CENTER);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createTitledBorder("Step-by-Step Head Movement"));
        tablePanel.add(new JScrollPane(stepsTable), BorderLayout.CENTER);

        JSplitPane centerSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, graphPanel, tablePanel);
        centerSplit.setDividerLocation(290);
        centerSplit.setResizeWeight(0.55);
        panel.add(centerSplit, BorderLayout.CENTER);

        // Bottom: Summary Metrics
        JPanel metricsBar = new JPanel(new GridLayout(1, 3, 10, 8));
        metricsBar.setBackground(Color.WHITE);
        metricsBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Summary Metrics"),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));

        metricsBar.add(createMetricCard("Total Head Movement", totalMovementLabel));
        metricsBar.add(createMetricCard("Average Seek Distance", avgSeekLabel));
        metricsBar.add(createMetricCard("Requests Served", requestsServedLabel));

        panel.add(metricsBar, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createMetricCard(String title, JLabel valueLabel) {
        JPanel card = new JPanel(new GridLayout(2, 1, 2, 2));
        card.setBackground(new Color(248, 250, 252));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        JLabel t = new JLabel(title);
        t.setFont(new Font("SansSerif", Font.PLAIN, 11));
        t.setForeground(new Color(71, 85, 105));
        card.add(t);
        card.add(valueLabel);
        return card;
    }

    private static JLabel createMetricValueLabel(String initial) {
        JLabel lbl = new JLabel(initial);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 15));
        lbl.setForeground(new Color(15, 23, 42));
        return lbl;
    }

    private void updateQueueCount() {
        String text = queueArea.getText().trim();
        if (text.isEmpty()) {
            queueCountLabel.setText("Requests: 0");
            return;
        }
        String[] tokens = text.split("[,\\s]+");
        int count = 0;
        for (String t : tokens) {
            if (!t.isEmpty()) {
                count++;
            }
        }
        queueCountLabel.setText("Requests: " + count);
    }

    public void loadInput(DiskRequestInput input) {
        diskSizeField.setText(String.valueOf(input.getDiskSize()));
        headField.setText(String.valueOf(input.getInitialHead()));
        directionBox.setSelectedItem(input.getDirection());

        StringBuilder sb = new StringBuilder();
        List<Integer> reqs = input.getRequests();
        for (int i = 0; i < reqs.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(reqs.get(i));
        }
        queueArea.setText(sb.toString());
        updateQueueCount();
    }

    private void resetAll() {
        diskSizeField.setText("200");
        headField.setText("");
        queueArea.setText("");
        directionBox.setSelectedIndex(0);
        seekSequenceArea.setText("");
        stepsModel.setRowCount(0);
        diskPathPanel.clear();
        totalMovementLabel.setText("-");
        avgSeekLabel.setText("-");
        requestsServedLabel.setText("-");
        updateQueueCount();
    }

    private DiskRequestInput tryReadInputQuietly() {
        try {
            return parseInput();
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private DiskRequestInput parseInput() {
        int diskSize = parseIntField(diskSizeField.getText(), "Disk Size");
        if (diskSize < 2) {
            throw new IllegalArgumentException("Disk Size must be at least 2 (cylinders 0 to N-1).");
        }

        int head = parseIntField(headField.getText(), "Initial Head Position");
        if (head < 0 || head >= diskSize) {
            throw new IllegalArgumentException(
                    "Initial Head Position must be between 0 and " + (diskSize - 1) + ".");
        }

        List<Integer> requests = parseQueueText(queueArea.getText(), diskSize);
        DiskDirection direction = (DiskDirection) directionBox.getSelectedItem();
        return new DiskRequestInput(requests, head, diskSize, direction);
    }

    private int parseIntField(String text, String fieldName) {
        String trimmed = text == null ? "" : text.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        try {
            return Integer.parseInt(trimmed);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " ('" + trimmed + "') must be a valid whole integer.");
        }
    }

    public static List<Integer> parseQueueText(String text, int diskSize) {
        String trimmed = text == null ? "" : text.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(
                    "Request Queue cannot be empty. Enter cylinder numbers or click 'Load Sample Data'.");
        }
        String[] tokens = trimmed.split("[,\\s]+");
        List<Integer> requests = new ArrayList<Integer>();
        for (String token : tokens) {
            if (token.isEmpty()) {
                continue;
            }
            int cyl;
            try {
                cyl = Integer.parseInt(token);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "Invalid cylinder number '" + token + "' in Request Queue. Only whole integers are allowed.");
            }
            if (cyl < 0 || cyl >= diskSize) {
                throw new IllegalArgumentException(
                        "Cylinder " + cyl + " is out of range. Allowed range is 0 to " + (diskSize - 1) + ".");
            }
            requests.add(cyl);
        }
        if (requests.isEmpty()) {
            throw new IllegalArgumentException("Request Queue must contain at least one cylinder number.");
        }
        return requests;
    }

    private void runSimulation() {
        try {
            DiskRequestInput input = parseInput();
            DiskSimulationResult result = scheduler.schedule(input);

            StringBuilder seqSb = new StringBuilder();
            List<Integer> seq = result.getSeekSequence();
            for (int i = 0; i < seq.size(); i++) {
                if (i > 0) {
                    seqSb.append(" -> ");
                }
                seqSb.append(seq.get(i));
            }
            seekSequenceArea.setText(seqSb.toString());

            stepsModel.setRowCount(0);
            for (DiskStep step : result.getSteps()) {
                stepsModel.addRow(new Object[] {
                    step.getStepNumber(),
                    step.getFromCylinder(),
                    step.getToCylinder(),
                    step.getMovement(),
                    step.getType().getLabel()
                });
            }

            diskPathPanel.setResult(result);

            totalMovementLabel.setText(result.getTotalHeadMovement() + " cylinders");
            avgSeekLabel.setText(String.format("%.2f cylinders", result.getAverageSeekDistance()));
            requestsServedLabel.setText(String.valueOf(result.getRequestCount()));
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }
}
