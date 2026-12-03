package com.osproject.ui;

import com.osproject.cpu.CpuProcess;
import com.osproject.cpu.CpuScheduler;
import com.osproject.cpu.CpuSimulationResult;
import com.osproject.cpu.ProcessResult;
import com.osproject.data.CpuProblemSet;
import com.osproject.data.SampleData;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Reusable Swing module panel for CPU Scheduling algorithms (SJF, SRTF).
 */
public class CpuModulePanel extends JPanel {

    private final CpuScheduler scheduler;
    private final Runnable onBackToMenu;

    private final DefaultTableModel inputModel;
    private final JTable inputTable;
    private final JSpinner processCountSpinner;

    private final GanttChartPanel ganttChartPanel = new GanttChartPanel();
    private final DefaultTableModel outputModel;
    private final JTable outputTable;

    private final JLabel avgWaitLabel = createMetricValueLabel("-");
    private final JLabel avgTatLabel = createMetricValueLabel("-");
    private final JLabel avgRespLabel = createMetricValueLabel("-");
    private final JLabel utilLabel = createMetricValueLabel("-");
    private final JLabel throughputLabel = createMetricValueLabel("-");

    public CpuModulePanel(CpuScheduler scheduler, Runnable onBackToMenu) {
        this.scheduler = scheduler;
        this.onBackToMenu = onBackToMenu;

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(244, 247, 251));
        setBorder(BorderFactory.createEmptyBorder(10, 14, 12, 14));

        // Header
        add(buildHeader(), BorderLayout.NORTH);

