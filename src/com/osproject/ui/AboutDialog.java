package com.osproject.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * About dialog displaying project information, group number, and members.
 */
public class AboutDialog extends JDialog {

    public AboutDialog(Frame owner) {
        super(owner, "About Scheduling Simulator", true);
        initUi();
    }

    private void initUi() {
        setLayout(new BorderLayout(12, 12));
        setResizable(false);

        JPanel headerPanel = new JPanel(new BorderLayout(4, 4));
        headerPanel.setBackground(new Color(28, 56, 92));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel titleLabel = new JLabel("CPU & Disk Scheduling Simulator");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Operating Systems Final Project — Standalone Java Swing Application");
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(210, 224, 240));

        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        JPanel bodyPanel = new JPanel(new BorderLayout(10, 10));
        bodyPanel.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));

        JLabel groupLabel = new JLabel("Group Number: Not Assigned");
        groupLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        bodyPanel.add(groupLabel, BorderLayout.NORTH);

        JPanel membersPanel = new JPanel(new GridLayout(4, 2, 10, 8));
        membersPanel.setBorder(BorderFactory.createTitledBorder("Group Members & Assigned Algorithms"));

        JLabel colMember = new JLabel("Member");
        colMember.setFont(new Font("SansSerif", Font.BOLD, 12));
        JLabel colAlgo = new JLabel("Assigned Algorithms");
        colAlgo.setFont(new Font("SansSerif", Font.BOLD, 12));
        membersPanel.add(colMember);
        membersPanel.add(colAlgo);

        membersPanel.add(new JLabel("Manoah Linuel Dane"));
        membersPanel.add(new JLabel("SCAN, C-SCAN (Disk Scheduling)"));

        membersPanel.add(new JLabel("Andrei Isaiah Bryle Co"));
        membersPanel.add(new JLabel("SJF (CPU Scheduling)"));

        membersPanel.add(new JLabel("Diana Jhane Tagal"));
        membersPanel.add(new JLabel("SRTF (CPU Scheduling)"));

        bodyPanel.add(membersPanel, BorderLayout.CENTER);

        add(bodyPanel, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footerPanel.setBorder(BorderFactory.createEmptyBorder(0, 14, 10, 14));
        JButton closeBtn = new JButton("Close");
        closeBtn.setPreferredSize(new Dimension(90, 30));
        closeBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        footerPanel.add(closeBtn);
        add(footerPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(getOwner());
    }
}
