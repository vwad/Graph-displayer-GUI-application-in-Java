package com.graphdisplayer;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;

import javax.swing.JFrame;
import javax.swing.JPanel;

public class Main {
    public static void main(String[] args) {
        JFrame f = new JFrame();
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setExtendedState(JFrame.MAXIMIZED_BOTH);

        Dimension size = new Dimension(800,800);
        f.setSize(size);
        f.setVisible(true);
        f.setLocationRelativeTo(null);

        DisplayPanel p = new DisplayPanel(size,new Point2D.Double(-30,30),new Point2D.Double(30,-30), new Polynomial());
        f.add(p);
        p.repaint();


    }

    private static class Polynomial implements Interpolator {

        @Override
        public double getY(double x) {
            return Math.tan(17*x)+Math.cos(17*x);
        }

        @Override
        public double getValue(double x, double y) {
            return Math.sin(x)/y-y;
        }


        
    }

    private static double arcsech(double v) {
        return 1.0/Math.cosh(1.0/v);
    }

    private interface Interpolator {
        double getY(double x);
        double getValue(double x, double y);
    }

    private static class DisplayPanel extends JPanel {
        private Point2D from;
        private Point2D to;
        private Interpolator interpolator;

        public DisplayPanel(Dimension size,Point2D from,Point2D to, Interpolator interpolator) {
            setSize(size);

            this.from = from;
            this.to = to;
            this.interpolator = interpolator;
        }

        @Override
        public void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            super.paintComponent(g);
            
            BufferedImage im = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_ARGB);

            double renderingScale = 5.0d;
            double mult_x_non_scaled = ((to.getX()-from.getX())/getWidth());
            double mult_y_non_scaled = ((to.getY()-from.getY())/getHeight());
            double mult_x = mult_x_non_scaled/renderingScale;
            double mult_y = mult_y_non_scaled/renderingScale;
            
            double x = from.getX();
            double y;

            double count = 1/renderingScale;

            double max_val = 0.01;
            double start = System.currentTimeMillis();
            for (double i = 0; i < getWidth(); i+=count) {
                x+=mult_x;
                y = from.getY();
                for(double j = 0; j < getHeight(); j+=count) {
                    y+=mult_y;

                    double val = interpolator.getValue(x, y);

                    if(Math.abs(val)<=max_val) {
                        im.setRGB((int)i, (int)j,Color.black.getRGB());
                    }
                }
            }
            System.out.println("Time to render:" + (System.currentTimeMillis()-start)/1000.0f + ".s");
            g2.drawImage(im, 0,0, null);
            System.out.println("done");
        }
    }
}