package com.osproject.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Main menu dashboard grouping CPU Scheduling and Disk Scheduling modules.
 */
public class MainMenuPanel extends JPanel {

    public interface NavigationListener {
        void onNavigate(String cardName);

        void onAbout();

        void onExit();
    }

    public MainMenuPanel(final NavigationListener listener) {
        setLayout(new BorderLayout(16, 16));
        setBackground(new Color(244, 247, 251));

        // Top Banner
        JPanel banner = new JPanel(new BorderLayout(6, 6));
        banner.setBackground(new Color(28, 56, 92));
        banner.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        JLabel title = new JLabel("CPU & Disk Scheduling Simulator");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Interactive Operating Systems Simulator — Verifiable Step-by-Step Results");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(new Color(203, 213, 225));

        banner.add(title, BorderLayout.NORTH);
        banner.add(subtitle, BorderLayout.SOUTH);
        add(banner, BorderLayout.NORTH);

        // Center Cards Container
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setOpaque(false);
        centerWrapper.setBorder(BorderFactory.createEmptyBorder(10, 32, 10, 32));

        JPanel groupsPanel = new JPanel(new GridLayout(1, 2, 24, 0));
        groupsPanel.setOpaque(false);

        // CPU Scheduling Group
        JPanel cpuGroup = createGroupPanel("CPU Scheduling", new Color(37, 99, 235));
        cpuGroup.add(createAlgorithmCard(
                "Shortest Job First (SJF)",
                "Non-preemptive CPU scheduling",
                "Owner: Andrei Isaiah Bryle Co",
                new Color(37, 99, 235),
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        listener.onNavigate(MainFrame.CARD_SJF);
                    }
                }));
        cpuGroup.add(createAlgorithmCard(
                "Shortest Remaining Time First (SRTF)",
                "Preemptive CPU scheduling",
                "Owner: Diana Jhane Tagal",
                new Color(37, 99, 235),
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        listener.onNavigate(MainFrame.CARD_SRTF);
                    }
                }));

        // Disk Scheduling Group
        JPanel diskGroup = createGroupPanel("Disk Scheduling", new Color(13, 148, 136));
        diskGroup.add(createAlgorithmCard(
                "SCAN (Elevator)",
                "Sweeps to physical disk end and reverses",
                "Owner: Manoah Linuel Dane",
                new Color(13, 148, 136),
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        listener.onNavigate(MainFrame.CARD_SCAN);
                    }
                }));
        diskGroup.add(createAlgorithmCard(
                "C-SCAN (Circular SCAN)",
                "Sweeps one direction and jumps to opposite end",
                "Owner: Manoah Linuel Dane",
                new Color(13, 148, 136),
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        listener.onNavigate(MainFrame.CARD_CSCAN);
                    }
                }));

        groupsPanel.add(cpuGroup);
        groupsPanel.add(diskGroup);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(8, 0, 8, 0);
        centerWrapper.add(groupsPanel, gbc);

        add(centerWrapper, BorderLayout.CENTER);

        // Footer with About and Exit
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        footer.setBackground(new Color(236, 241, 248));
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(203, 213, 225)));

        JButton aboutBtn = new JButton("About");
        aboutBtn.setPreferredSize(new Dimension(110, 34));
        aboutBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        aboutBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                listener.onAbout();
            }
        });

        JButton exitBtn = new JButton("Exit");
        exitBtn.setPreferredSize(new Dimension(110, 34));
        exitBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        exitBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                listener.onExit();
            }
        });

        footer.add(aboutBtn);
        footer.add(exitBtn);
        add(footer, BorderLayout.SOUTH);
    }

    private JPanel createGroupPanel(String title, Color accent) {
        JPanel panel = new JPanel(new GridLayout(3, 1, 12, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(18, 20, 20, 20)));

        JLabel header = new JLabel(title, SwingConstants.LEFT);
        header.setFont(new Font("SansSerif", Font.BOLD, 18));
        header.setForeground(accent);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, accent));
        panel.add(header);

        return panel;
    }

    private JButton createAlgorithmCard(
            String name,
            String desc,
            String owner,
            Color accent,
            ActionListener action) {
        JButton btn = new JButton();
        btn.setLayout(new BorderLayout(4, 4));
        btn.setBackground(new Color(248, 250, 252));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));

        JLabel nameLbl = new JLabel(name);
        nameLbl.setFont(new Font("SansSerif", Font.BOLD, 15));
        nameLbl.setForeground(new Color(15, 23, 42));

        JLabel descLbl = new JLabel(desc);
        descLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        descLbl.setForeground(new Color(71, 85, 105));

        JLabel ownerLbl = new JLabel(owner);
        ownerLbl.setFont(new Font("SansSerif", Font.ITALIC, 11));
        ownerLbl.setForeground(accent);

        btn.add(nameLbl, BorderLayout.NORTH);
        btn.add(descLbl, BorderLayout.CENTER);
        btn.add(ownerLbl, BorderLayout.SOUTH);
        btn.addActionListener(action);
        return btn;
    }
}
