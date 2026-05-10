-- ============================================
-- DREAMHEX DATABASE SETUP (PHASE 1)
-- SQL Server
-- ============================================

-- Create Database
IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = 'DreamHexDB')
BEGIN
CREATE DATABASE DreamHexDB;
PRINT 'DreamHexDB created!';
END
GO

USE DreamHexDB;
GO

-- ============================================
-- PLAYER TABLE
-- ============================================

IF OBJECT_ID('Player', 'U') IS NULL
BEGIN
CREATE TABLE Player (
id INT PRIMARY KEY IDENTITY(1,1),
name NVARCHAR(50) NOT NULL,
gold FLOAT DEFAULT 0,
currentDay INT DEFAULT 1,
isNight BIT DEFAULT 1
);

```
PRINT 'Player table created!';
```

END
GO

-- ============================================
-- ITEM TABLE
-- ============================================

IF OBJECT_ID('Item', 'U') IS NULL
BEGIN
CREATE TABLE Item (
id INT PRIMARY KEY IDENTITY(1,1),
name NVARCHAR(100) NOT NULL,
type NVARCHAR(50) NOT NULL,
description NVARCHAR(255),
sellPrice FLOAT DEFAULT 0
);

```
PRINT 'Item table created!';
```

END
GO

-- ============================================
-- INVENTORY TABLE
-- ============================================

IF OBJECT_ID('Inventory', 'U') IS NULL
BEGIN
CREATE TABLE Inventory (
id INT PRIMARY KEY IDENTITY(1,1),

```
    playerId INT NOT NULL,
    itemId INT NOT NULL,

    quantity INT DEFAULT 1,

    FOREIGN KEY (playerId) REFERENCES Player(id),
    FOREIGN KEY (itemId) REFERENCES Item(id)
);

PRINT 'Inventory table created!';
```

END
GO

-- ============================================
-- RECIPE TABLE
-- ============================================

IF OBJECT_ID('Recipe', 'U') IS NULL
BEGIN
CREATE TABLE Recipe (
id INT PRIMARY KEY IDENTITY(1,1),

```
    name NVARCHAR(100) NOT NULL,

    resultItemId INT NOT NULL,

    FOREIGN KEY (resultItemId) REFERENCES Item(id)
);

PRINT 'Recipe table created!';
```

END
GO

-- ============================================
-- RECIPE INGREDIENT TABLE
-- ============================================

IF OBJECT_ID('RecipeIngredient', 'U') IS NULL
BEGIN
CREATE TABLE RecipeIngredient (
id INT PRIMARY KEY IDENTITY(1,1),

```
    recipeId INT NOT NULL,
    itemId INT NOT NULL,

    quantity INT DEFAULT 1,

    FOREIGN KEY (recipeId) REFERENCES Recipe(id),
    FOREIGN KEY (itemId) REFERENCES Item(id)
);

PRINT 'RecipeIngredient table created!';
```

END
GO

PRINT 'DreamHex Database Setup Complete!';
