package com.student.system.game;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.awt.Point;
import java.lang.Math;
import java.awt.event.KeyEvent;
import java.awt.event.KeyAdapter;
import javax.swing.Timer;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class SnakeGame extends JFrame {
    private static final int WIDTH = 400;
    private static final int HEIGHT = 400;
    private static final int UNIT_SIZE = 20;
    private static final int GAME_UNITS = (WIDTH * HEIGHT) / UNIT_SIZE;

    private ArrayList<Point> snakeBody = new ArrayList<>();
    private Point food;
    private char direction = 'R';
    private boolean running = true;
    private Timer timer;
    private int score = 0;

    public SnakeGame() {
        setTitle("贪吃蛇游戏");
        setSize(WIDTH, HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        GamePanel panel = new GamePanel();
        add(panel);

        panel.setFocusable(true);
        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int key = e.getKeyCode();
                System.out.println("按键代码: " + key);  // 打印键码，确认箭头值（上38 下40 左37 右39）

                switch (key) {
                    case KeyEvent.VK_UP:  // 38
                        if (direction != 'D') direction = 'U';
                        break;
                    case KeyEvent.VK_DOWN:  // 40
                        if (direction != 'U') direction = 'D';
                        break;
                    case KeyEvent.VK_LEFT:  // 37
                        if (direction != 'R') direction = 'L';
                        break;
                    case KeyEvent.VK_RIGHT:  // 39
                        if (direction != 'L') direction = 'R';
                        break;
                }
                System.out.println("当前方向: " + direction);
            }
        });

        initGame();

        timer = new Timer(100, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (running) {
                    move();
                    checkFood();
                    checkCollision();
                    repaint();
                }
            }
        });
        timer.start();

        setVisible(true);
        panel.requestFocusInWindow();  // 请求焦点
    }

    private void initGame() {
        snakeBody.clear();
        snakeBody.add(new Point(100, 100));  // 头
        snakeBody.add(new Point(80, 100));   // 身1
        snakeBody.add(new Point(60, 100));   // 身2
        generateFood();
        direction = 'R';
        score = 0;
        running = true;
    }

    private void generateFood() {
        boolean valid = false;
        while (!valid) {
            int x = (int) (Math.random() * (WIDTH / UNIT_SIZE)) * UNIT_SIZE;
            int y = (int) (Math.random() * (HEIGHT / UNIT_SIZE)) * UNIT_SIZE;
            food = new Point(x, y);
            valid = true;
            for (Point p : snakeBody) {
                if (p.equals(food)) {
                    valid = false;
                    break;
                }
            }
        }
    }

    private void move() {
        if (!running) return;
        Point head = snakeBody.get(0);
        Point newHead = new Point(head.x, head.y);

        switch (direction) {
            case 'U': newHead.y -= UNIT_SIZE; break;
            case 'D': newHead.y += UNIT_SIZE; break;
            case 'L': newHead.x -= UNIT_SIZE; break;
            case 'R': newHead.x += UNIT_SIZE; break;
        }

        snakeBody.add(0, newHead);
        snakeBody.remove(snakeBody.size() - 1);
    }

    private void checkFood() {
        if (snakeBody.get(0).equals(food)) {
            score += 10;
            Point tail = snakeBody.get(snakeBody.size() - 1);
            snakeBody.add(new Point(tail.x, tail.y));  // 增长
            generateFood();
        }
    }

    private void checkCollision() {
        Point head = snakeBody.get(0);

        if (head.x < 0 || head.x >= WIDTH || head.y < 0 || head.y >= HEIGHT) {
            running = false;
        }

        for (int i = 1; i < snakeBody.size(); i++) {
            if (head.equals(snakeBody.get(i))) {
                running = false;
            }
        }

        if (!running) {
            timer.stop();
        }
    }

    private class GamePanel extends JPanel {
        public GamePanel() {
            setFocusable(true);
            requestFocusInWindow();  // 构造时请求
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            g.setColor(new Color(240, 240, 240));
            g.fillRect(0, 0, WIDTH, HEIGHT);
            g.setColor(Color.LIGHT_GRAY);
            for (int i = 0; i < WIDTH / UNIT_SIZE; i++) {
                g.drawLine(i * UNIT_SIZE, 0, i * UNIT_SIZE, HEIGHT);
                g.drawLine(i * UNIT_SIZE + 1, 0, i * UNIT_SIZE + 1, HEIGHT);
                g.drawLine(0, i * UNIT_SIZE, WIDTH, i * UNIT_SIZE);
                g.drawLine(0, i * UNIT_SIZE + 1, WIDTH, i * UNIT_SIZE + 1);
            }

            if (food != null) {
                g.setColor(Color.RED);
                g.fillOval(food.x, food.y, UNIT_SIZE, UNIT_SIZE);
            }

            for (int i = 0; i < snakeBody.size(); i++) {
                Point p = snakeBody.get(i);
                if (i == 0) {
                    g.setColor(Color.BLUE);
                } else {
                    g.setColor(Color.GREEN);
                }
                g.fillRect(p.x, p.y, UNIT_SIZE, UNIT_SIZE);
                g.setColor(Color.BLACK);
                g.drawRect(p.x, p.y, UNIT_SIZE, UNIT_SIZE);
            }

            g.setColor(Color.BLACK);
            g.setFont(new Font("Arial", Font.BOLD, 16));
            g.drawString("分数: " + score, 10, 20);

            if (!running) {
                g.setColor(Color.RED);
                g.setFont(new Font("Arial", Font.BOLD, 24));
                g.drawString("游戏结束！分数: " + score, WIDTH / 2 - 100, HEIGHT / 2);
            }
        }
    }

    public static void main(String[] args) {
        new SnakeGame();
    }
}