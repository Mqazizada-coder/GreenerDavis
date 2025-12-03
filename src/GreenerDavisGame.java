import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.*;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import javax.sound.sampled.*;
import javax.imageio.ImageIO;
import java.net.URL;


public class GreenerDavisGame {

    static class AudioManager {
        private static Clip currentClip;
        private static final Queue<String> audioQueue = new LinkedList<>();
        private static boolean isPlaying = false;
        private static final List<Runnable> onCompleteCallbacks = new ArrayList<>();

        public static void playSound(String resourcePath) {
            playSound(resourcePath, null);
        }

        public static void playSound(String resourcePath, Runnable onComplete) {
            audioQueue.offer(resourcePath);
            if (onComplete != null) {
                onCompleteCallbacks.add(onComplete);
            }
            if (!isPlaying) {
                playNextInQueue();
            }
        }

        private static void playNextInQueue() {
            if (audioQueue.isEmpty()) {
                isPlaying = false;
                for (Runnable callback : onCompleteCallbacks) {
                    try { callback.run(); } catch (Exception ignored) {}
                }
                onCompleteCallbacks.clear();
                return;
            }

            isPlaying = true;
            String path = audioQueue.poll();

            new Thread(() -> {
                try {
                    InputStream audioSrc = GreenerDavisGame.class.getResourceAsStream(path);
                    if (audioSrc == null) {
                        System.err.println("Audio not found: " + path);
                        playNextInQueue();
                        return;
                    }

                    AudioInputStream audioIn = AudioSystem.getAudioInputStream(new BufferedInputStream(audioSrc));
                    currentClip = AudioSystem.getClip();
                    currentClip.open(audioIn);

                    try {
                        FloatControl gainControl = (FloatControl) currentClip.getControl(FloatControl.Type.MASTER_GAIN);
                        gainControl.setValue(-10.0f);
                    } catch (Exception ignored) {}

                    currentClip.start();
                    Thread.sleep(currentClip.getMicrosecondLength() / 1000L);
                    currentClip.close();
                    Thread.sleep(500);
                    playNextInQueue();

                } catch (Exception e) {
                    e.printStackTrace();
                    playNextInQueue();
                }
            }, "AudioManager-Player").start();
        }

        public static boolean isPlaying() {
            return isPlaying;
        }

        public static void stopAll() {
            if (currentClip != null && currentClip.isRunning()) {
                currentClip.stop();
                currentClip.close();
            }
            audioQueue.clear();
            onCompleteCallbacks.clear();
            isPlaying = false;
        }
    }

    static class ProfessorFrog {
        private static BufferedImage happyImage, sadImage, neutralImage;
        private static BufferedImage goldBadgeImage, silverBadgeImage, bronzeBadgeImage, starterBadgeImage;
        private static BufferedImage greenHeroImage, ecoStarImage, earthHelperImage, stewardTrainingImage;

        static {
            try {
                happyImage = loadTransparentImage("/images/professor/professor_frog_happy.png");
                sadImage = loadTransparentImage("/images/professor/professor_frog_sad.png");
                neutralImage = loadTransparentImage("/images/professor/professor_frog_neutral.png");
                goldBadgeImage = loadTransparentImage("/images/professor/professor_frog_with_gold_badge.png");
                silverBadgeImage = loadTransparentImage("/images/professor/professor_frog_with_silver_badge.png");
                bronzeBadgeImage = loadTransparentImage("/images/professor/professor_frog_with_bronze_badge.png");
                starterBadgeImage = loadTransparentImage("/images/professor/professor_frog_with_starter_badge.png");
                greenHeroImage = loadTransparentImage("/images/professor/professor_frog_with_green_hero_badge.png");
                ecoStarImage = loadTransparentImage("/images/professor/professor_frog_with_eco_star_badge.png");
                earthHelperImage = loadTransparentImage("/images/professor/professor_frog_with_earth_helper_badge.png");
                stewardTrainingImage = loadTransparentImage("/images/professor/professor_frog_with_steward_in_training_badge.png");
            } catch (Exception e) {
                System.err.println("Professor Frog images not found.");
            }
        }

        private static BufferedImage loadTransparentImage(String path) {
            try {
                InputStream in = GreenerDavisGame.class.getResourceAsStream(path);
                if (in == null) return null;
                BufferedImage img = ImageIO.read(in);
                if (img != null && img.getType() != BufferedImage.TYPE_INT_ARGB) {
                    BufferedImage newImg = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_ARGB);
                    Graphics2D g = newImg.createGraphics();
                    g.drawImage(img, 0, 0, null);
                    g.dispose();
                    return newImg;
                }
                return img;
            } catch (Exception e) {
                return null;
            }
        }

        public static BufferedImage getBadgeImage(String badgeType) {
            switch (badgeType.toLowerCase()) {
                case "gold": return goldBadgeImage != null ? goldBadgeImage : happyImage;
                case "silver": return silverBadgeImage != null ? silverBadgeImage : happyImage;
                case "bronze": return bronzeBadgeImage != null ? bronzeBadgeImage : happyImage;
                case "starter": return starterBadgeImage != null ? starterBadgeImage : happyImage;
                case "green hero": return greenHeroImage != null ? greenHeroImage : happyImage;
                case "eco star": return ecoStarImage != null ? ecoStarImage : happyImage;
                case "earth helper": return earthHelperImage != null ? earthHelperImage : happyImage;
                case "steward in training": return stewardTrainingImage != null ? stewardTrainingImage : happyImage;
                default: return happyImage;
            }
        }

