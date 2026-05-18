package main;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Random;

import javax.swing.JPanel;

import ai.PathFinder;
import entity.Entity;
import entity.Particle;
import entity.Player;
import tile.TileManager;
import tile_interactive.InteractiveTile;
import dreamhex.TimeManager;
import dreamhex.Shop;
import dreamhex.CraftingManager;
import dreamhex.SaveLoadManager;

public class GamePanel extends JPanel implements Runnable {
    // SCREEN SETTINGS
    final int originalTileSize = 16; // 16x16 tile
    final int scale = 3;
    public final int tileSize = originalTileSize * scale; // 48x48 tile
    public final int maxScreenCol = 20; // Left to right
    public final int maxScreenRow = 12; // Top to bottom
    public final int screenWidth = tileSize * maxScreenCol; // 768 pixels
    public final int screenHeight = tileSize * maxScreenRow; // 576 pixels

    // WORLD SETTINGS
    public final int maxWorldCol = 50;
    public final int maxWorldRow = 50;
    public final int maxMap = 10;
    public int currentMap = 0;

    // FULL SCREEN
    int screenWidth2 = screenWidth;
    int screenHeight2 = screenHeight;
    BufferedImage tempScreen;
    Graphics2D g2;
    public boolean fullScreenOn = false;

    // FPS
    int FPS = 60;

    // SYSTEM
    public TileManager tileM = new TileManager(this);
    public KeyHandler keyH = new KeyHandler(this);
    Sound music = new Sound();
    Sound se = new Sound();
    public CollisionChecker cChecker = new CollisionChecker(this);
    public AssetSetter aSetter = new AssetSetter(this);
    public UI ui = new UI(this);
    public EventHandler eHandler = new EventHandler(this);
    Config config = new Config(this);
    public PathFinder pFinder = new PathFinder(this);
    Thread gameThread;

    // ENTITY AND OBJECT
    public Player player = new Player(this, keyH);
    public Entity obj[][] = new Entity[maxMap][20];
    public Entity npc[][] = new Entity[maxMap][10];
    public Entity monster[][] = new Entity[maxMap][20];
    public InteractiveTile iTile[][] = new InteractiveTile[maxMap][50];
    public Entity projectile[][] = new Entity[maxMap][20];
    // public ArrayList<Entity> projectileList = new ArrayList<>();
    public ArrayList<Entity> particleList = new ArrayList<>();
    private BufferedImage lightingFilter;
    private BufferedImage fogTexture;
    private int fogOffsetX;
    private int fogOffsetY;
    private boolean lastIsNight;
    private final Random rng = new Random();

    // DREAMHEX SYSTEMS
    public TimeManager timeManager;
    public Shop shop;
    public CraftingManager craftingManager;
    public SaveLoadManager saveLoadManager;
    
    // GAME STATE
    public int gameState;
    public final int titleState = 0;
    public final int playState = 1;
    public final int pauseState = 2;
    public final int dialogueState = 3;
    public final int characterState = 4;
    public final int optionState = 5;
    public final int gameOverState = 6;
    public final int transitionState = 7;
    public final int tradeState = 8;
    public final int craftingState = 9;
    public final int shopState = 10;

