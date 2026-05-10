package dreamhex;

import java.io.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import main.GamePanel;

public class SaveLoadManager {
    
    GamePanel gp;
    Connection connection;
    private boolean useSQLServer = false;
    
    // Local save file
    private static final String SAVE_FILE = "dreamhex_save.properties";
    
    public SaveLoadManager(GamePanel gp) {
        this.gp = gp;
        connectToDatabase();
        if (connection != null) {
            createTables();
        } else {
            useSQLServer = false;
            System.out.println("Using local file save system instead of SQL Server.");
        }
    }
    
    private void connectToDatabase() {
        connection = DatabaseConnection.getConnection();
        useSQLServer = connection != null;
        if (useSQLServer) {
            System.out.println("Connecté à SQL Server avec succès !");
        } else {
            System.out.println("Using local file save system instead of SQL Server.");
        }
    }
    
    private void createTables() {
        if (connection == null) return;
        
        try {
            Statement statement = connection.createStatement();
            
            // Table Player
            String createPlayerTable = """
                IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[Player]') AND type in (N'U'))
                CREATE TABLE Player (
                    id INT PRIMARY KEY IDENTITY(1,1),
                    name NVARCHAR(50),
                    coin INT,
                    day INT,
                    isNight BIT
                )
                """;
            
            // Table Inventory
            String createInventoryTable = """
                IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[Inventory]') AND type in (N'U'))
                CREATE TABLE Inventory (
                    id INT PRIMARY KEY IDENTITY(1,1),
                    playerId INT FOREIGN KEY REFERENCES Player(id),
                    itemName NVARCHAR(100),
                    itemType NVARCHAR(50),
                    quantity INT
                )
                """;
            
            statement.execute(createPlayerTable);
            statement.execute(createInventoryTable);
            
            System.out.println("Tables créées ou déjà existantes !");
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la création des tables !");
            e.printStackTrace();
        }
    }
    
    public void saveGame() {
        if (useSQLServer && connection != null) {
            saveGameSQL();
        } else {
            saveGameLocal();
        }
    }
    