        // Input table model
        inputModel = new DefaultTableModel(new Object[] {"PID", "Arrival Time", "Burst Time"}, 0);
        inputTable = new JTable(inputModel);
        inputTable.setRowHeight(24);
        inputTable.getTableHeader().setReorderingAllowed(false);
        inputTable.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);

        processCountSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 50, 1));

        // Output table model (read-only)
        outputModel = new DefaultTableModel(
                new Object[] {"PID", "Arrival", "Burst", "Completion", "Turnaround", "Waiting", "Response"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        outputTable = new JTable(outputModel);
        outputTable.setRowHeight(24);
        outputTable.getTableHeader().setReorderingAllowed(false);

        JSplitPane mainSplit = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT, buildInputPanel(), buildOutputPanel());
        mainSplit.setDividerLocation(370);
        mainSplit.setResizeWeight(0.32);
        add(mainSplit, BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 4));
        header.setBackground(new Color(28, 56, 92));
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 2, 2));
        textPanel.setOpaque(false);

        JLabel title = new JLabel(scheduler.getName());
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Assigned Owner: " + scheduler.getOwner() + "  |  " + scheduler.getDescription());
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(new Color(203, 213, 225));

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
                BorderFactory.createTitledBorder("Process Input Table (Supports 10+ Processes)"),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)));

        // Row count controls
        JPanel countBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        countBar.setOpaque(false);
        countBar.add(new JLabel("Count:"));
        countBar.add(processCountSpinner);

        JButton applyCountBtn = new JButton("Set Rows");
        applyCountBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                setRowCount(((Number) processCountSpinner.getValue()).intValue());
            }
        });

        JButton addRowBtn = new JButton("+ Add");
        addRowBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                stopTableEditing();
                int nextPid = suggestNextPid();
                inputModel.addRow(new Object[] {nextPid, 0, 1});
                processCountSpinner.setValue(inputModel.getRowCount());
            }
        });

        JButton removeRowBtn = new JButton("- Remove");
        removeRowBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                stopTableEditing();
                int row = inputTable.getSelectedRow();
                if (row >= 0) {
                    inputModel.removeRow(row);
                } else if (inputModel.getRowCount() > 0) {
                    inputModel.removeRow(inputModel.getRowCount() - 1);
                }
                if (inputModel.getRowCount() >= 1) {
                    processCountSpinner.setValue(inputModel.getRowCount());
                }
            }
        });

        countBar.add(applyCountBtn);
        countBar.add(addRowBtn);
        countBar.add(removeRowBtn);
        panel.add(countBar, BorderLayout.NORTH);

        panel.add(new JScrollPane(inputTable), BorderLayout.CENTER);

        // Problem set & Run buttons
        JPanel actionsPanel = new JPanel(new GridLayout(3, 1, 6, 6));
        actionsPanel.setOpaque(false);

        JPanel setButtons = new JPanel(new GridLayout(1, 2, 6, 6));
        setButtons.setOpaque(false);

        JButton sampleBtn = new JButton("Load Sample Data");
        sampleBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                List<CpuProcess> sample = "SRTF".equals(scheduler.getShortName())
                        ? SampleData.getSrtfSampleProcesses()
                        : SampleData.getSjfSampleProcesses();
                loadProcessesIntoTable(sample);
            }
        });

        JButton randomBtn = new JButton("Randomize");
        randomBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadProcessesIntoTable(SampleData.generateRandomCpuSet());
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
                List<CpuProcess> current = tryReadProcessesQuietly();
                CpuProblemSet chosen = CustomProblemDialog.showCpuDialog(
                        SwingUtilities.getWindowAncestor(CpuModulePanel.this), current);
                if (chosen != null) {
                    loadProcessesIntoTable(chosen.getProcesses());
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
        runBtn.setBackground(new Color(37, 99, 235));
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

        // Gantt Chart section
        JPanel ganttContainer = new JPanel(new BorderLayout());
        ganttContainer.setBackground(Color.WHITE);
        ganttContainer.setBorder(BorderFactory.createTitledBorder("Gantt Chart (Time Scale Starting at 0)"));
        JScrollPane ganttScroll = new JScrollPane(ganttChartPanel);
        ganttScroll.setBorder(null);
        ganttScroll.setPreferredSize(new Dimension(700, 145));
        ganttContainer.add(ganttScroll, BorderLayout.CENTER);
        panel.add(ganttContainer, BorderLayout.NORTH);

        // Results Table
        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(Color.WHITE);
        tableContainer.setBorder(BorderFactory.createTitledBorder("Process Metrics Table"));
        tableContainer.add(new JScrollPane(outputTable), BorderLayout.CENTER);
        panel.add(tableContainer, BorderLayout.CENTER);

        // Summary Metrics Bar
        JPanel metricsBar = new JPanel(new GridLayout(1, 5, 8, 8));
        metricsBar.setBackground(Color.WHITE);
        metricsBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Summary Metrics"),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));

        metricsBar.add(createMetricCard("Avg Waiting Time", avgWaitLabel));
        metricsBar.add(createMetricCard("Avg Turnaround Time", avgTatLabel));
        metricsBar.add(createMetricCard("Avg Response Time", avgRespLabel));
        metricsBar.add(createMetricCard("CPU Utilization", utilLabel));
        metricsBar.add(createMetricCard("Throughput", throughputLabel));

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

    private void stopTableEditing() {
        if (inputTable.isEditing() && inputTable.getCellEditor() != null) {
            inputTable.getCellEditor().stopCellEditing();
        }
    }

    private int suggestNextPid() {
        int maxPid = 0;
        for (int r = 0; r < inputModel.getRowCount(); r++) {
            Object v = inputModel.getValueAt(r, 0);
            if (v != null) {
                try {
                    maxPid = Math.max(maxPid, Integer.parseInt(v.toString().trim()));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return maxPid + 1;
    }

    private void setRowCount(int target) {
        stopTableEditing();
        while (inputModel.getRowCount() < target) {
            inputModel.addRow(new Object[] {suggestNextPid(), 0, 1});
        }
        while (inputModel.getRowCount() > target) {
            inputModel.removeRow(inputModel.getRowCount() - 1);
        }
    }

    public void loadProcessesIntoTable(List<CpuProcess> processes) {
        stopTableEditing();
        inputModel.setRowCount(0);
        for (CpuProcess p : processes) {
            inputModel.addRow(new Object[] {p.getPid(), p.getArrivalTime(), p.getBurstTime()});
        }
        if (!processes.isEmpty()) {
            processCountSpinner.setValue(processes.size());
        }
    }

    private void resetAll() {
        stopTableEditing();
        inputModel.setRowCount(0);
        outputModel.setRowCount(0);
        ganttChartPanel.clear();
        avgWaitLabel.setText("-");
        avgTatLabel.setText("-");
        avgRespLabel.setText("-");
        utilLabel.setText("-");
        throughputLabel.setText("-");
    }

    private List<CpuProcess> tryReadProcessesQuietly() {
        try {
            return parseProcessesFromTable();
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private List<CpuProcess> parseProcessesFromTable() {
        stopTableEditing();
        int rowCount = inputModel.getRowCount();
        if (rowCount == 0) {
            throw new IllegalArgumentException(
                    "The process table is empty. Add processes or click 'Load Sample Data'.");
        }

        List<CpuProcess> processes = new ArrayList<CpuProcess>(rowCount);
        Set<Integer> seenPids = new HashSet<Integer>();

        for (int r = 0; r < rowCount; r++) {
            int rowNum = r + 1;
            int pid = parseIntCell(inputModel.getValueAt(r, 0), "PID", rowNum);
            int arrival = parseIntCell(inputModel.getValueAt(r, 1), "Arrival Time", rowNum);
            int burst = parseIntCell(inputModel.getValueAt(r, 2), "Burst Time", rowNum);

            if (pid <= 0) {
                throw new IllegalArgumentException("Row " + rowNum + ": PID must be a positive integer (> 0).");
            }
            if (!seenPids.add(pid)) {
                throw new IllegalArgumentException("Row " + rowNum + ": Duplicate PID " + pid + " is not allowed.");
            }
            if (arrival < 0) {
                throw new IllegalArgumentException("Row " + rowNum + ": Arrival Time cannot be negative.");
            }
            if (burst <= 0) {
                throw new IllegalArgumentException("Row " + rowNum + ": Burst Time must be greater than 0.");
            }

            processes.add(new CpuProcess(pid, arrival, burst));
        }

        return processes;
    }

    private int parseIntCell(Object value, String columnName, int rowNum) {
        if (value == null || value.toString().trim().isEmpty()) {
            throw new IllegalArgumentException("Row " + rowNum + ": " + columnName + " cannot be empty.");
        }
        try {
            return Integer.parseInt(value.toString().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Row " + rowNum + ": " + columnName + " ('" + value + "') must be a valid whole integer.");
        }
    }

    private void runSimulation() {
        try {
            List<CpuProcess> processes = parseProcessesFromTable();
            CpuSimulationResult result = scheduler.schedule(processes);

            ganttChartPanel.setSimulationData(result.getGanttSegments(), result.getTotalTime());

            outputModel.setRowCount(0);
            for (ProcessResult pr : result.getProcessResults()) {
                outputModel.addRow(new Object[] {
                    "P" + pr.getPid(),
                    pr.getArrivalTime(),
                    pr.getBurstTime(),
                    pr.getCompletionTime(),
                    pr.getTurnaroundTime(),
                    pr.getWaitingTime(),
                    pr.getResponseTime()
                });
            }

            avgWaitLabel.setText(String.format("%.2f", result.getAvgWaitingTime()));
            avgTatLabel.setText(String.format("%.2f", result.getAvgTurnaroundTime()));
            avgRespLabel.setText(String.format("%.2f", result.getAvgResponseTime()));
            utilLabel.setText(String.format("%.2f%%", result.getCpuUtilization()));
            throughputLabel.setText(String.format("%.4f / unit", result.getThroughput()));
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }
}