        public static void hopIn(JLabel imageLabel, BufferedImage background, boolean isHappy) {
            new Thread(() -> {
                try {
                    BufferedImage frogImage = isHappy ? happyImage : sadImage;
                    if (frogImage == null || background == null) return;

                    int bgWidth = background.getWidth();
                    int bgHeight = background.getHeight();
                    int frogHeight = (int)(bgHeight * 0.4);
                    int frogWidth = (int)((double)frogImage.getWidth() / frogImage.getHeight() * frogHeight);
                    int targetX = 30;
                    int targetY = bgHeight - (int)(frogHeight * 0.3);

                    for (int i = 0; i <= 40; i++) {
                        double progress = i / 40.0;
                        double eased = 1 - Math.pow(1 - progress, 3);
                        int startX = -frogWidth - 50;
                        int currentX = (int)(startX + (targetX - startX) * eased);
                        double hopHeight = Math.sin(progress * Math.PI) * 50;
                        int currentY = targetY - (int)hopHeight;

                        BufferedImage frame = new BufferedImage(bgWidth, bgHeight, BufferedImage.TYPE_INT_ARGB);
                        Graphics2D g = frame.createGraphics();
                        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g.drawImage(background, 0, 0, bgWidth, bgHeight, null);
                        g.setComposite(AlphaComposite.SrcOver);
                        g.drawImage(frogImage, currentX, currentY, frogWidth, frogHeight, null);
                        g.dispose();

                        final BufferedImage finalFrame = frame;
                        SwingUtilities.invokeLater(() -> {
                            imageLabel.setIcon(new ImageIcon(finalFrame));
                            imageLabel.repaint();
                        });
                        Thread.sleep(50);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }, "ProfessorFrog-hopIn").start();
        }

        public static void hopAway(JLabel imageLabel, BufferedImage background, boolean isHappy) {
            new Thread(() -> {
                try {
                    BufferedImage frogImage = isHappy ? happyImage : sadImage;
                    if (frogImage == null || background == null) return;

                    int bgWidth = background.getWidth();
                    int bgHeight = background.getHeight();
                    int frogHeight = (int)(bgHeight * 0.4);
                    int frogWidth = (int)((double)frogImage.getWidth() / frogImage.getHeight() * frogHeight);
                    int startX = 30;
                    int startY = bgHeight - (int)(frogHeight * 0.3);

                    for (int i = 0; i <= 40; i++) {
                        double progress = i / 40.0;
                        double eased = Math.pow(progress, 2);
                        int targetX = -frogWidth - 100;
                        int currentX = (int)(startX + (targetX - startX) * eased);
                        double hopHeight = Math.sin(progress * Math.PI) * 50;
                        int currentY = startY - (int)hopHeight;

                        BufferedImage frame = new BufferedImage(bgWidth, bgHeight, BufferedImage.TYPE_INT_ARGB);
                        Graphics2D g = frame.createGraphics();
                        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g.drawImage(background, 0, 0, bgWidth, bgHeight, null);
                        g.setComposite(AlphaComposite.SrcOver);
                        g.drawImage(frogImage, currentX, currentY, frogWidth, frogHeight, null);
                        g.dispose();

                        final BufferedImage finalFrame = frame;
                        SwingUtilities.invokeLater(() -> {
                            imageLabel.setIcon(new ImageIcon(finalFrame));
                            imageLabel.repaint();
                        });
                        Thread.sleep(50);
                    }

                    SwingUtilities.invokeLater(() -> imageLabel.setIcon(new ImageIcon(background)));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }, "ProfessorFrog-hopAway").start();
        }
    }

    static class FunDialog extends JDialog {
        public FunDialog(JFrame parent, String message) {
            super(parent, true);
            setUndecorated(true);
            setBackground(new Color(0, 0, 0, 0));

            JPanel panel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    GradientPaint gradient = new GradientPaint(0, 0, new Color(135, 206, 250), 0, getHeight(), new Color(255, 182, 193));
                    g2.setPaint(gradient);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 50, 50);
                    g2.setStroke(new BasicStroke(5));
                    g2.setColor(new Color(255, 215, 0));
                    g2.drawRoundRect(2, 2, getWidth()-4, getHeight()-4, 50, 50);
                    g2.setColor(Color.YELLOW);
                    g2.setFont(new Font("Arial", Font.BOLD, 30));
                    g2.drawString("*", 20, 40);
                    g2.drawString("*", getWidth()-40, 40);
                    g2.drawString("*", 20, getHeight()-20);
                    g2.drawString("*", getWidth()-40, getHeight()-20);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            panel.setLayout(new BorderLayout(20, 20));
            panel.setOpaque(false);
            panel.setBorder(new EmptyBorder(40, 40, 40, 40));

            JLabel messageLabel = new JLabel(message, SwingConstants.CENTER);
            messageLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 22));
            messageLabel.setForeground(new Color(0, 100, 0));
            panel.add(messageLabel, BorderLayout.CENTER);

            JButton okButton = new JButton("OK!");
            okButton.setFont(new Font("Comic Sans MS", Font.BOLD, 20));
            okButton.setBackground(new Color(50, 205, 50));
            okButton.setForeground(Color.WHITE);
            okButton.setFocusPainted(false);
            okButton.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(34, 139, 34), 4),
                    BorderFactory.createEmptyBorder(15, 40, 15, 40)
            ));
            okButton.addActionListener(e -> dispose());

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            buttonPanel.setOpaque(false);
            buttonPanel.add(okButton);
            panel.add(buttonPanel, BorderLayout.SOUTH);

            add(panel);
            setSize(600, 300);
            setLocationRelativeTo(parent);
        }
    }

    static class FeedbackOverlay extends JDialog {
        private final JLabel messageLabel;
        private final JButton okButton;

        public FeedbackOverlay(JFrame parent) {
            super(parent, false);
            setUndecorated(true);
            setBackground(new Color(0, 0, 0, 0));

            JPanel panel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(255, 255, 255, 220));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                    g2.setColor(new Color(100, 200, 100));
                    g2.setStroke(new BasicStroke(4));
                    g2.drawRoundRect(2, 2, getWidth()-4, getHeight()-4, 30, 30);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            panel.setLayout(new BorderLayout(10, 10));
            panel.setOpaque(false);
            panel.setBorder(new EmptyBorder(20, 20, 20, 20));

            messageLabel = new JLabel("", SwingConstants.CENTER);
            messageLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 18));
            messageLabel.setForeground(new Color(34, 139, 34));
            panel.add(messageLabel, BorderLayout.CENTER);

            okButton = new JButton("GOT IT!");
            okButton.setFont(new Font("Comic Sans MS", Font.BOLD, 16));
            okButton.setBackground(new Color(255, 200, 100));
            okButton.setForeground(Color.WHITE);
            okButton.setFocusPainted(false);
            okButton.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(255, 150, 50), 3),
                    BorderFactory.createEmptyBorder(10, 30, 10, 30)
            ));

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            buttonPanel.setOpaque(false);
            buttonPanel.add(okButton);
            panel.add(buttonPanel, BorderLayout.SOUTH);

            add(panel);
            setSize(400, 200);
            int x = parent.getX() + parent.getWidth() - getWidth() - 50;
            int y = parent.getY() + parent.getHeight() - getHeight() - 100;
            setLocation(x, y);
        }

        public void showFeedback(String message, boolean isCorrect, Runnable onClose) {
            String prefix = isCorrect ? "[CORRECT] " : "[TRY AGAIN] ";
            messageLabel.setText("<html><div style='text-align:center'>" + prefix + message + "</div></html>");

            if (isCorrect) {
                okButton.setBackground(new Color(100, 200, 100));
            } else {
                okButton.setBackground(new Color(255, 150, 100));
            }

            for (ActionListener al : okButton.getActionListeners()) {
                okButton.removeActionListener(al);
            }

            okButton.addActionListener(e -> {
                setVisible(false);
                if (onClose != null) onClose.run();
            });

            setVisible(true);
        }
    }

    static class ResultsBox extends JPanel {
        private String text;

        public ResultsBox(String text) {
            this.text = text;
            setOpaque(true);
            setBackground(new Color(255, 240, 245));
            setPreferredSize(new Dimension(400, 300));
            setBorder(BorderFactory.createLineBorder(new Color(255, 105, 180), 4));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Draw balloons
            drawBalloon(g2, 10, 10, Color.RED);
            drawBalloon(g2, getWidth()-50, 10, Color.BLUE);
            drawBalloon(g2, 10, getHeight()-50, Color.GREEN);
            drawBalloon(g2, getWidth()-50, getHeight()-50, Color.YELLOW);
            drawBalloon(g2, getWidth()/2-20, 5, Color.MAGENTA);

            // Draw text
            g2.setColor(new Color(34, 139, 34));
            g2.setFont(new Font("Comic Sans MS", Font.BOLD, 16));
            String[] lines = text.split("<br>");
            int y = 60;
            for (String line : lines) {
                String cleanLine = line.replaceAll("<[^>]*>", "");
                g2.drawString(cleanLine, 40, y);
                y += 25;
            }

            g2.dispose();
        }

        private void drawBalloon(Graphics2D g2, int x, int y, Color color) {
            g2.setColor(color);
            g2.fillOval(x, y, 40, 50);
            g2.setColor(color.darker());
            g2.setStroke(new BasicStroke(2));
            g2.drawLine(x+20, y+50, x+20, y+70);
        }
    }

    static class Option {
        final String key, text, feedback;
        final boolean isBest;

        Option(String key, String text, boolean isBest, String feedback) {
            this.key = key;
            this.text = text;
            this.isBest = isBest;
            this.feedback = feedback;
        }
    }

    static class Scene {
        final String id, title, prompt, imagePath, altText;
        final List<Option> options;

        Scene(String id, String title, String prompt, List<Option> options, String imagePath, String altText) {
            this.id = id;
            this.title = title;
            this.prompt = prompt;
            this.options = options;
            this.imagePath = imagePath;
            this.altText = altText;
        }
    }

    static class Level {
        final String id, title;
        final List<Scene> scenes;

        Level(String id, String title, List<Scene> scenes) {
            this.id = id;
            this.title = title;
            this.scenes = scenes;
        }

        static class Result {
            int score, totalBest;
            long startedAtMs, endedAtMs;

            long secs() {
                return (endedAtMs - startedAtMs) / 1000L;
            }
        }

        static class LevelResult {
            final String title;
            final int score, total;
            final long seconds;

            LevelResult(String t, int s, int tot, long sec) {
                title = t;
                score = s;
                total = tot;
                seconds = sec;
            }
        }

        static class AppUI {
            final JFrame frame = new JFrame("Greener Davis");
            final JLabel timerLabel = new JLabel("Time: 0:00", SwingConstants.RIGHT);
            final JPanel cards = new JPanel(new CardLayout());
            javax.swing.Timer uiTimer;
            long startedAt;

            static final String CARD_WELCOME = "welcome", CARD_LEVELS = "levels", CARD_SCENE = "scene",
                    CARD_SUMMARY = "summary", CARD_FINAL = "final";

            final JPanel welcomePanel = new JPanel(new BorderLayout());
            final JLabel welcomeImageLabel = new JLabel("", SwingConstants.CENTER);

            final JLayeredPane levelPane = new JLayeredPane();
            private JLabel characterLabel;
            private String levelChoice = null;

            final JLabel sceneTitle = new JLabel("", SwingConstants.LEFT);
            final JTextArea scenePrompt = new JTextArea();
            final JLabel sceneImage = new JLabel("", SwingConstants.CENTER);
            final JPanel sceneOptionsBox = new JPanel(new GridLayout(0, 1, 8, 8));
            final JButton sceneChoose = new JButton("Choose");
            final JPanel scenePanel = new JPanel(new BorderLayout(8, 8));
            ButtonGroup optionGroup;

            final JLayeredPane summaryPane = new JLayeredPane();
            final JButton summaryNext = new JButton("Next");

            final JLayeredPane finalPane = new JLayeredPane();
            final JButton finalClose = new JButton("Exit");

            AppUI() {
                Font textFont = new Font("Comic Sans MS", Font.PLAIN, 16);
                Font buttonFont = new Font("Comic Sans MS", Font.BOLD, 18);

                UIManager.put("Label.font", textFont);
                UIManager.put("Button.font", buttonFont);
                UIManager.put("TextArea.font", textFont);
                UIManager.put("RadioButton.font", textFont);

                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setPreferredSize(new Dimension(1400, 900));
                frame.setLayout(new BorderLayout(10, 10));

                JPanel top = new JPanel(new BorderLayout());
                top.setBackground(new Color(135, 206, 250));

                JLabel title = new JLabel("  GREENER DAVIS: Kid Hero Edition");
                title.setFont(new Font("Comic Sans MS", Font.BOLD, 18));
                title.setForeground(new Color(34, 139, 34));

                timerLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 16));
                timerLabel.setForeground(new Color(255, 140, 0));

                top.setBorder(new EmptyBorder(8, 8, 8, 8));
                top.add(title, BorderLayout.WEST);
                top.add(timerLabel, BorderLayout.EAST);
                frame.add(top, BorderLayout.NORTH);

                cards.setBackground(new Color(255, 250, 205));
                frame.add(cards, BorderLayout.CENTER);

                setupWelcomeScreen();
                setupLevelSelectScreen();
                setupSceneScreen();
                setupSummaryScreen();
                setupFinalScreen();

                frame.pack();
                frame.setVisible(true);
            }

            void setupWelcomeScreen() {
                welcomePanel.setBackground(Color.BLACK);
                welcomeImageLabel.setHorizontalAlignment(SwingConstants.CENTER);
                welcomeImageLabel.setVerticalAlignment(SwingConstants.CENTER);

                BufferedImage welcomeBg = loadImageResource("/images/backgrounds/main_welcome.jpg");
                if (welcomeBg != null) {
                    ImageIcon icon = new ImageIcon(welcomeBg.getScaledInstance(1400, 850, Image.SCALE_SMOOTH));
                    welcomeImageLabel.setIcon(icon);
                }

                welcomePanel.add(welcomeImageLabel, BorderLayout.CENTER);
                cards.add(welcomePanel, CARD_WELCOME);
            }

            void setupLevelSelectScreen() {
                levelPane.setPreferredSize(new Dimension(1400, 850));
                levelPane.setOpaque(true);
                levelPane.setBackground(new Color(173, 216, 230));
                cards.add(levelPane, CARD_LEVELS);
            }

            void setupSceneScreen() {
                sceneTitle.setFont(new Font("Comic Sans MS", Font.BOLD, 18));
                sceneTitle.setForeground(new Color(34, 139, 34));
                scenePrompt.setLineWrap(true);
                scenePrompt.setWrapStyleWord(true);
                scenePrompt.setOpaque(false);
                scenePrompt.setEditable(false);
                scenePrompt.setFont(new Font("Comic Sans MS", Font.PLAIN, 18));

                JPanel header = new JPanel();
                header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
                header.setBackground(new Color(175, 238, 238));
                header.add(sceneTitle);
                header.add(Box.createVerticalStrut(8));
                header.add(scenePrompt);

                scenePanel.setBackground(new Color(175, 238, 238));
                scenePanel.setBorder(new EmptyBorder(10, 10, 10, 10));
                scenePanel.add(header, BorderLayout.NORTH);

                sceneImage.setOpaque(true);
                sceneImage.setBackground(new Color(175, 238, 238));
                scenePanel.add(sceneImage, BorderLayout.CENTER);

                JPanel south = new JPanel(new BorderLayout(8, 8));
                south.setBackground(new Color(175, 238, 238));
                sceneOptionsBox.setBackground(new Color(175, 238, 238));
                sceneOptionsBox.setBorder(new EmptyBorder(10, 0, 10, 0));
                south.add(sceneOptionsBox, BorderLayout.CENTER);

                sceneChoose.setMnemonic(KeyEvent.VK_C);
                sceneChoose.setBackground(new Color(100, 200, 100));
                sceneChoose.setForeground(Color.WHITE);
                sceneChoose.setFont(new Font("Comic Sans MS", Font.BOLD, 18));
                south.add(sceneChoose, BorderLayout.SOUTH);
                scenePanel.add(south, BorderLayout.SOUTH);
                cards.add(scenePanel, CARD_SCENE);
            }

            void setupSummaryScreen() {
                summaryPane.setPreferredSize(new Dimension(1400, 900));
                summaryPane.setOpaque(true);
                summaryPane.setBackground(new Color(173, 216, 230));

                summaryNext.setBackground(new Color(100, 200, 100));
                summaryNext.setForeground(Color.WHITE);
                summaryNext.setFont(new Font("Comic Sans MS", Font.BOLD, 20));
                summaryNext.setBounds(600, 800, 200, 60);

                cards.add(summaryPane, CARD_SUMMARY);
            }

            void setupFinalScreen() {
                finalPane.setPreferredSize(new Dimension(1400, 900));
                finalPane.setOpaque(true);
                finalPane.setBackground(new Color(173, 216, 230));

                finalClose.setBackground(new Color(100, 200, 100));
                finalClose.setForeground(Color.WHITE);
                finalClose.setFont(new Font("Comic Sans MS", Font.BOLD, 20));
                finalClose.setBounds(600, 800, 200, 60);

                cards.add(finalPane, CARD_FINAL);
            }

            void startTimer() {
                startedAt = System.currentTimeMillis();
                uiTimer = new javax.swing.Timer(1000, e -> {
                    long s = (System.currentTimeMillis() - startedAt) / 1000L;
                    long m = s / 60, sec = s % 60;
                    timerLabel.setText(String.format("Time: %d:%02d", m, sec));
                });
                uiTimer.start();
            }

            void stopTimer() {
                if (uiTimer != null) uiTimer.stop();
            }

            void showCard(String name) {
                ((CardLayout) cards.getLayout()).show(cards, name);
            }

            void showWelcome() {
                showCard(CARD_WELCOME);

                CountDownLatch audioComplete = new CountDownLatch(1);
                AudioManager.playSound("/sounds/welcome.wav", () -> audioComplete.countDown());

                while (audioComplete.getCount() > 0) {
                    sleep(50);
                }

                FunDialog dialog = new FunDialog(frame,
                        "<html><center>Welcome! Choose a level and<br>help Professor Frog keep Davis green!</center></html>");
                dialog.setVisible(true);
            }

            String chooseLevel(List<Level> levels) {
                levelPane.removeAll();

                // Load and display background
                BufferedImage levelBg = loadImageResource("/images/backgrounds/level_select.jpg");
                if (levelBg != null) {
                    JLabel bgLabel = new JLabel(new ImageIcon(levelBg.getScaledInstance(1400, 850, Image.SCALE_SMOOTH)));
                    bgLabel.setBounds(0, 0, 1400, 850);
                    levelPane.add(bgLabel, Integer.valueOf(0));
                }

                // Create animated character
                characterLabel = new JLabel();
                characterLabel.setBounds(50, 650, 80, 80);
                levelPane.add(characterLabel, Integer.valueOf(2));

                BufferedImage characterImg = loadImageResource("/images/character/walking_hero.png");
                if (characterImg == null) {
                    characterImg = createSimpleCharacter();
                }
                final BufferedImage finalCharImg = characterImg;

                // Set initial character image
                BufferedImage scaledChar = new BufferedImage(80, 80, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = scaledChar.createGraphics();
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g.drawImage(finalCharImg, 0, 0, 80, 80, null);
                g.dispose();
                characterLabel.setIcon(new ImageIcon(scaledChar));

                // Create stylized buttons overlaying each level
                // Beginner button - positioned over the left/bottom door
                JButton beginnerBtn = createLevelButton("🌱 START", new Color(144, 238, 144));
                beginnerBtn.setBounds(140, 320, 150, 60);

                // Explorer button - positioned over the middle/top door
                JButton explorerBtn = createLevelButton("🌿 NEXT", new Color(60, 179, 113));
                explorerBtn.setBounds(490, 200, 150, 60);

                // Hero button - positioned over the right door
                JButton heroBtn = createLevelButton("🌳 HERO", new Color(34, 139, 34));
                heroBtn.setBounds(820, 290, 150, 60);

                levelPane.add(beginnerBtn, Integer.valueOf(1));
                levelPane.add(explorerBtn, Integer.valueOf(1));
                levelPane.add(heroBtn, Integer.valueOf(1));

                levelChoice = null;
                final CountDownLatch selectionLatch = new CountDownLatch(1);

                // Button actions with character animation
                beginnerBtn.addActionListener(e -> {
                    if (levelChoice != null) return; // Prevent double-click
                    beginnerBtn.setEnabled(false);
                    explorerBtn.setEnabled(false);
                    heroBtn.setEnabled(false);

                    AudioManager.playSound("/sounds/level_pop.wav");
                    animateCharacterTo(characterLabel, finalCharImg, 160, 380, () -> {
                        levelChoice = "Beginner";
                        selectionLatch.countDown();
                    });
                });

                explorerBtn.addActionListener(e -> {
                    if (levelChoice != null) return; // Prevent double-click
                    beginnerBtn.setEnabled(false);
                    explorerBtn.setEnabled(false);
                    heroBtn.setEnabled(false);

                    AudioManager.playSound("/sounds/level_pop.wav");
                    animateCharacterTo(characterLabel, finalCharImg, 510, 260, () -> {
                        levelChoice = "Explorer";
                        selectionLatch.countDown();
                    });
                });

                heroBtn.addActionListener(e -> {
                    if (levelChoice != null) return; // Prevent double-click
                    beginnerBtn.setEnabled(false);
                    explorerBtn.setEnabled(false);
                    heroBtn.setEnabled(false);

                    AudioManager.playSound("/sounds/level_pop.wav");
                    animateCharacterTo(characterLabel, finalCharImg, 840, 350, () -> {
                        levelChoice = "Hero";
                        selectionLatch.countDown();
                    });
                });

                levelPane.revalidate();
                levelPane.repaint();

                showCard(CARD_LEVELS);
                AudioManager.playSound("/sounds/choose_level.wav");

                // Wait for selection using CountDownLatch instead of busy-waiting
                try {
                    selectionLatch.await();
                } catch (InterruptedException ex) {
                    ex.printStackTrace();
                }

                return levelChoice;
            }

            private JButton createLevelButton(String text, Color bgColor) {
                JButton btn = new JButton(text) {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                        // Check hover state from client property
                        Boolean hovered = (Boolean) getClientProperty("hovered");
                        boolean isHovered = (hovered != null && hovered);

                        // Scale effect on hover
                        int inset = isHovered ? 0 : 2;

                        // Draw shadow
                        g2.setColor(new Color(0, 0, 0, 80));
                        g2.fillRoundRect(5, 5, getWidth()-5, getHeight()-5, 20, 20);

                        // Draw button background with gradient
                        Color topColor = isHovered ? bgColor.brighter().brighter() : bgColor.brighter();
                        GradientPaint gradient = new GradientPaint(
                                0, 0, topColor,
                                0, getHeight(), bgColor
                        );
                        g2.setPaint(gradient);
                        g2.fillRoundRect(inset, inset, getWidth()-inset*2-5, getHeight()-inset*2-5, 20, 20);

                        // Draw border
                        g2.setColor(bgColor.darker().darker());
                        g2.setStroke(new BasicStroke(3));
                        g2.drawRoundRect(inset+1, inset+1, getWidth()-inset*2-7, getHeight()-inset*2-7, 20, 20);

                        // Draw shine effect
                        g2.setColor(new Color(255, 255, 255, 100));
                        g2.fillRoundRect(inset+8, inset+8, getWidth()-inset*2-21, (getHeight()-inset*2)/2, 15, 15);

                        g2.dispose();
                        super.paintComponent(g);
                    }
                };

                btn.setFont(new Font("Comic Sans MS", Font.BOLD, 18));
                btn.setForeground(Color.WHITE);
                btn.setContentAreaFilled(false);
                btn.setBorderPainted(false);
                btn.setFocusPainted(false);
                btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

                // Add hover effect with proper state tracking
                btn.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (btn.isEnabled()) {
                            btn.setFont(new Font("Comic Sans MS", Font.BOLD, 20));
                            btn.putClientProperty("hovered", true);
                            btn.repaint();
                        }
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        btn.setFont(new Font("Comic Sans MS", Font.BOLD, 18));
                        btn.putClientProperty("hovered", false);
                        btn.repaint();
                    }
                });

                return btn;
            }

            private void animateCharacterTo(JLabel characterLabel, BufferedImage characterImg, int targetX, int targetY, Runnable onComplete) {
                new Thread(() -> {
                    try {
                        int startX = characterLabel.getX();
                        int startY = characterLabel.getY();
                        int steps = 40;

                        for (int i = 0; i <= steps; i++) {
                            double progress = i / (double) steps;
                            double eased = 1 - Math.pow(1 - progress, 3);

                            int currentX = (int) (startX + (targetX - startX) * eased);
                            int currentY = (int) (startY + (targetY - startY) * eased);

                            // Add bouncing walk effect
                            double bounce = Math.abs(Math.sin(progress * Math.PI * 6)) * 8;
                            currentY -= (int) bounce;

                            // Flip character based on direction
                            boolean flipHorizontal = targetX < startX;
                            BufferedImage frame = characterImg;

                            if (flipHorizontal) {
                                frame = flipImageHorizontally(characterImg);
                            }

                            // Scale character
                            BufferedImage scaledFrame = new BufferedImage(80, 80, BufferedImage.TYPE_INT_ARGB);
                            Graphics2D g = scaledFrame.createGraphics();
                            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                            g.drawImage(frame, 0, 0, 80, 80, null);
                            g.dispose();

                            final int finalX = currentX;
                            final int finalY = currentY;
                            final BufferedImage finalFrame = scaledFrame;

                            SwingUtilities.invokeLater(() -> {
                                characterLabel.setIcon(new ImageIcon(finalFrame));
                                characterLabel.setBounds(finalX, finalY, 80, 80);
                                levelPane.repaint();
                            });

                            Thread.sleep(25);
                        }

                        sleep(300);
                        if (onComplete != null) {
                            SwingUtilities.invokeLater(onComplete);
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }, "Character-Animator").start();
            }

            private BufferedImage flipImageHorizontally(BufferedImage img) {
                int w = img.getWidth();
                int h = img.getHeight();
                BufferedImage flipped = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = flipped.createGraphics();
                g.drawImage(img, w, 0, -w, h, null);
                g.dispose();
                return flipped;
            }

            private BufferedImage createSimpleCharacter() {
                // Creates a cute animated kid character if no image is provided
                BufferedImage img = new BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = img.createGraphics();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Head
                g.setColor(new Color(255, 220, 177));
                g.fillOval(35, 10, 30, 30);

                // Body
                g.setColor(new Color(100, 149, 237));
                g.fillRoundRect(42, 35, 16, 25, 8, 8);

                // Arms
                g.setColor(new Color(255, 220, 177));
                g.fillOval(32, 40, 10, 10);
                g.fillOval(58, 40, 10, 10);

                // Legs
                g.setColor(new Color(65, 105, 225));
                g.fillRoundRect(42, 60, 6, 20, 5, 5);
                g.fillRoundRect(52, 60, 6, 20, 5, 5);

                // Shoes
                g.setColor(new Color(139, 69, 19));
                g.fillOval(38, 75, 10, 8);
                g.fillOval(48, 75, 10, 8);

                // Face
                g.setColor(Color.BLACK);
                g.fillOval(42, 20, 4, 4);
                g.fillOval(54, 20, 4, 4);
                g.setStroke(new BasicStroke(2));
                g.drawArc(43, 26, 14, 8, 0, -180);

                // Cape (superhero touch)
                g.setColor(new Color(220, 20, 60));
                int[] xPoints = {50, 45, 55};
                int[] yPoints = {38, 70, 70};
                g.fillPolygon(xPoints, yPoints, 3);

                g.dispose();
                return img;
            }

            void showLevelSummary(LevelResult lr) {
                summaryPane.removeAll();

                BufferedImage celebrationBg = loadImageResource("/images/backgrounds/results_celebration.jpg");
                if (celebrationBg != null) {
                    JLabel bgLabel = new JLabel(new ImageIcon(celebrationBg.getScaledInstance(1400, 900, Image.SCALE_SMOOTH)));
                    bgLabel.setBounds(0, 0, 1400, 900);
                    summaryPane.add(bgLabel, Integer.valueOf(0));
                }

                String badgeType;
                if (lr.score == lr.total) {
                    badgeType = "gold";
                } else if (lr.score >= lr.total - 1) {
                    badgeType = "silver";
                } else if (lr.score >= lr.total / 2) {
                    badgeType = "bronze";
                } else {
                    badgeType = "starter";
                }

                BufferedImage badgeImage = ProfessorFrog.getBadgeImage(badgeType);
                if (badgeImage != null) {
                    JLabel frogLabel = new JLabel(new ImageIcon(badgeImage.getScaledInstance(600, 600, Image.SCALE_SMOOTH)));
                    frogLabel.setBounds(400, 200, 600, 600);
                    summaryPane.add(frogLabel, Integer.valueOf(2));
                }

                String badgeEmoji = (lr.score == lr.total) ? "Gold" :
                        (lr.score >= lr.total - 1) ? "Silver" :
                                (lr.score >= lr.total / 2) ? "Bronze" : "Starter";

                String resultText = lr.title + " Complete!<br>" +
                        "Score: " + lr.score + "/" + lr.total + "<br>" +
                        "Time: " + lr.seconds + "s<br>" +
                        "Badge: " + badgeEmoji;

                ResultsBox resultsBox = new ResultsBox(resultText);
                resultsBox.setBounds(950, 550, 400, 300);
                summaryPane.add(resultsBox, Integer.valueOf(2));

                summaryNext.setBounds(600, 800, 200, 60);
                summaryPane.add(summaryNext, Integer.valueOf(3));

                summaryPane.revalidate();
                summaryPane.repaint();

                while (AudioManager.isPlaying()) {
                    sleep(50);
                }

                AudioManager.playSound("/sounds/level_complete.wav");

                summaryNext.setEnabled(false);
                new Thread(() -> {
                    while (AudioManager.isPlaying()) {
                        sleep(50);
                    }
                    SwingUtilities.invokeLater(() -> summaryNext.setEnabled(true));
                }, "Summary-AudioWaiter").start();

                for (ActionListener old : summaryNext.getActionListeners()) {
                    summaryNext.removeActionListener(old);
                }
                final CountDownLatch latch = new CountDownLatch(1);
                summaryNext.addActionListener(e -> latch.countDown());
                showCard(CARD_SUMMARY);
                while (latch.getCount() > 0) {
                    sleep(25);
                }
            }

            void showFinalSummary(int total, int max, long secs, List<LevelResult> perLevel) {
                finalPane.removeAll();

                BufferedImage celebrationBg = loadImageResource("/images/backgrounds/results_celebration.jpg");
                if (celebrationBg != null) {
                    JLabel bgLabel = new JLabel(new ImageIcon(celebrationBg.getScaledInstance(1400, 900, Image.SCALE_SMOOTH)));
                    bgLabel.setBounds(0, 0, 1400, 900);
                    finalPane.add(bgLabel, Integer.valueOf(0));
                }

                String finalBadgeType;
                if (total == max) {
                    finalBadgeType = "green hero";
                } else if (total >= max - 2) {
                    finalBadgeType = "eco star";
                } else if (total >= max / 2) {
                    finalBadgeType = "earth helper";
                } else {
                    finalBadgeType = "steward in training";
                }

                BufferedImage badgeImage = ProfessorFrog.getBadgeImage(finalBadgeType);
                if (badgeImage != null) {
                    JLabel frogLabel = new JLabel(new ImageIcon(badgeImage.getScaledInstance(600, 600, Image.SCALE_SMOOTH)));
                    frogLabel.setBounds(400, 200, 600, 600);
                    finalPane.add(frogLabel, Integer.valueOf(2));
                }

                StringBuilder sb = new StringBuilder("All Levels Complete!<br><br>");
                for (LevelResult lr : perLevel) {
                    sb.append(lr.title).append(": ")
                            .append(lr.score).append("/").append(lr.total)
                            .append(" (").append(lr.seconds).append("s)<br>");
                }

                String badge = (total == max) ? "Green Hero" :
                        (total >= max - 2) ? "Eco Star" :
                                (total >= max / 2) ? "Earth Helper" : "Steward in Training";
                sb.append("<br>Total: ").append(total).append("/").append(max)
                        .append("<br>Time: ").append(secs).append("s<br>Badge: ").append(badge);

                ResultsBox resultsBox = new ResultsBox(sb.toString());
                resultsBox.setBounds(50, 550, 400, 300);
                finalPane.add(resultsBox, Integer.valueOf(2));

                finalClose.setBounds(600, 800, 200, 60);
                finalPane.add(finalClose, Integer.valueOf(3));

                finalPane.revalidate();
                finalPane.repaint();

                while (AudioManager.isPlaying()) {
                    sleep(50);
                }

                AudioManager.playSound("/sounds/congratulations.wav");

                finalClose.setEnabled(false);
                new Thread(() -> {
                    while (AudioManager.isPlaying()) {
                        sleep(50);
                    }
                    SwingUtilities.invokeLater(() -> finalClose.setEnabled(true));
                }, "Final-AudioWaiter").start();

                for (ActionListener old : finalClose.getActionListeners()) {
                    finalClose.removeActionListener(old);
                }
                final CountDownLatch latch = new CountDownLatch(1);
                finalClose.addActionListener(e -> {
                    AudioManager.playSound("/sounds/goodbye.wav");
                    while (AudioManager.isPlaying()) {
                        sleep(50);
                    }
                    latch.countDown();
                });
                showCard(CARD_FINAL);
                while (latch.getCount() > 0) {
                    sleep(25);
                }
            }

            static void sleep(long ms) {
                try {
                    Thread.sleep(ms);
                } catch (Exception ignore) {
                }
            }

            /**
             * Load an image resource. Accepts either "/path/to/res" or "path/to/res".
             */
            static BufferedImage loadImageResource(String path) {
                try {
                    String p = path;
                    if (!p.startsWith("/")) p = "/" + p;
                    InputStream in = GreenerDavisGame.class.getResourceAsStream(p);
                    if (in != null) {
                        return ImageIO.read(in);
                    }
                    System.err.println("Image not found: " + p);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return null;
            }
        }

        static List<Level> buildLevels() {
            return Arrays.asList(
                    new Level("l1", "Beginner", buildLevel1()),
                    new Level("l2", "Explorer", buildLevel2()),
                    new Level("l3", "Hero", buildLevel3())
            );
        }

        static List<Scene> buildLevel1() {
            List<Scene> s = new ArrayList<>();
            s.add(new Scene("l1-litter", "Park & Creek: Don't Litter",
                    "You finish a snack by the creek. What do you do with the wrapper?",
                    Arrays.asList(
                            new Option("1", "Put it in your pocket until you find a trash can.", true, "Nice! Wildlife stays safe and the creek stays clean."),
                            new Option("2", "Toss it on the ground. It's small—no big deal, right?", false, "Even small litter harms animals and can wash into the creek.")
                    ), "images/l1/park_creek.jpg", "Creek with ducks and nearby trash can."));
            s.add(new Scene("l1-lids", "Windy Alley: Close Cart Lids",
                    "It's windy and carts are out. What's the best move?",
                    Arrays.asList(
                            new Option("1", "Close trash and recycling lids so nothing blows out.", true, "Perfect! Closed lids stop accidental litter."),
                            new Option("2", "Leave lids open—it's faster.", false, "Wind can blow items into streets and storm drains.")
                    ), "images/l1/windy_alley.jpg", "Carts on breezy day."));
            s.add(new Scene("l1-organics", "Kitchen: Food Scraps",
                    "Clearing plates after dinner. Where should food scraps go?",
                    Arrays.asList(
                            new Option("1", "Green organics cart (compost).", true, "Awesome! Compost turns scraps into soil helpers."),
                            new Option("2", "Trash cart.", false, "Food in trash makes more landfill gas and waste.")
                    ), "images/l1/kitchen_organics.jpg", "Food-scrap pail and green organics cart."));
            s.add(new Scene("l1-irrigation", "Yard Care: Smart Watering",
                    "It's hot and sunny at 2 PM. When should you run the sprinklers?",
                    Arrays.asList(
                            new Option("1", "At night, when it's cooler.", true, "Less evaporation means more water for plants."),
                            new Option("2", "Right now in the heat of the day.", false, "Water evaporates fast—plants get less.")
                    ), "images/l1/yard_irrigation.jpg", "Yard sprinklers day vs evening."));
            s.add(new Scene("l1-3ps", "Bathroom: Only Flush the 3 Ps",
                    "You're about to flush. What belongs in the toilet?",
                    Arrays.asList(
                            new Option("1", "Only pee, poo, and toilet paper.", true, "Yes! Pipes stay clean and the sewer works better."),
                            new Option("2", "Wipes, floss, and cotton swabs too.", false, "Those clog pipes—use the trash.")
                    ), "images/l1/bathroom_3ps.jpg", "Toilet with small trash can."));
            return s;
        }

        static List<Scene> buildLevel2() {
            List<Scene> s = new ArrayList<>();
            s.add(new Scene("l2-leak", "Report a Leaky Faucet",
                    "You notice a faucet dripping at school. Best choice?",
                    Arrays.asList(
                            new Option("1", "Tell a teacher or custodian so it can be fixed.", true, "Great! Fixing leaks saves lots of water."),
                            new Option("2", "Ignore it—tiny drips don't matter.", false, "Small drips add up to big waste.")
                    ), "images/l2/leaky_faucet.jpg", "Close-up of dripping faucet."));
            s.add(new Scene("l2-fruit", "Pick Up Fallen Fruit",
                    "There's fallen fruit under a tree. What should be done?",
                    Arrays.asList(
                            new Option("1", "Pick it up and compost it / organics.", true, "Nice! Picking it up helps prevent pests."),
                            new Option("2", "Leave it—it will disappear eventually.", false, "Left fruit attracts pests.")
                    ), "images/l2/fallen_fruit.jpg", "Sidewalk with fallen fruit."));
            s.add(new Scene("l2-wild", "Don't Feed Wildlife",
                    "Ducks at the pond look hungry. What's best?",
                    Arrays.asList(
                            new Option("1", "Enjoy watching but don't feed them.", true, "Right! Feeding wildlife can harm their health."),
                            new Option("2", "Feed them bread—it's tasty.", false, "Bread can make them sick.")
                    ), "images/l2/dont_feed_wildlife.jpg", "Ducks near pond with sign."));
            s.add(new Scene("l2-box", "Flatten Cardboard",
                    "A big box doesn't fit in the cart. What do you do?",
                    Arrays.asList(
                            new Option("1", "Flatten it so it fits and can be recycled.", true, "Perfect! Saves space and prevents jams."),
                            new Option("2", "Stuff it in whole and force the lid down.", false, "That causes overflows and jams.")
                    ), "images/l2/flatten_boxes.jpg", "Flattening a cardboard box."));
            s.add(new Scene("l2-loose", "Recyclables: Keep Them Loose",
                    "You have bottles and cans in a plastic bag. Best choice?",
                    Arrays.asList(
                            new Option("1", "Empty into the cart; reuse/trash the bag.", true, "Yes! Recyclables should be loose."),
                            new Option("2", "Tie the bag and toss into recycling.", false, "Bagged recyclables can be missed.")
                    ), "images/l2/loose_recycling.jpg", "Loose bottles and cans in cart."));
            return s;
        }

        static List<Scene> buildLevel3() {
            List<Scene> s = new ArrayList<>();
            s.add(new Scene("l3-bugs", "Not All Bugs Are Bad",
                    "You see ladybugs on a plant. What's best?",
                    Arrays.asList(
                            new Option("1", "Leave them—they're helpful.", true, "Ladybugs eat pests and protect plants."),
                            new Option("2", "Spray all insects just in case.", false, "That can harm helpful insects.")
                    ), "images/l3/good_bugs.jpg", "Ladybugs on a leaf."));
            s.add(new Scene("l3-fog", "Fats, Oils, and Grease (FOG)",
                    "After cooking, where should cooled grease go?",
                    Arrays.asList(
                            new Option("1", "Into a container, then trash it.", true, "Correct! FOG in drains clogs pipes."),
                            new Option("2", "Pour it down the sink slowly.", false, "That causes blockages and sewer problems.")
                    ), "images/l3/fog_oils.jpg", "Pan with oil and a grease jar."));
            s.add(new Scene("l3-drain", "Storm Drains Lead to Creeks",
                    "You spot someone sweeping leaves into a storm drain. Best action?",
                    Arrays.asList(
                            new Option("1", "Keep leaves out; use green waste/organics.", true, "Yes—drains flow to waterways."),
                            new Option("2", "It's fine—drains will handle it.", false, "Debris blocks drains and pollutes.")
                    ), "images/l3/storm_drain.jpg", "Curbside storm drain."));
            s.add(new Scene("l3-tap", "Tap vs. Bottled Water",
                    "You're thirsty at the park. Best choice?",
                    Arrays.asList(
                            new Option("1", "Refillable bottle at tap/fountain.", true, "Great! Saves money and plastic."),
                            new Option("2", "Always buy bottled water.", false, "Bottles make more waste and cost more.")
                    ), "images/l3/tap_vs_bottle.jpg", "Fountain with refill bottle."));
            s.add(new Scene("l3-combo", "Recycling Combo Challenge",
                    "Choose the BEST combo:",
                    Arrays.asList(
                            new Option("1", "Flatten boxes + loose recyclables + lids closed.", true, "Perfect combo! You're a recycling pro."),
                            new Option("2", "Boxes whole + bagged recyclables + lids open.", false, "That causes overflows and lost recyclables.")
                    ), "images/l3/recycle_combo.jpg", "Flattened box, loose cans, closed lid."));
            return s;
        }

        static class Engine {
            final AppUI ui;
            final List<Level> levels;
            final int soft, hard;

            Engine(AppUI ui, List<Level> levels, int softSec, int hardSec) {
                this.ui = ui;
                this.levels = levels;
                this.soft = softSec;
                this.hard = hardSec;
            }

            /** -------------- FIX ADDED HERE -------------- **/
            /** Loads an image safely from /resources/... */
            BufferedImage loadImageResource(String path) {
                try {
                    URL url = getClass().getResource(path);
                    if (url == null) {
                        System.err.println("❌ Image not found: " + path);
                        return null;
                    }
                    return ImageIO.read(url);
                } catch (Exception ex) {
                    ex.printStackTrace();
                    return null;
                }
            }
            /** --------------------------------------------- **/

            void run() {
                ui.showWelcome();

                ui.startTimer();
                long allStart = System.currentTimeMillis();
                List<LevelResult> perLevel = new ArrayList<>();
                int total = 0, max = 0;
                Set<String> done = new HashSet<>();

                while (true) {
                    String pick = ui.chooseLevel(levels);
                    Level lvl = levels.stream().filter(l -> l.title.equals(pick)).findFirst().orElse(null);
                    if (lvl == null) break;

                    AppUI.sleep(10000);

                    Result r = playLevel(lvl);
                    perLevel.add(new LevelResult(lvl.title, r.score, r.totalBest, r.secs()));
                    total += r.score;
                    max += r.totalBest;
                    done.add(lvl.id);
                    ui.showLevelSummary(perLevel.get(perLevel.size() - 1));

                    if (done.size() == levels.size()) break;

                    while (AudioManager.isPlaying()) {
                        AppUI.sleep(50);
                    }
                    AudioManager.playSound("/sounds/play_another.wav");

                    while (AudioManager.isPlaying()) {
                        AppUI.sleep(50);
                    }

                    int resp = JOptionPane.showConfirmDialog(
                            ui.frame, "Play another level?", "Greener Davis",
                            JOptionPane.YES_NO_OPTION
                    );
                    if (resp != JOptionPane.YES_OPTION) break;
                }

                long allEnd = System.currentTimeMillis();
                ui.stopTimer();
                ui.showFinalSummary(total, max, (allEnd - allStart) / 1000L, perLevel);
            }

            Result playLevel(Level lvl) {
                Result r = new Result();
                r.totalBest = lvl.scenes.size();
                r.startedAtMs = System.currentTimeMillis();
                boolean nudged = false;
                int idx = 0;

                for (Scene s : lvl.scenes) {
                    long elapsed = (System.currentTimeMillis() - r.startedAtMs) / 1000L;

                    if (!nudged && elapsed > soft) {
                        JOptionPane.showMessageDialog(ui.frame,
                                "Heads up: let's finish this level soon.",
                                "Greener Davis", JOptionPane.PLAIN_MESSAGE);
                        nudged = true;
                    }
                    if (elapsed >= hard) {
                        JOptionPane.showMessageDialog(ui.frame,
                                "Time's up for this level.",
                                "Greener Davis", JOptionPane.PLAIN_MESSAGE);
                        break;
                    }

                    String choice = playScene(s, ++idx, lvl.scenes.size());
                    Option picked = s.options.stream()
                            .filter(o -> o.key.equalsIgnoreCase(choice))
                            .findFirst()
                            .orElse(null);

                    if (picked != null && picked.isBest) {
                        r.score++;
                    }
                }

                r.endedAtMs = System.currentTimeMillis();
                return r;
            }

            String playScene(Scene s, int idx, int total) {
                ui.sceneTitle.setText("Scene " + idx + " of " + total + ": " + s.title);
                ui.scenePrompt.setText(s.prompt);

                BufferedImage bgImage = loadImageResource(s.imagePath);
                if (bgImage != null) {
                    int targetWidth = 1200;
                    int targetHeight = 600;

                    BufferedImage canvas = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
                    Graphics2D g = canvas.createGraphics();
                    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    g.setColor(new Color(175, 238, 238));
                    g.fillRect(0, 0, targetWidth, targetHeight);

                    double scale = (double) targetHeight / bgImage.getHeight();
                    int scaledWidth = (int) (bgImage.getWidth() * scale);
                    int scaledHeight = targetHeight;

                    int x = (targetWidth - scaledWidth) / 2;

                    g.drawImage(bgImage, x, 0, scaledWidth, scaledHeight, null);
                    g.dispose();

                    ui.sceneImage.setIcon(new ImageIcon(canvas));
                }

                String questionAudio = "/sounds/questions/" + s.id.replaceAll("-", "_") + ".wav";
                AudioManager.playSound(questionAudio);

                ui.sceneOptionsBox.removeAll();
                ui.optionGroup = new ButtonGroup();

                for (Option o : s.options) {
                    JRadioButton btn = new JRadioButton(o.key + ") " + o.text);
                    btn.setActionCommand(o.key);
                    btn.setFont(new Font("Comic Sans MS", Font.BOLD, 16));
                    btn.setBackground(new Color(175, 238, 238));

                    btn.addActionListener(e -> {
                        String answerAudio = "/sounds/answers/" + s.id.replaceAll("-", "_") + "_a" + o.key + ".wav";
                        AudioManager.playSound(answerAudio);
                    });

                    ui.optionGroup.add(btn);
                    ui.sceneOptionsBox.add(btn);
                }

                final String[] chosen = {null};

                ActionListener al = e -> {
                    ButtonModel sel = ui.optionGroup.getSelection();
                    if (sel == null) {
                        AudioManager.playSound("/sounds/please_select_option.wav");

                        new Thread(() -> {
                            while (AudioManager.isPlaying()) {
                                AppUI.sleep(50);
                            }
                            SwingUtilities.invokeLater(() ->
                                    JOptionPane.showMessageDialog(ui.frame,
                                            "Please select an option!",
                                            "Greener Davis",
                                            JOptionPane.PLAIN_MESSAGE)
                            );
                        }).start();
                        return;
                    }
                    chosen[0] = sel.getActionCommand();
                };

                for (ActionListener old : ui.sceneChoose.getActionListeners()) {
                    ui.sceneChoose.removeActionListener(old);
                }
                ui.sceneChoose.addActionListener(al);

                ui.showCard(AppUI.CARD_SCENE);

                while (chosen[0] == null) {
                    AppUI.sleep(25);
                }

                Option picked = s.options.stream()
                        .filter(o -> o.key.equalsIgnoreCase(chosen[0]))
                        .findFirst()
                        .orElse(null);

                if (picked != null) {
                    showFeedbackWithAnimation(s, picked, bgImage);
                }

                return chosen[0];
            }

            void showFeedbackWithAnimation(Scene s, Option picked, BufferedImage background) {
                boolean isCorrect = picked.isBest;

                if (background != null) {
                    int targetWidth = 1200;
                    int targetHeight = 600;

                    BufferedImage canvas = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
                    Graphics2D g = canvas.createGraphics();
                    g.setColor(new Color(175, 238, 238));
                    g.fillRect(0, 0, targetWidth, targetHeight);

                    double scale = (double) targetHeight / background.getHeight();
                    int scaledWidth = (int) (background.getWidth() * scale);
                    int scaledHeight = targetHeight;
                    int x = (targetWidth - scaledWidth) / 2;
                    g.drawImage(background, x, 0, scaledWidth, scaledHeight, null);
                    g.dispose();

                    ProfessorFrog.hopIn(ui.sceneImage, canvas, isCorrect);
                    AppUI.sleep(2000);
                }

                String feedbackSound = isCorrect ?
                        "/sounds/feedback/great_job_" + (new Random().nextInt(3) + 1) + ".wav" :
                        "/sounds/feedback/oopsie_" + (new Random().nextInt(3) + 1) + ".wav";
                AudioManager.playSound(feedbackSound);
                AppUI.sleep(2000);

                String explanationSound = "/sounds/explanations/" + s.id.replaceAll("-", "_") +
                        (isCorrect ? "_correct" : "_wrong") + ".wav";
                AudioManager.playSound(explanationSound);

                CountDownLatch overlayLatch = new CountDownLatch(1);
                SwingUtilities.invokeLater(() -> {
                    FeedbackOverlay overlay = new FeedbackOverlay(ui.frame);
                    overlay.showFeedback(picked.feedback, isCorrect, () -> overlayLatch.countDown());
                });

                while (overlayLatch.getCount() > 0) {
                    AppUI.sleep(50);
                }

                if (background != null) {
                    int targetWidth = 1200;
                    int targetHeight = 600;

                    BufferedImage canvas = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
                    Graphics2D g = canvas.createGraphics();
                    g.setColor(new Color(175, 238, 238));
                    g.fillRect(0, 0, targetWidth, targetHeight);

                    double scale = (double) targetHeight / background.getHeight();
                    int scaledWidth = (int) (background.getWidth() * scale);
                    int scaledHeight = targetHeight;
                    int x = (targetWidth - scaledWidth) / 2;
                    g.drawImage(background, x, 0, scaledWidth, scaledHeight, null);
                    g.dispose();

                    ProfessorFrog.hopAway(ui.sceneImage, canvas, isCorrect);
                    AppUI.sleep(2000);
                }

                AppUI.sleep(1000);
            }
        }
    }

    public static void main(String[] args) {
        UIManager.put("OptionPane.messageFont", new Font("Comic Sans MS", Font.PLAIN, 18));
        UIManager.put("OptionPane.buttonFont", new Font("Comic Sans MS", Font.BOLD, 16));

        SwingUtilities.invokeLater(() -> {
            Level.AppUI ui = new Level.AppUI();
            List<Level> levels = Level.buildLevels();
            Level.Engine engine = new Level.Engine(ui, levels, 420, 540);

            new Thread(engine::run, "GreenerDavis-Engine").start();
        });
    }
}
