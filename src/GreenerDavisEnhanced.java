// ========================================
// GREENER DAVIS - ENHANCED VERSION
// Educational Game for Kids (Grades 1-5)
// ========================================

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.awt.geom.*;
import java.io.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.*;
import javax.sound.sampled.*;
import javax.imageio.ImageIO;

public class GreenerDavisEnhanced {

    // ========================================
    // PARTICLE SYSTEM FOR VISUAL EFFECTS
    // ========================================
    static class Particle {
        double x, y, vx, vy;
        Color color;
        int life, maxLife;
        float size;

        Particle(double x, double y, double vx, double vy, Color color, int maxLife, float size) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.color = color;
            this.life = maxLife;
            this.maxLife = maxLife;
            this.size = size;
        }

        boolean update() {
            x += vx;
            y += vy;
            vy += 0.2; // Gravity
            life--;
            return life > 0;
        }

        void draw(Graphics2D g) {
            float alpha = (float) life / maxLife;
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)(alpha * 255)));
            g.fill(new Ellipse2D.Double(x - size/2, y - size/2, size, size));
        }
    }

    static class ParticleSystem {
        private List<Particle> particles = Collections.synchronizedList(new ArrayList<>());
        private boolean active = false;

        void createConfetti(int centerX, int centerY) {
            active = true;
            Color[] colors = {
                    Color.RED, Color.ORANGE, Color.YELLOW,
                    Color.GREEN, Color.BLUE, Color.MAGENTA,
                    new Color(255, 105, 180), new Color(138, 43, 226)
            };

            Random rand = new Random();
            for (int i = 0; i < 100; i++) {
                double angle = rand.nextDouble() * Math.PI * 2;
                double speed = rand.nextDouble() * 8 + 4;
                particles.add(new Particle(
                        centerX, centerY,
                        Math.cos(angle) * speed,
                        Math.sin(angle) * speed - 5,
                        colors[rand.nextInt(colors.length)],
                        60 + rand.nextInt(40),
                        8 + rand.nextFloat() * 6
                ));
            }
        }

        void createSparkles(int centerX, int centerY) {
            active = true;
            Random rand = new Random();
            Color[] sparkleColors = {Color.YELLOW, Color.WHITE, new Color(255, 215, 0)};

            for (int i = 0; i < 30; i++) {
                double angle = rand.nextDouble() * Math.PI * 2;
                double speed = rand.nextDouble() * 6 + 2;
                particles.add(new Particle(
                        centerX, centerY,
                        Math.cos(angle) * speed,
                        Math.sin(angle) * speed,
                        sparkleColors[rand.nextInt(sparkleColors.length)],
                        40 + rand.nextInt(20),
                        6 + rand.nextFloat() * 4
                ));
            }
        }

        void createSmokeCloud(int centerX, int centerY) {
            active = true;
            Random rand = new Random();
            for (int i = 0; i < 20; i++) {
                double angle = rand.nextDouble() * Math.PI * 2;
                double speed = rand.nextDouble() * 3 + 1;
                particles.add(new Particle(
                        centerX, centerY,
                        Math.cos(angle) * speed,
                        Math.sin(angle) * speed - 2,
                        new Color(150, 150, 150),
                        30 + rand.nextInt(20),
                        15 + rand.nextFloat() * 10
                ));
            }
        }

        void update() {
            particles.removeIf(p -> !p.update());
            if (particles.isEmpty()) {
                active = false;
            }
        }

        void draw(Graphics2D g) {
            for (Particle p : particles) {
                p.draw(g);
            }
        }

        boolean isActive() {
            return active;
        }
    }

    // ========================================
    // ANIMATED SPRITE SYSTEM
    // ========================================
    static class AnimatedSprite {
        private BufferedImage[] frames;
        private int currentFrame = 0;
        private long lastFrameTime;
        private int frameDelay; // milliseconds

        AnimatedSprite(BufferedImage[] frames, int fps) {
            this.frames = frames;
            this.frameDelay = 1000 / fps;
            this.lastFrameTime = System.currentTimeMillis();
        }

        BufferedImage getCurrentFrame() {
            long now = System.currentTimeMillis();
            if (now - lastFrameTime > frameDelay) {
                currentFrame = (currentFrame + 1) % frames.length;
                lastFrameTime = now;
            }
            return frames[currentFrame];
        }

        void reset() {
            currentFrame = 0;
            lastFrameTime = System.currentTimeMillis();
        }
    }

    // ========================================
    // ENHANCED AUDIO MANAGER
    // ========================================
    static class EnhancedAudioManager {
        private static Map<String, Clip> audioCache = new ConcurrentHashMap<>();
        private static Queue<AudioTask> audioQueue = new ConcurrentLinkedQueue<>();
        private static boolean isPlaying = false;
        private static float masterVolume = 0.8f;
        private static float musicVolume = 0.7f;
        private static float sfxVolume = 1.0f;

        static class AudioTask {
            String path;
            Runnable onComplete;
            boolean isMusic;

            AudioTask(String path, Runnable onComplete, boolean isMusic) {
                this.path = path;
                this.onComplete = onComplete;
                this.isMusic = isMusic;
            }
        }

        public static void playSound(String resourcePath, boolean isMusic) {
            playSound(resourcePath, null, isMusic);
        }

        public static void playSound(String resourcePath, Runnable onComplete, boolean isMusic) {
            audioQueue.offer(new AudioTask(resourcePath, onComplete, isMusic));
            if (!isPlaying) {
                playNextInQueue();
            }
        }

        private static void playNextInQueue() {
            AudioTask task = audioQueue.poll();
            if (task == null) {
                isPlaying = false;
                return;
            }

            isPlaying = true;
            new Thread(() -> {
                try {
                    Clip clip = audioCache.get(task.path);
                    if (clip == null) {
                        InputStream audioSrc = GreenerDavisEnhanced.class.getResourceAsStream(task.path);
                        if (audioSrc == null) {
                            System.err.println("Audio not found: " + task.path);
                            playNextInQueue();
                            return;
                        }
                        AudioInputStream audioIn = AudioSystem.getAudioInputStream(new BufferedInputStream(audioSrc));
                        clip = AudioSystem.getClip();
                        clip.open(audioIn);
                        audioCache.put(task.path, clip);
                    }

                    clip.setFramePosition(0);

                    try {
                        FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                        float volume = task.isMusic ? musicVolume : sfxVolume;
                        float db = (float)(Math.log(volume * masterVolume) / Math.log(10.0) * 20.0);
                        gainControl.setValue(Math.max(db, gainControl.getMinimum()));
                    } catch (Exception ignored) {}

                    clip.start();
                    Thread.sleep(clip.getMicrosecondLength() / 1000);
                    Thread.sleep(100);

                    if (task.onComplete != null) {
                        SwingUtilities.invokeLater(task.onComplete);
                    }

                    playNextInQueue();

                } catch (Exception e) {
                    e.printStackTrace();
                    playNextInQueue();
                }
            }).start();
        }

        public static void setVolume(float master, float music, float sfx) {
            masterVolume = Math.max(0, Math.min(1, master));
            musicVolume = Math.max(0, Math.min(1, music));
            sfxVolume = Math.max(0, Math.min(1, sfx));
        }

        public static void stopAll() {
            audioQueue.clear();
            isPlaying = false;
            for (Clip clip : audioCache.values()) {
                if (clip.isRunning()) {
                    clip.stop();
                }
            }
        }
    }

    // ========================================
    // ACHIEVEMENT SYSTEM
    // ========================================
    static class Achievement {
        String id, title, description, badgeIcon;
        boolean unlocked;
        int points;

        Achievement(String id, String title, String description, String badgeIcon, int points) {
            this.id = id;
            this.title = title;
            this.description = description;
            this.badgeIcon = badgeIcon;
            this.points = points;
            this.unlocked = false;
        }
    }

    static class AchievementManager {
        private static Map<String, Achievement> achievements = new LinkedHashMap<>();
        private static int totalPoints = 0;

        static {
            // Initialize achievements
            achievements.put("first_steps", new Achievement("first_steps", "First Steps",
                    "Complete your first level!", "🌱", 10));
            achievements.put("perfect_score", new Achievement("perfect_score", "Perfect!",
                    "Get 100% in a level!", "⭐", 25));
            achievements.put("speed_demon", new Achievement("speed_demon", "Speed Demon",
                    "Complete a level in under 2 minutes!", "⚡", 20));
            achievements.put("water_warrior", new Achievement("water_warrior", "Water Warrior",
                    "Master all water conservation questions!", "💧", 30));
            achievements.put("recycling_guru", new Achievement("recycling_guru", "Recycling Guru",
                    "Master all recycling questions!", "♻️", 30));
            achievements.put("green_hero", new Achievement("green_hero", "Green Hero",
                    "Complete all levels with gold badges!", "🏆", 100));
        }

        static void unlock(String achievementId) {
            Achievement ach = achievements.get(achievementId);
            if (ach != null && !ach.unlocked) {
                ach.unlocked = true;
                totalPoints += ach.points;
                showAchievementPopup(ach);
            }
        }

        static void showAchievementPopup(Achievement ach) {
            SwingUtilities.invokeLater(() -> {
                JWindow popup = new JWindow();
                popup.setSize(300, 120);
                popup.setAlwaysOnTop(true);

                JPanel panel = new JPanel();
                panel.setLayout(new BorderLayout(10, 10));
                panel.setBackground(new Color(255, 215, 0));
                panel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Color.ORANGE, 3),
                        new EmptyBorder(10, 10, 10, 10)
                ));

                JLabel titleLabel = new JLabel(ach.badgeIcon + " " + ach.title);
                titleLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 18));
                titleLabel.setForeground(new Color(139, 69, 19));

                JLabel descLabel = new JLabel(ach.description);
                descLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 14));

                JLabel pointsLabel = new JLabel("+" + ach.points + " points!");
                pointsLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 14));
                pointsLabel.setForeground(new Color(0, 128, 0));

                panel.add(titleLabel, BorderLayout.NORTH);
                panel.add(descLabel, BorderLayout.CENTER);
                panel.add(pointsLabel, BorderLayout.SOUTH);

                popup.add(panel);

                Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
                popup.setLocation(screen.width - 320, 100);
                popup.setVisible(true);

                EnhancedAudioManager.playSound("/sounds/achievement.wav", false);

                // FIXED: Specify javax.swing.Timer explicitly to avoid ambiguity
                javax.swing.Timer timer = new javax.swing.Timer(3000, e -> {
                    popup.dispose();
                });
                timer.setRepeats(false);
                timer.start();
            });
        }

        static int getTotalPoints() {
            return totalPoints;
        }

        static List<Achievement> getAll() {
            return new ArrayList<>(achievements.values());
        }
    }

    // ========================================
    // SAVE/LOAD SYSTEM
    // ========================================
    static class SaveManager {
        private static final String SAVE_FILE = System.getProperty("user.home") + "/.greenerdavis/save.dat";

        static class SaveData implements Serializable {
            int totalScore;
            int levelsCompleted;
            Set<String> unlockedAchievements;
            Map<String, Integer> levelBestScores;
            long totalPlayTime;

            SaveData() {
                unlockedAchievements = new HashSet<>();
                levelBestScores = new HashMap<>();
            }
        }

        static void save(SaveData data) {
            try {
                File saveDir = new File(System.getProperty("user.home") + "/.greenerdavis");
                if (!saveDir.exists()) {
                    saveDir.mkdirs();
                }

                try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SAVE_FILE))) {
                    oos.writeObject(data);
                }
            } catch (IOException e) {
                System.err.println("Failed to save: " + e.getMessage());
            }
        }

        static SaveData load() {
            try {
                File saveFile = new File(SAVE_FILE);
                if (!saveFile.exists()) {
                    return new SaveData();
                }

                try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(SAVE_FILE))) {
                    return (SaveData) ois.readObject();
                }
            } catch (Exception e) {
                System.err.println("Failed to load: " + e.getMessage());
                return new SaveData();
            }
        }
    }

    // ========================================
    // ENHANCED PROFESSOR FROG
    // ========================================
    static class EnhancedProfessorFrog {
        private static BufferedImage happyImage, sadImage, neutralImage;
        private static BufferedImage thinkingImage, celebrateImage;

        static {
            try {
                happyImage = loadTransparentImage("/images/professor/professor_frog_happy.png");
                sadImage = loadTransparentImage("/images/professor/professor_frog_sad.png");
                neutralImage = loadTransparentImage("/images/professor/professor_frog_neutral.png");
                thinkingImage = loadTransparentImage("/images/professor/professor_frog_thinking.png");
                celebrateImage = loadTransparentImage("/images/professor/professor_frog_celebrate.png");
            } catch (Exception e) {
                System.err.println("Professor Frog images not found.");
            }
        }

        private static BufferedImage loadTransparentImage(String path) {
            try {
                BufferedImage img = ImageIO.read(GreenerDavisEnhanced.class.getResourceAsStream(path));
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

        // Smooth, bouncy hop animation with rotation
        public static void animatedHopIn(JLabel overlay, JLabel scene, String emotion, ParticleSystem particles) {
            new Thread(() -> {
                try {
                    BufferedImage frogImage = getImageForEmotion(emotion);
                    if (frogImage == null) return;

                    Icon icon = scene.getIcon();
                    if (icon == null) return;

                    int bgWidth = icon.getIconWidth();
                    int bgHeight = icon.getIconHeight();
                    int frogHeight = (int)(bgHeight * 0.50);
                    int frogWidth = (int)((double)frogImage.getWidth() / frogImage.getHeight() * frogHeight);
                    int targetX = bgWidth - frogWidth - 30;
                    int targetY = bgHeight - frogHeight - 20;

                    // Enhanced animation with 60 frames for smoothness
                    for (int i = 0; i <= 60; i++) {
                        double progress = i / 60.0;
                        // Elastic easing
                        double eased = progress < 0.5
                                ? 0.5 * Math.pow(2 * progress, 3)
                                : 1 - 0.5 * Math.pow(-2 * progress + 2, 3);

                        int startX = bgWidth + 50;
                        int currentX = (int)(startX - (startX - targetX) * eased);

                        // Parabolic hop with extra bounce
                        double hopHeight = Math.sin(progress * Math.PI) * 60 + Math.sin(progress * Math.PI * 2) * 15;
                        int currentY = targetY - (int)hopHeight;

                        // Slight rotation during hop
                        double rotation = Math.sin(progress * Math.PI) * 0.15;

                        BufferedImage frame = new BufferedImage(bgWidth, bgHeight, BufferedImage.TYPE_INT_ARGB);
                        Graphics2D g = frame.createGraphics();
                        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                        // Apply rotation
                        AffineTransform old = g.getTransform();
                        g.rotate(rotation, currentX + frogWidth/2, currentY + frogHeight/2);

                        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.9f));
                        g.drawImage(frogImage, currentX, currentY, frogWidth, frogHeight, null);

                        g.setTransform(old);

                        // Add shadow
                        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.2f));
                        g.setColor(Color.BLACK);
                        g.fillOval(currentX + 10, targetY + frogHeight - 10, frogWidth - 20, 20);

                        g.dispose();

                        final BufferedImage finalFrame = frame;
                        SwingUtilities.invokeLater(() -> {
                            overlay.setIcon(new ImageIcon(finalFrame));
                            overlay.repaint();
                        });
                        Thread.sleep(16); // ~60 FPS
                    }

                    // Create particles when landing
                    if (emotion.equals("happy") || emotion.equals("celebrate")) {
                        particles.createSparkles(targetX + frogWidth/2, targetY + frogHeight);
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();
        }

        private static BufferedImage getImageForEmotion(String emotion) {
            switch (emotion.toLowerCase()) {
                case "happy": return happyImage;
                case "sad": return sadImage;
                case "thinking": return thinkingImage;
                case "celebrate": return celebrateImage;
                default: return neutralImage;
            }
        }
    }

    // Rest of the code structure would continue with enhanced versions of:
    // - GameLevel class with difficulty scaling
    // - MiniGame abstract class and implementations
    // - EnhancedUI with animated backgrounds
    // - Tutorial system
    // - Progress dashboard
    // etc.

    // ========================================
    // MAIN METHOD
    // ========================================
    public static void main(String[] args) {
        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Load save data
        SaveManager.SaveData saveData = SaveManager.load();

        SwingUtilities.invokeLater(() -> {
            // Initialize enhanced game with all new features
            System.out.println("🌍 Greener Davis - Enhanced Edition Loading...");
            System.out.println("✅ Animation System: Ready");
            System.out.println("✅ Particle Effects: Ready");
            System.out.println("✅ Achievement System: Ready");
            System.out.println("✅ Save System: Ready");
            System.out.println("🎮 Starting Game...\n");

            // Launch game (rest of initialization)
        });
    }
}