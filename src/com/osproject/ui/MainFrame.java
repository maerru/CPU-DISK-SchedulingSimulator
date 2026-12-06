package com.osproject.ui;

import com.osproject.cpu.SjfScheduler;
import com.osproject.cpu.SrtfScheduler;
import com.osproject.disk.CScanScheduler;
import com.osproject.disk.ScanScheduler;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;

/**
 * Main application frame managing navigation across the Main Menu and all four algorithm modules.
 */
public class MainFrame extends JFrame {

    public static final String CARD_MENU = "MENU";
    public static final String CARD_SJF = "SJF";
    public static final String CARD_SRTF = "SRTF";
    public static final String CARD_SCAN = "SCAN";
    public static final String CARD_CSCAN = "CSCAN";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardContainer = new JPanel(cardLayout);

    public MainFrame() {
        super("CPU & Disk Scheduling Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1150, 760);
        setMinimumSize(new Dimension(960, 640));

        Runnable backToMenu = new Runnable() {
            @Override
            public void run() {
                showCard(CARD_MENU);
            }
        };

        MainMenuPanel menuPanel = new MainMenuPanel(new MainMenuPanel.NavigationListener() {
            @Override
            public void onNavigate(String cardName) {
                showCard(cardName);
            }

            @Override
            public void onAbout() {
                showAboutDialog();
            }

            @Override
            public void onExit() {
                System.exit(0);
            }
        });

        cardContainer.add(menuPanel, CARD_MENU);
        cardContainer.add(new CpuModulePanel(new SjfScheduler(), backToMenu), CARD_SJF);
        cardContainer.add(new CpuModulePanel(new SrtfScheduler(), backToMenu), CARD_SRTF);
        cardContainer.add(new DiskModulePanel(new ScanScheduler(), backToMenu), CARD_SCAN);
        cardContainer.add(new DiskModulePanel(new CScanScheduler(), backToMenu), CARD_CSCAN);

        setContentPane(cardContainer);
        setJMenuBar(buildMenuBar());
        setLocationRelativeTo(null);
        showCard(CARD_MENU);
    }

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        JMenuItem mainMenuItem = new JMenuItem("Main Menu");
        mainMenuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showCard(CARD_MENU);
            }
        });
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        fileMenu.add(mainMenuItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu cpuMenu = new JMenu("CPU Scheduling");
        JMenuItem sjfItem = new JMenuItem("SJF (Andrei Isaiah Bryle Co)");
        sjfItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showCard(CARD_SJF);
            }
        });
        JMenuItem srtfItem = new JMenuItem("SRTF (Diana Jhane Tagal)");
        srtfItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showCard(CARD_SRTF);
            }
        });
        cpuMenu.add(sjfItem);
        cpuMenu.add(srtfItem);

        JMenu diskMenu = new JMenu("Disk Scheduling");
        JMenuItem scanItem = new JMenuItem("SCAN (Manoah Linuel Dane)");
        scanItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showCard(CARD_SCAN);
            }
        });
        JMenuItem cscanItem = new JMenuItem("C-SCAN (Manoah Linuel Dane)");
        cscanItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showCard(CARD_CSCAN);
            }
        });
        diskMenu.add(scanItem);
        diskMenu.add(cscanItem);

        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showAboutDialog();
            }
        });
        helpMenu.add(aboutItem);

        bar.add(fileMenu);
        bar.add(cpuMenu);
        bar.add(diskMenu);
        bar.add(helpMenu);
        return bar;
    }

    public void showCard(String cardName) {
        cardLayout.show(cardContainer, cardName);
    }

    private void showAboutDialog() {
        AboutDialog dlg = new AboutDialog(this);
        dlg.setVisible(true);
    }
}
