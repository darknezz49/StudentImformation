package com.student.system.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.io.File;

public class SimpleGUI {
    public static void main(String[] args) {
        // 创建窗口
        JFrame frame = new JFrame("我的仪式感 GUI - 庆祝成功！");
        frame.setSize(500, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);  // 屏幕居中
        frame.setIconImage(new ImageIcon("icon.png").getImage());  // 窗口图标（可选，如果无文件会忽略）

        // 自定义面板 - 背景渐变 + 可加图片
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // 渐变背景（蓝到白）
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, Color.CYAN, 0, getHeight(), Color.WHITE);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());

                // 加背景图（可选，如果有 background.jpg）
                try {
                    Image bg = new ImageIcon("background.jpg").getImage();
                    g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
                } catch (Exception e) {
                    // 无图忽略
                }
            }
        };
        panel.setLayout(new BorderLayout());
        frame.add(panel);

        // 仪式标签（大标题）
        JLabel titleLabel = new JLabel("欢迎来到我的学生系统！🎉", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Serif", Font.BOLD, 24));
        titleLabel.setForeground(Color.RED);
        panel.add(titleLabel, BorderLayout.NORTH);

        // 按钮：纯文字 + 悬停效果
        JButton button = new JButton("点击庆祝！");
        button.setFont(new Font("Arial", Font.ITALIC, 18));
        button.setBackground(Color.YELLOW);
        button.setForeground(Color.BLUE);

        // 悬停变色
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(Color.GREEN);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(Color.YELLOW);
            }
        });

        // 点击动作：弹彩蛋 + 音效
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(frame, "恭喜掌握 GUI！你是 Java 新星！🌟", "仪式彩蛋", JOptionPane.INFORMATION_MESSAGE);
                playSound("ding.wav");
            }
        });
        panel.add(button, BorderLayout.CENTER);

        frame.setVisible(true);
    }

    // 播放音效方法
    private static void playSound(String soundFile) {
        try {
            Clip clip = AudioSystem.getClip();
            clip.open(AudioSystem.getAudioInputStream(new File(soundFile)));
            clip.start();
        } catch (Exception ex) {
            System.out.println("音效播放失败：无文件或不支持");
        }
    }
}