    private void saveGameSQL() {
        try {
            // Désactiver l'auto-commit pour transaction
            connection.setAutoCommit(false);
            
            // 1. Sauvegarder le joueur
            String insertPlayer = "INSERT INTO Player (name, coin, day, isNight) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmtPlayer = connection.prepareStatement(insertPlayer, Statement.RETURN_GENERATED_KEYS);
            pstmtPlayer.setString(1, "Sorcière");
            pstmtPlayer.setInt(2, gp.player.coin);
            pstmtPlayer.setInt(3, gp.timeManager.getDay());
            pstmtPlayer.setBoolean(4, gp.timeManager.isNight);
            pstmtPlayer.executeUpdate();
            
            // Récupérer l'ID du joueur
            ResultSet rs = pstmtPlayer.getGeneratedKeys();
            int playerId = 0;
            if (rs.next()) {
                playerId = rs.getInt(1);
            }
            
            // 2. Sauvegarder l'inventaire
            String insertItem = "INSERT INTO Inventory (playerId, itemName, itemType, quantity) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmtItem = connection.prepareStatement(insertItem);
            
            for (int i = 0; i < gp.player.inventory.size(); i++) {
                entity.Entity item = gp.player.inventory.get(i);
                pstmtItem.setInt(1, playerId);
                pstmtItem.setString(2, item.name);
                pstmtItem.setString(3, item.type == 6 ? "Potion" : "Ingredient");
                pstmtItem.setInt(4, 1);
                pstmtItem.addBatch();
            }
            
            pstmtItem.executeBatch();
            
            // Valider la transaction
            connection.commit();
            System.out.println("Jeu sauvegardé dans SQL Server !");
            gp.ui.addMessage("Jeu sauvegardé !");
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la sauvegarde SQL !");
            e.printStackTrace();
            try {
                connection.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    private void saveGameLocal() {
        try {
            Properties props = new Properties();
            
            // Save player data
            props.setProperty("player.coin", String.valueOf(gp.player.coin));
            props.setProperty("time.day", String.valueOf(gp.timeManager.getDay()));
            props.setProperty("time.isNight", String.valueOf(gp.timeManager.isNight));
            
            // Save inventory
            props.setProperty("inventory.size", String.valueOf(gp.player.inventory.size()));
            for (int i = 0; i < gp.player.inventory.size(); i++) {
                entity.Entity item = gp.player.inventory.get(i);
                props.setProperty("inventory." + i + ".name", item.name);
                props.setProperty("inventory." + i + ".type", item.type == 6 ? "Potion" : "Ingredient");
            }
            
            // Write to file
            try (FileOutputStream fos = new FileOutputStream(SAVE_FILE)) {
                props.store(fos, "DreamHex Game Save");
            }
            
            System.out.println("Jeu sauvegardé localement !");
            gp.ui.addMessage("Jeu sauvegardé !");
            
        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde locale !");
            e.printStackTrace();
        }
    }
    
    public void loadGame() {
        if (useSQLServer && connection != null) {
            loadGameSQL();
        } else {
            loadGameLocal();
        }
    }
    
    private void loadGameSQL() {
        try {
            // Récupérer le dernier joueur sauvegardé
            String selectPlayer = "SELECT TOP 1 * FROM Player ORDER BY id DESC";
            Statement stmt = connection.createStatement();
            ResultSet rsPlayer = stmt.executeQuery(selectPlayer);
            
            if (rsPlayer.next()) {
                int playerId = rsPlayer.getInt("id");
                gp.player.coin = rsPlayer.getInt("coin");
                gp.timeManager.dayCounter = rsPlayer.getInt("day");
                gp.timeManager.isNight = rsPlayer.getBoolean("isNight");
                
                // Vider l'inventaire actuel
                gp.player.inventory.clear();
                
                // Récupérer l'inventaire
                String selectInventory = "SELECT * FROM Inventory WHERE playerId = ?";
                PreparedStatement pstmtInventory = connection.prepareStatement(selectInventory);
                pstmtInventory.setInt(1, playerId);
                ResultSet rsInventory = pstmtInventory.executeQuery();
                
                while (rsInventory.next()) {
                    String itemName = rsInventory.getString("itemName");
                    String itemType = rsInventory.getString("itemType");
                    
                    // Ajouter l'objet à l'inventaire selon le nom
                    addItemToInventory(itemName, itemType);
                }
                
                System.out.println("Jeu chargé depuis SQL Server !");
                gp.ui.addMessage("Jeu chargé !");
            } else {
                gp.ui.addMessage("Aucune sauvegarde trouvée !");
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur lors du chargement SQL !");
            e.printStackTrace();
        }
    }
    
    private void loadGameLocal() {
        try {
            File saveFile = new File(SAVE_FILE);
            if (!saveFile.exists()) {
                gp.ui.addMessage("Aucune sauvegarde trouvée !");
                return;
            }
            
            Properties props = new Properties();
            try (FileInputStream fis = new FileInputStream(SAVE_FILE)) {
                props.load(fis);
            }
            
            // Load player data
            gp.player.coin = Integer.parseInt(props.getProperty("player.coin", "0"));
            gp.timeManager.dayCounter = Integer.parseInt(props.getProperty("time.day", "1"));
            gp.timeManager.isNight = Boolean.parseBoolean(props.getProperty("time.isNight", "false"));
            
            // Load inventory
            gp.player.inventory.clear();
            int inventorySize = Integer.parseInt(props.getProperty("inventory.size", "0"));
            for (int i = 0; i < inventorySize; i++) {
                String itemName = props.getProperty("inventory." + i + ".name");
                String itemType = props.getProperty("inventory." + i + ".type");
                addItemToInventory(itemName, itemType);
            }
            
            System.out.println("Jeu chargé localement !");
            gp.ui.addMessage("Jeu chargé !");
            
        } catch (IOException e) {
            System.err.println("Erreur lors du chargement local !");
            e.printStackTrace();
        }
    }
    
    private void addItemToInventory(String itemName, String itemType) {
        if (itemType.equals("Potion")) {
            if (itemName.equals("Potion de Santé")) {
                gp.player.inventory.add(new object.OBJ_HealthPotion(gp));
            } else if (itemName.equals("Potion de Mana")) {
                gp.player.inventory.add(new object.OBJ_ManaPotion(gp));
            }
        } else if (itemType.equals("Ingredient")) {
            if (itemName.equals("Fleur de Lune")) {
                gp.player.inventory.add(new object.OBJ_Moonflower(gp));
            } else if (itemName.equals("Poussière d'Étoile")) {
                gp.player.inventory.add(new object.OBJ_StarDust(gp));
            }
        }
    }
    
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Connexion SQL Server fermée !");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