    public GamePanel() {
        // Size of panel
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));

        // Background Color to black
        this.setBackground(Color.black);

        // Add rendering performance
        this.setDoubleBuffered(true);

        // Add keyboard recognition
        this.addKeyListener(keyH);

        // Make GamePanel focused to receive input
        this.setFocusable(true);
    }

    public void setupGame() {
        // Initialize DreamHex systems
        timeManager = new TimeManager(this);
        shop = new Shop();
        craftingManager = new CraftingManager(this);
        saveLoadManager = new SaveLoadManager(this);
        lastIsNight = timeManager.isNight;

        rebuildWorld("SETUP");
        applySpawnPositionForTime();
        
        gameState = titleState;

        tempScreen = new BufferedImage(screenWidth, screenHeight, BufferedImage.TYPE_INT_ARGB);
        g2 = (Graphics2D) tempScreen.getGraphics();

        if (fullScreenOn == true) {
            setFullScreen();
        }
    }

    public void retry() {
        player.setDefaultPositions();
        player.restoreLifeAndMana();
        rebuildWorld("RETRY");
    }

    public void restart() {
        player.setDefaultValues();
        player.setDefaultPositions();
        player.restoreLifeAndMana();
        player.setItems();
        if (timeManager != null) {
            timeManager.forceTimeState(true);
            timeManager.dayCounter = 1;
        }
        rebuildWorld("RESTART");
        applySpawnPositionForTime();
    }

    public void setFullScreen() {
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice gd = ge.getDefaultScreenDevice();
        gd.setFullScreenWindow(Main.window);

        screenWidth2 = Main.window.getWidth();
        screenHeight2 = Main.window.getHeight();
    }

    public void startGameThread() {
        gameThread = new Thread(this);
        gameThread.start();
    }

    @Override
    public void run() {

        double drawInterval = 1_000_000_000 / FPS;
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;
        long timer = 0;
        int drawCount = 0;

        while (gameThread != null) {

            currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;
            timer += (currentTime - lastTime);
            lastTime = currentTime;

            if (delta >= 1) {
                // 1. UPDATE: update the information such as character position
                update();

                // 2. DRAW: draw the screen with updated information
                drawToTempScreen();
                drawToScreen();

                delta--;
                drawCount++;
            }

            if (timer >= 1_000_000_000) {
                drawCount = 0;
                timer = 0;
            }
        }
    }

    public void update() {
        if (gameState == playState) {
            // Update time manager
            timeManager.update();
            updateMusicForTime();
            
            // PLAYER
            player.update();

            // NPC
            for (int i = 0; i < npc[currentMap].length; i++) {
                if (npc[currentMap][i] != null) {
                    npc[currentMap][i].update();
                }
            }

            // MONSTER
            for (int i = 0; i < monster[currentMap].length; i++) {
                if (monster[currentMap][i] != null) {
                    monster[currentMap][i].update();
                }
            }

            // INTERACTIVE TILE
            for (int i = 0; i < iTile[currentMap].length; i++) {
                if (iTile[currentMap][i] != null) {
                    iTile[currentMap][i].update();
                }
            }
            
            for (int i = 0; i < particleList.size(); i++) {
                Entity p = particleList.get(i);
                if (p == null) {
                    particleList.remove(i);
                    i--;
                    continue;
                }
                p.update();
                if (!p.alive) {
                    particleList.remove(i);
                    i--;
                }
            }
        }

        if (gameState == pauseState) {
        }
    }

    public void drawToTempScreen() {
        // TITLE SCREEN
        if (gameState == titleState) {
            ui.draw(g2);
        }
        // OTHERS
        else {
            // TILE
            tileM.draw(g2);

            // INTERACTIVE TILE
            for (int i = 0; i < iTile[currentMap].length; i++) {
                if (iTile[currentMap][i] != null) {
                    iTile[currentMap][i].draw(g2);
                }
            }

            ArrayList<Entity> objectList = new ArrayList<>();
            for (int i = 0; i < obj[currentMap].length; i++) {
                if (obj[currentMap][i] != null) {
                    objectList.add(obj[currentMap][i]);
                }
            }
            Collections.sort(objectList, new Comparator<Entity>() {
                @Override
                public int compare(Entity e1, Entity e2) {
                    return Integer.compare(e1.worldY, e2.worldY);
                }
            });
            for (int i = 0; i < objectList.size(); i++) {
                objectList.get(i).draw(g2);
            }

            ArrayList<Entity> characterList = new ArrayList<>();
            characterList.add(player);
            for (int i = 0; i < npc[currentMap].length; i++) {
                if (npc[currentMap][i] != null) {
                    characterList.add(npc[currentMap][i]);
                }
            }
            for (int i = 0; i < monster[currentMap].length; i++) {
                if (monster[currentMap][i] != null) {
                    characterList.add(monster[currentMap][i]);
                }
            }
            for (int i = 0; i < particleList.size(); i++) {
                Entity p = particleList.get(i);
                if (p != null) {
                    characterList.add(p);
                }
            }
            Collections.sort(characterList, new Comparator<Entity>() {
                @Override
                public int compare(Entity e1, Entity e2) {
                    return Integer.compare(e1.worldY, e2.worldY);
                }
            });
            for (int i = 0; i < characterList.size(); i++) {
                characterList.get(i).draw(g2);
            }

            drawAtmosphere(g2);

            // UI
            ui.draw(g2);
        }
    }

    public void drawToScreen() {
        Graphics g = getGraphics();
        g.drawImage(tempScreen, 0, 0, screenWidth2, screenHeight2, null);
        g.dispose();
    }

    public void playMusic(int i) {
        music.setFile(i);
        music.play();
        music.loop();
    }

    public void stopMusic() {
        music.stop();
    }

    public void playSE(int i) {
        se.setFile(i);
        se.play();
    }
    
    public void spawnPickupSparkle(int worldX, int worldY, Color color) {
        Entity anchor = new Entity(this);
        anchor.worldX = worldX;
        anchor.worldY = worldY;
        
        int count = 10;
        for (int i = 0; i < count; i++) {
            int xd = rng.nextInt(5) - 2;
            int yd = rng.nextInt(5) - 2;
            int size = 2 + rng.nextInt(3);
            int maxLife = 18 + rng.nextInt(14);
            Particle p = new Particle(this, anchor, color, size, 1, maxLife, xd, yd);
            particleList.add(p);
        }
    }
    
    private void updateMusicForTime() {
        if (timeManager == null) return;
        if (timeManager.isNight != lastIsNight) {
            lastIsNight = timeManager.isNight;
            stopMusic();
            playMusic(lastIsNight ? 14 : 15);
        }
    }
    
    private void ensureAtmosphereAssets() {
        if (lightingFilter == null || lightingFilter.getWidth() != screenWidth || lightingFilter.getHeight() != screenHeight) {
            lightingFilter = new BufferedImage(screenWidth, screenHeight, BufferedImage.TYPE_INT_ARGB);
        }
        if (fogTexture == null) {
            int baseSize = 32;
            BufferedImage base = new BufferedImage(baseSize, baseSize, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < baseSize; y++) {
                for (int x = 0; x < baseSize; x++) {
                    int a = 10 + rng.nextInt(70);
                    int v = 190 + rng.nextInt(40);
                    int rgb = (a << 24) | (v << 16) | (v << 8) | v;
                    base.setRGB(x, y, rgb);
                }
            }
            fogTexture = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB);
            Graphics2D fg = fogTexture.createGraphics();
            fg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            fg.drawImage(base, 0, 0, 256, 256, null);
            fg.dispose();
        }
    }
    
    private void drawAtmosphere(Graphics2D g2) {
        if (timeManager == null) return;
        float night = timeManager.getNightBlend();
        if (night <= 0.001f) return;
        
        ensureAtmosphereAssets();
        
        Graphics2D lg = lightingFilter.createGraphics();
        lg.setComposite(AlphaComposite.Clear);
        lg.fillRect(0, 0, screenWidth, screenHeight);
        lg.setComposite(AlphaComposite.SrcOver);
        lg.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        lg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        lg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        
        int baseAlpha = (int) (200 * night);
        lg.setColor(new Color(10, 0, 25, baseAlpha));
        lg.fillRect(0, 0, screenWidth, screenHeight);
        
        int cx = player.screenX + tileSize / 2;
        int cy = player.screenY + tileSize / 2;
        float radius = tileSize * (4.5f + (0.8f * (float) Math.sin(System.currentTimeMillis() / 220.0)));
        
        Composite before = lg.getComposite();
        lg.setComposite(AlphaComposite.DstOut);
        float[] dist = new float[] { 0f, 1f };
        Color[] cols = new Color[] { new Color(0, 0, 0, 255), new Color(0, 0, 0, 0) };
        RadialGradientPaint paint = new RadialGradientPaint(new Point2D.Float(cx, cy), radius, dist, cols);
        lg.setPaint(paint);
        lg.fillOval((int) (cx - radius), (int) (cy - radius), (int) (radius * 2), (int) (radius * 2));
        lg.setComposite(before);
        lg.dispose();
        
        g2.drawImage(lightingFilter, 0, 0, null);
        
        fogOffsetX = (fogOffsetX + 1) % fogTexture.getWidth();
        fogOffsetY = (fogOffsetY + 1) % fogTexture.getHeight();
        float fogAlpha = 0.05f + (0.08f * night);
        Composite c0 = g2.getComposite();
        g2.setComposite(AlphaComposite.SrcOver.derive(fogAlpha));
        for (int y = -fogTexture.getHeight(); y < screenHeight + fogTexture.getHeight(); y += fogTexture.getHeight()) {
            for (int x = -fogTexture.getWidth(); x < screenWidth + fogTexture.getWidth(); x += fogTexture.getWidth()) {
                g2.drawImage(fogTexture, x - fogOffsetX, y - fogOffsetY, null);
            }
        }
        g2.setComposite(c0);
        
        drawFireflies(g2, night);
    }
    
    private void drawFireflies(Graphics2D g2, float night) {
        if (night < 0.35f) return;
        Composite c0 = g2.getComposite();
        g2.setComposite(AlphaComposite.SrcOver.derive(0.25f * night));
        long t = System.currentTimeMillis();
        int count = 10;
        for (int i = 0; i < count; i++) {
            int sx = (int) ((Math.sin((t / 600.0) + i * 1.7) * 0.5 + 0.5) * screenWidth);
            int sy = (int) ((Math.cos((t / 780.0) + i * 2.1) * 0.5 + 0.5) * screenHeight);
            int r = 2 + (i % 2);
            g2.setColor(new Color(200, 170, 255, 180));
            g2.fillOval(sx, sy, r, r);
        }
        g2.setComposite(c0);
    }

    public void rebuildWorld(String reason) {
        clearWorldState();
        aSetter.setInteractiveTile();
        aSetter.setObject();
        aSetter.setNPC();
        aSetter.setMonster();
        printWorldSummary(reason);
    }

    public void fullResetAfterLoad() {
        rebuildWorld("LOAD");
        if (timeManager != null && timeManager.isNight) {
            currentMap = 0;
            player.worldX = tileSize * 10;
            player.worldY = tileSize * 39;
        } else {
            currentMap = 1;
            player.worldX = tileSize * 12;
            player.worldY = tileSize * 13;
        }
        gameState = playState;
    }

    private void applySpawnPositionForTime() {
        if (timeManager != null && timeManager.isNight) {
            currentMap = 0;
            player.worldX = tileSize * 10;
            player.worldY = tileSize * 39;
            player.direction = "down";
        } else {
            currentMap = 1;
            player.worldX = tileSize * 12;
            player.worldY = tileSize * 13;
            player.direction = "down";
        }
    }

    private void clearWorldState() {
        for (int map = 0; map < maxMap; map++) {
            for (int i = 0; i < obj[map].length; i++) obj[map][i] = null;
            for (int i = 0; i < npc[map].length; i++) npc[map][i] = null;
            for (int i = 0; i < monster[map].length; i++) monster[map][i] = null;
            for (int i = 0; i < iTile[map].length; i++) iTile[map][i] = null;
            for (int i = 0; i < projectile[map].length; i++) projectile[map][i] = null;
        }
        particleList.clear();
    }

    private void printWorldSummary(String reason) {
        int obj0 = countNonNull(obj[0]);
        int obj1 = countNonNull(obj[1]);
        int npc0 = countNonNull(npc[0]);
        int npc1 = countNonNull(npc[1]);
        int mon0 = countNonNull(monster[0]);
        int mon1 = countNonNull(monster[1]);
        int it0 = countNonNull(iTile[0]);
        int it1 = countNonNull(iTile[1]);

        boolean tilesOk = tileM != null && tileM.mapTileNum != null
                && tileM.mapTileNum.length > 1
                && tileM.mapTileNum[0] != null
                && tileM.mapTileNum[1] != null;

        System.out.println(
                "DEBUG: WORLD SUMMARY [" + reason + "]"
                        + " | currentMap=" + currentMap
                        + " | isNight=" + (timeManager != null && timeManager.isNight)
                        + " | obj0=" + obj0 + " obj1=" + obj1
                        + " | npc0=" + npc0 + " npc1=" + npc1
                        + " | mon0=" + mon0 + " mon1=" + mon1
                        + " | iTile0=" + it0 + " iTile1=" + it1
                        + " | tilesOk=" + tilesOk
        );
    }

    private int countNonNull(Entity[] arr) {
        int c = 0;
        for (Entity e : arr) if (e != null) c++;
        return c;
    }

    private int countNonNull(InteractiveTile[] arr) {
        int c = 0;
        for (InteractiveTile e : arr) if (e != null) c++;
        return c;
    }
}
