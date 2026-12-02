package com.osproject.ui;

import com.osproject.cpu.GanttSegment;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Collections;
import java.util.List;
import javax.swing.JPanel;

/**
 * Custom Swing panel that renders a proportional time-scale Gantt chart.
 */
public class GanttChartPanel extends JPanel {

    private static final Color[] PALETTE = new Color[] {
        new Color(59, 130, 246),
        new Color(16, 185, 129),
        new Color(245, 158, 11),
        new Color(139, 92, 246),
        new Color(236, 72, 153),
        new Color(20, 184, 166),
        new Color(249, 115, 22),
        new Color(99, 102, 241),
        new Color(132, 204, 22),
        new Color(239, 68, 68)
    };

    private List<GanttSegment> segments = Collections.emptyList();
    private int totalTime = 0;

    public GanttChartPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(760, 120));
    }

    public void setSimulationData(List<GanttSegment> segments, int totalTime) {
        this.segments = segments == null ? Collections.<GanttSegment>emptyList() : segments;
        this.totalTime = totalTime;
        int minWidth = Math.max(760, Math.min(3600, totalTime * 28 + 60));
        setPreferredSize(new Dimension(minWidth, 120));
        revalidate();
        repaint();
    }

    public void clear() {
        this.segments = Collections.emptyList();
        this.totalTime = 0;
        setPreferredSize(new Dimension(760, 120));
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (segments.isEmpty() || totalTime <= 0) {
            g2.setColor(new Color(120, 120, 120));
            g2.setFont(new Font("SansSerif", Font.ITALIC, 13));
            String msg = "Run a simulation to view the CPU Gantt chart.";
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(msg)) / 2;
            int y = (getHeight() + fm.getAscent()) / 2 - 4;
            g2.drawString(msg, Math.max(10, x), y);
            g2.dispose();
            return;
        }

        int leftPad = 24;
        int rightPad = 24;
        int topY = 26;
        int barHeight = 46;
        int chartWidth = Math.max(200, getWidth() - leftPad - rightPad);

        Font labelFont = new Font("SansSerif", Font.BOLD, 12);
        Font timeFont = new Font("SansSerif", Font.PLAIN, 11);

        int lastDrawnTimeX = Integer.MIN_VALUE;

        for (int i = 0; i < segments.size(); i++) {
            GanttSegment seg = segments.get(i);
            int x1 = leftPad + (int) Math.round((seg.getStartTime() / (double) totalTime) * chartWidth);
            int x2 = leftPad + (int) Math.round((seg.getEndTime() / (double) totalTime) * chartWidth);
            int w = Math.max(1, x2 - x1);

            if (seg.isIdle()) {
                g2.setColor(new Color(226, 232, 240));
                g2.fillRect(x1, topY, w, barHeight);
                g2.setColor(new Color(148, 163, 184));
                for (int hx = x1 - barHeight; hx < x1 + w; hx += 8) {
                    int sx = Math.max(x1, hx);
                    int sy = topY + barHeight - Math.max(0, sx - hx);
                    int ex = Math.min(x1 + w, hx + barHeight);
                    int ey = topY + barHeight - Math.max(0, ex - hx);
                    if (sx < x1 + w && ex > x1) {
                        g2.drawLine(sx, sy, ex, ey);
                    }
                }
            } else {
                Color fill = PALETTE[(seg.getPid() - 1) % PALETTE.length];
                g2.setColor(fill);
                g2.fillRect(x1, topY, w, barHeight);
            }

            g2.setColor(new Color(30, 41, 59));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRect(x1, topY, w, barHeight);

            // Draw process label centered if it fits
            g2.setFont(labelFont);
            FontMetrics lfm = g2.getFontMetrics();
            String label = seg.getLabel();
            int labelW = lfm.stringWidth(label);
            if (w >= labelW + 6) {
                g2.setColor(seg.isIdle() ? new Color(51, 65, 85) : Color.WHITE);
                int lx = x1 + (w - labelW) / 2;
                int ly = topY + (barHeight + lfm.getAscent()) / 2 - 2;
                g2.drawString(label, lx, ly);
            }

            // Draw start time label below boundary
            g2.setFont(timeFont);
            FontMetrics tfm = g2.getFontMetrics();
            g2.setColor(new Color(51, 65, 85));
            String startStr = String.valueOf(seg.getStartTime());
            int startW = tfm.stringWidth(startStr);
            int startDrawX = x1 - startW / 2;
            if (startDrawX > lastDrawnTimeX + 4) {
                g2.drawLine(x1, topY + barHeight, x1, topY + barHeight + 5);
                g2.drawString(startStr, Math.max(4, startDrawX), topY + barHeight + 18);
                lastDrawnTimeX = startDrawX + startW;
            }
        }

        // Draw final end time
        GanttSegment lastSeg = segments.get(segments.size() - 1);
        int endX = leftPad + chartWidth;
        g2.setFont(timeFont);
        FontMetrics tfm = g2.getFontMetrics();
        g2.setColor(new Color(51, 65, 85));
        String endStr = String.valueOf(lastSeg.getEndTime());
        int endW = tfm.stringWidth(endStr);
        g2.drawLine(endX, topY + barHeight, endX, topY + barHeight + 5);
        g2.drawString(endStr, Math.min(getWidth() - endW - 4, endX - endW / 2), topY + barHeight + 18);

        g2.dispose();
    }
}
