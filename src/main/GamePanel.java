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
    public boolean debugMode = false;

    // ENTITY AND OBJECT
    public Player player = new Player(this, keyH);
    public Entity obj[][] = new Entity[maxMap][20];
    public Entity npc[][] = new Entity[maxMap][10];
    public Entity monster[][] = new Entity[maxMap][20];
    public InteractiveTile iTile[][] = new InteractiveTile[maxMap][50];
    public Entity projectile[][] = new Entity[maxMap][20];
    // public ArrayList<Entity> projectileList = new ArrayList<>();
    public ArrayList<Entity> particleList = new ArrayList<>();
    ArrayList<Entity> entityList = new ArrayList<>();
    private BufferedImage lightingFilter;
    private BufferedImage fogTexture;
    private int fogOffsetX;
    private int fogOffsetY;
    private boolean lastIsNight;
    private final Random rng = new Random();

    // DREAMHEX SYSTEMS
    public TimeManager timeManager;
    public WorldManager worldManager;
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
        aSetter.setObject();
        aSetter.setNPC();
        aSetter.setMonster();
        aSetter.setInteractiveTile();
        
        // Initialize DreamHex systems
        timeManager = new TimeManager(this);
        worldManager = new WorldManager(this);
        shop = new Shop();
        craftingManager = new CraftingManager(this);
        saveLoadManager = new SaveLoadManager(this);
        lastIsNight = timeManager.isNight;
        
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
        aSetter.setNPC();
        aSetter.setMonster();
    }

    public void restart() {
        player.setDefaultValues();
        player.setDefaultPositions();
        player.restoreLifeAndMana();
        player.setItems();
        aSetter.setObject();
        aSetter.setNPC();
        aSetter.setMonster();
        aSetter.setInteractiveTile();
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
        if (rng.nextInt(200) == 0) System.out.println("GAME LOOP ACTIVE - Map: " + currentMap + " State: " + gameState + " Time: " + timeManager.timeCounter);
        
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
            int monsterCount = 0;
            for (int i = 0; i < monster[currentMap].length; i++) {
                if (monster[currentMap][i] != null) {
                    monsterCount++;
                    if (monster[currentMap][i].alive && !monster[currentMap][i].dying) {
                        monster[currentMap][i].update();
                    }
                    if (!monster[currentMap][i].alive) {
                        monster[currentMap][i] = null;
                    }
                }
            }
            if (debugMode && rng.nextInt(300) == 0) {
                System.out.println("DEBUG: Map " + currentMap + " has " + monsterCount + " monsters in update loop.");
            }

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

            // ADD ENTITIES TO THE LIST
            entityList.add(player);

            for (int i = 0; i < npc[currentMap].length; i++) {
                if (npc[currentMap][i] != null) {
                    entityList.add(npc[currentMap][i]);
                }
            }

            for (int i = 0; i < monster[currentMap].length; i++) {
                if (monster[currentMap][i] != null) {
                    entityList.add(monster[currentMap][i]);
                    if (debugMode && rng.nextInt(600) == 0) {
                        System.out.println("DEBUG: Adding monster " + monster[currentMap][i].name + " to entityList for drawing.");
                    }
                }
            }

            for (int i = 0; i < obj[currentMap].length; i++) {
                if (obj[currentMap][i] != null) {
                    entityList.add(obj[currentMap][i]);
                }
            }
            
            for (int i = 0; i < particleList.size(); i++) {
                Entity p = particleList.get(i);
                if (p != null) {
                    entityList.add(p);
                }
            }

            // SORT
            Collections.sort(entityList, new Comparator<Entity>() {

                @Override
                public int compare(Entity e1, Entity e2) {
                    int result = Integer.compare(e1.worldY, e2.worldY);
                    return result;
                }

            });

            // DRAW ENTITIES
            for (int i = 0; i < entityList.size(); i++) {
                entityList.get(i).draw(g2);
            }

            // EMPTY ENTITIES
            entityList.clear();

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
        
        // Update fog offset
        fogOffsetX += 1;
        fogOffsetY += 1;
        if (fogOffsetX > 256) fogOffsetX = 0;
        if (fogOffsetY > 256) fogOffsetY = 0;
        
        if (night <= 0.001f) return;
        
        ensureAtmosphereAssets();
        
        Graphics2D lg = lightingFilter.createGraphics();
        lg.setComposite(AlphaComposite.Clear);
        lg.fillRect(0, 0, screenWidth, screenHeight);
        lg.setComposite(AlphaComposite.SrcOver);
        
        // Ambient color (deep blue/purple)
        int baseAlpha = (int) (180 * night);
        lg.setColor(new Color(10, 5, 35, baseAlpha));
        lg.fillRect(0, 0, screenWidth, screenHeight);
        
        // Player light source
        int cx = player.screenX + tileSize / 2;
        int cy = player.screenY + tileSize / 2;
        int radius = (int) (tileSize * (3.5 + 0.2 * Math.sin(System.currentTimeMillis() / 400.0)));
        
        RadialGradientPaint rgp = new RadialGradientPaint(
            new Point2D.Float(cx, cy),
            radius,
            new float[]{0f, 1f},
            new Color[]{new Color(0, 0, 0, 0), new Color(10, 5, 35, baseAlpha)}
        );
        lg.setPaint(rgp);
        lg.setComposite(AlphaComposite.DstIn);
        lg.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);
        lg.dispose();
        
        g2.drawImage(lightingFilter, 0, 0, null);
        
        // Draw Fog
        if (night > 0.3f) {
            float fogAlpha = (night - 0.3f) * 0.3f;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fogAlpha));
            for (int y = -256; y < screenHeight + 256; y += 256) {
                for (int x = -256; x < screenWidth + 256; x += 256) {
                    g2.drawImage(fogTexture, x + (fogOffsetX % 256), y + (fogOffsetY % 256), null);
                }
            }
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
        }
        
        // Draw Fireflies
        if (night > 0.4f) {
            drawFireflies(g2, night);
        }
    }
    
    private void drawFireflies(Graphics2D g2, float night) {
        Composite c0 = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.6f * night));
        long t = System.currentTimeMillis();
        int count = 15;
        for (int i = 0; i < count; i++) {
            int sx = (int) ((Math.sin((t / 1000.0) + i * 1.7) * 0.6 + 0.5) * screenWidth);
            int sy = (int) ((Math.cos((t / 1200.0) + i * 2.1) * 0.6 + 0.5) * screenHeight);
            int r = 2 + (i % 3);
            
            // Pulsing effect
            float pulse = (float) (Math.sin((t / 500.0) + i) * 0.5 + 0.5);
            g2.setColor(new Color(200, 255, 150, (int) (100 + 155 * pulse)));
            g2.fillOval(sx, sy, r, r);
        }
        g2.setComposite(c0);
    }
}
