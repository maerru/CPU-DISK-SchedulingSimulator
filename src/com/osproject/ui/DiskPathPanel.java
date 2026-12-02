package com.osproject.ui;

import com.osproject.disk.DiskSimulationResult;
import com.osproject.disk.DiskStep;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.util.List;
import javax.swing.JPanel;

/**
 * Custom Swing panel that plots the disk head's seek path across cylinders 0..N-1.
 */
public class DiskPathPanel extends JPanel {

    private DiskSimulationResult result;

    public DiskPathPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(620, 320));
    }

    public void setResult(DiskSimulationResult result) {
        this.result = result;
        int stepCount = result == null ? 0 : result.getSteps().size();
        int height = Math.max(300, 90 + stepCount * 28);
        setPreferredSize(new Dimension(620, height));
        revalidate();
        repaint();
    }

    public void clear() {
        this.result = null;
        setPreferredSize(new Dimension(620, 320));
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (result == null || result.getSteps().isEmpty()) {
            g2.setColor(new Color(120, 120, 120));
            g2.setFont(new Font("SansSerif", Font.ITALIC, 13));
            String msg = "Run a simulation to view the disk head path graph.";
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(msg)) / 2;
            int y = (getHeight() + fm.getAscent()) / 2 - 4;
            g2.drawString(msg, Math.max(10, x), y);
            g2.dispose();
            return;
        }

        int leftPad = 42;
        int rightPad = 42;
        int axisY = 44;
        int plotWidth = Math.max(200, getWidth() - leftPad - rightPad);
        int maxCylinder = Math.max(1, result.getDiskSize() - 1);

        // Draw top cylinder axis 0 .. N-1
        g2.setColor(new Color(71, 85, 105));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawLine(leftPad, axisY, leftPad + plotWidth, axisY);

        Font tickFont = new Font("SansSerif", Font.PLAIN, 11);
        g2.setFont(tickFont);
        FontMetrics tfm = g2.getFontMetrics();

        int tickCount = 5;
        for (int i = 0; i <= tickCount; i++) {
            int cyl = (int) Math.round((i / (double) tickCount) * maxCylinder);
            int tx = leftPad + (int) Math.round((cyl / (double) maxCylinder) * plotWidth);
            g2.setColor(new Color(226, 232, 240));
            g2.drawLine(tx, axisY, tx, getHeight() - 20);
            g2.setColor(new Color(71, 85, 105));
            g2.drawLine(tx, axisY - 5, tx, axisY + 5);
            String lbl = String.valueOf(cyl);
            g2.drawString(lbl, tx - tfm.stringWidth(lbl) / 2, axisY - 10);
        }

        List<DiskStep> steps = result.getSteps();
        int rowHeight = Math.max(24, (getHeight() - axisY - 35) / Math.max(1, steps.size()));
        int startY = axisY + 22;

        Stroke solidStroke = new BasicStroke(2.2f);
        Stroke dashedStroke = new BasicStroke(
                2.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, new float[] {6.0f, 5.0f}, 0.0f);

        // Plot initial head point
        int prevX = leftPad + (int) Math.round((result.getInitialHead() / (double) maxCylinder) * plotWidth);
        int prevY = startY;
        drawNode(g2, prevX, prevY, String.valueOf(result.getInitialHead()), new Color(15, 118, 110));

        for (int i = 0; i < steps.size(); i++) {
            DiskStep step = steps.get(i);
            int nextX = leftPad + (int) Math.round((step.getToCylinder() / (double) maxCylinder) * plotWidth);
            int nextY = startY + (i + 1) * rowHeight;

            if (step.getType() == DiskStep.StepType.RETURN_JUMP) {
                g2.setStroke(dashedStroke);
                g2.setColor(new Color(234, 88, 12));
            } else if (step.getType() == DiskStep.StepType.BOUNDARY) {
                g2.setStroke(solidStroke);
                g2.setColor(new Color(100, 116, 139));
            } else {
                g2.setStroke(solidStroke);
                g2.setColor(new Color(37, 99, 235));
            }
            g2.drawLine(prevX, prevY, nextX, nextY);

            Color nodeColor = step.getType() == DiskStep.StepType.RETURN_JUMP
                    ? new Color(234, 88, 12)
                    : (step.getType() == DiskStep.StepType.BOUNDARY
                            ? new Color(100, 116, 139)
                            : new Color(37, 99, 235));

            drawNode(g2, nextX, nextY, String.valueOf(step.getToCylinder()), nodeColor);

            prevX = nextX;
            prevY = nextY;
        }

        g2.dispose();
    }

    private void drawNode(Graphics2D g2, int x, int y, String label, Color color) {
        g2.setColor(color);
        g2.fillOval(x - 4, y - 4, 8, 8);
        g2.setColor(new Color(30, 41, 59));
        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2.drawString(label, x + 7, y + 4);
    }
}
