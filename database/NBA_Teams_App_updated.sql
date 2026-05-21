-- Полная пересборка демонстрационной базы NBA_Teams_App:
-- создает схему, наполняет справочники/матчи/статистику и добавляет представления для JavaFX-приложения.
USE master;
GO

IF EXISTS (SELECT name FROM sys.databases WHERE name = N'NBA_Teams_App')
BEGIN
    ALTER DATABASE NBA_Teams_App SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE NBA_Teams_App;
END
GO

CREATE DATABASE NBA_Teams_App;
GO

USE NBA_Teams_App;
GO

-- Main tables: Competition/Teams/Players/Game/PlayerStats/Awards являются основной нормализованной схемой.
CREATE TABLE Competition (
    id_competition INT NOT NULL PRIMARY KEY,
    namec VARCHAR(50) NOT NULL
);

CREATE TABLE Teams (
    team_id INT PRIMARY KEY,
    team_name VARCHAR(50) NOT NULL,
    city VARCHAR(50),
    arena VARCHAR(50)
);

CREATE TABLE Players (
    player_id INT PRIMARY KEY,
    name_players VARCHAR(50) NOT NULL,
    age INT,
    position VARCHAR(20),
    team_id INT,

    CONSTRAINT FK_Players_Teams
        FOREIGN KEY (team_id) REFERENCES Teams(team_id),

    CONSTRAINT CK_Players_Age
        CHECK (age IS NULL OR age > 0)
);

CREATE TABLE Game (
    id_game INT PRIMARY KEY IDENTITY(1,1),
    team1_id INT,
    team2_id INT,
    id_competition INT NOT NULL,
    game_date DATE NOT NULL,
    game_time TIME NOT NULL,
    court VARCHAR(100) NOT NULL,
    home_score INT NULL,
    away_score INT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
    season VARCHAR(20) NOT NULL DEFAULT '2025-2026',

    CONSTRAINT FK_Game_Team1
        FOREIGN KEY (team1_id) REFERENCES Teams(team_id),

    CONSTRAINT FK_Game_Team2
        FOREIGN KEY (team2_id) REFERENCES Teams(team_id),

    CONSTRAINT FK_Game_Competition
        FOREIGN KEY (id_competition) REFERENCES Competition(id_competition),

    CONSTRAINT CK_Game_DifferentTeams
        CHECK (team1_id IS NULL OR team2_id IS NULL OR team1_id <> team2_id),

    CONSTRAINT CK_Game_Status
        CHECK (status IN ('SCHEDULED', 'FINISHED', 'CANCELLED')),

    CONSTRAINT CK_Game_Scores_NotNegative
        CHECK (
            (home_score IS NULL OR home_score >= 0)
            AND (away_score IS NULL OR away_score >= 0)
        ),

    CONSTRAINT CK_Game_FinishedScores
        CHECK (
            (status = 'FINISHED' AND home_score IS NOT NULL AND away_score IS NOT NULL)
            OR
            (status IN ('SCHEDULED', 'CANCELLED') AND home_score IS NULL AND away_score IS NULL)
        )
);

CREATE TABLE PlayerStats (
    stat_id INT PRIMARY KEY IDENTITY(1,1),
    id_game INT,
    player_id INT,
    points INT DEFAULT 0,
    rebounds INT DEFAULT 0,
    assists INT DEFAULT 0,
    minutes_played INT DEFAULT 0,

    CONSTRAINT FK_PlayerStats_Game
        FOREIGN KEY (id_game) REFERENCES Game(id_game),

    CONSTRAINT FK_PlayerStats_Player
        FOREIGN KEY (player_id) REFERENCES Players(player_id),

    CONSTRAINT CK_PlayerStats_Values
        CHECK (
            points >= 0
            AND rebounds >= 0
            AND assists >= 0
            AND minutes_played >= 0
        )
);

CREATE TABLE Awards (
    award_id INT PRIMARY KEY IDENTITY(1,1),
    award_name VARCHAR(100) NOT NULL,
    award_type VARCHAR(20) NOT NULL,
    season VARCHAR(20) NOT NULL,
    player_id INT NULL,
    team_id INT NULL,
    award_date DATE NULL,
    description VARCHAR(255) NULL,

    CONSTRAINT FK_Awards_Player
        FOREIGN KEY (player_id) REFERENCES Players(player_id),

    CONSTRAINT FK_Awards_Team
        FOREIGN KEY (team_id) REFERENCES Teams(team_id),

    CONSTRAINT CK_Awards_Type
        CHECK (award_type IN ('PLAYER', 'TEAM')),

    CONSTRAINT CK_Awards_Recipient
        CHECK (
            (award_type = 'PLAYER' AND player_id IS NOT NULL AND team_id IS NULL)
            OR
            (award_type = 'TEAM' AND team_id IS NOT NULL AND player_id IS NULL)
        )
);
GO

-- Competitions
INSERT INTO Competition VALUES
(2001, 'NBA Regular Season'),
(2002, 'NBA Playoffs'),
(2003, 'NBA Finals'),
(2004, 'NBA All-Star Game'),
(2005, 'NBA Play-In Tournament'),
(2006, 'NBA Summer League'),
(2007, 'NBA In-Season Tournament'),
(2008, 'NBA Draft'),
(2009, 'NBA Preseason'),
(2010, 'NBA Rising Stars Challenge');
GO

-- Teams
INSERT INTO Teams (team_id, team_name, city, arena) VALUES
(1, 'Lakers', 'Los Angeles', 'Crypto.com Arena'),
(2, 'Warriors', 'San Francisco', 'Chase Center'),
(3, 'Nets', 'Brooklyn', 'Barclays Center'),
(4, 'Bulls', 'Chicago', 'United Center'),
(5, 'Heat', 'Miami', 'Kaseya Center'),
(6, 'Celtics', 'Boston', 'TD Garden'),
(7, 'Suns', 'Phoenix', 'Footprint Center'),
(8, 'Mavericks', 'Dallas', 'American Airlines Center'),
(9, 'Nuggets', 'Denver', 'Ball Arena'),
(10, 'Clippers', 'Los Angeles', 'Intuit Dome'),
(11, 'Knicks', 'New York', 'Madison Square Garden'),
(12, 'Bucks', 'Milwaukee', 'Fiserv Forum'),
(13, '76ers', 'Philadelphia', 'Wells Fargo Center'),
(14, 'Spurs', 'San Antonio', 'AT&T Center'),
(15, 'Raptors', 'Toronto', 'Scotiabank Arena'),
(16, 'Hawks', 'Atlanta', 'State Farm Arena');
GO

-- Games. team1_id is home team, team2_id is away team.
INSERT INTO Game (
    team1_id,
    team2_id,
    id_competition,
    game_date,
    game_time,
    court,
    home_score,
    away_score,
    status,
    season
) VALUES
(1, 2, 2001, '2026-05-01', '18:00', 'Crypto.com Arena', 92, 86, 'FINISHED', '2025-2026'),
(6, 4, 2001, '2026-05-02', '19:00', 'TD Garden', 99, 79, 'FINISHED', '2025-2026'),
(3, 5, 2001, '2026-05-03', '20:00', 'Barclays Center', 80, 92, 'FINISHED', '2025-2026'),
(11, 12, 2001, '2026-05-04', '18:30', 'Madison Square Garden', 91, 110, 'FINISHED', '2025-2026'),
(7, 8, 2001, '2026-05-05', '21:00', 'Footprint Center', 103, 96, 'FINISHED', '2025-2026'),
(9, 10, 2001, '2026-05-06', '17:00', 'Ball Arena', 98, 89, 'FINISHED', '2025-2026'),
(13, 14, 2001, '2026-05-07', '19:30', 'Wells Fargo Center', 103, 78, 'FINISHED', '2025-2026'),
(15, 16, 2001, '2026-05-08', '20:15', 'Scotiabank Arena', 92, 93, 'FINISHED', '2025-2026'),
(1, 6, 2002, '2026-05-09', '18:45', 'Crypto.com Arena', 101, 104, 'FINISHED', '2025-2026'),
(2, 3, 2002, '2026-05-10', '16:00', 'Chase Center', 111, 99, 'FINISHED', '2025-2026'),
(4, 7, 2002, '2026-05-12', '19:00', 'United Center', NULL, NULL, 'SCHEDULED', '2025-2026'),
(8, 9, 2002, '2026-05-13', '20:30', 'American Airlines Center', NULL, NULL, 'SCHEDULED', '2025-2026'),
(10, 11, 2002, '2026-05-14', '18:30', 'Intuit Dome', NULL, NULL, 'SCHEDULED', '2025-2026'),
(12, 13, 2002, '2026-05-15', '21:00', 'Fiserv Forum', NULL, NULL, 'SCHEDULED', '2025-2026'),
(14, 15, 2005, '2026-05-16', '19:30', 'AT&T Center', NULL, NULL, 'SCHEDULED', '2025-2026'),
(16, 1, 2005, '2026-05-17', '20:00', 'State Farm Arena', NULL, NULL, 'SCHEDULED', '2025-2026');
GO

-- Additional finished games for richer dashboard and statistics data.
INSERT INTO Game (
    team1_id,
    team2_id,
    id_competition,
    game_date,
    game_time,
    court,
    home_score,
    away_score,
    status,
    season
) VALUES
(5, 1, 2001, '2026-04-01', '18:00', 'Kaseya Center', 104, 98, 'FINISHED', '2025-2026'),
(6, 2, 2001, '2026-04-01', '20:30', 'TD Garden', 118, 112, 'FINISHED', '2025-2026'),
(8, 7, 2001, '2026-04-02', '19:00', 'American Airlines Center', 121, 115, 'FINISHED', '2025-2026'),
(9, 12, 2001, '2026-04-02', '21:00', 'Ball Arena', 109, 101, 'FINISHED', '2025-2026'),
(10, 3, 2001, '2026-04-03', '18:30', 'Intuit Dome', 107, 96, 'FINISHED', '2025-2026'),
(11, 4, 2001, '2026-04-03', '20:00', 'Madison Square Garden', 113, 108, 'FINISHED', '2025-2026'),
(13, 14, 2001, '2026-04-04', '19:30', 'Wells Fargo Center', 116, 103, 'FINISHED', '2025-2026'),
(16, 15, 2001, '2026-04-04', '21:15', 'State Farm Arena', 99, 105, 'FINISHED', '2025-2026'),
(2, 8, 2001, '2026-04-05', '17:00', 'Chase Center', 124, 119, 'FINISHED', '2025-2026'),
(1, 6, 2001, '2026-04-05', '19:30', 'Crypto.com Arena', 110, 114, 'FINISHED', '2025-2026'),
(3, 11, 2001, '2026-04-06', '18:00', 'Barclays Center', 97, 102, 'FINISHED', '2025-2026'),
(4, 10, 2001, '2026-04-06', '20:30', 'United Center', 106, 111, 'FINISHED', '2025-2026'),
(7, 9, 2001, '2026-04-07', '19:00', 'Footprint Center', 108, 117, 'FINISHED', '2025-2026'),
(12, 13, 2001, '2026-04-07', '21:00', 'Fiserv Forum', 120, 109, 'FINISHED', '2025-2026'),
(14, 16, 2001, '2026-04-08', '18:30', 'AT&T Center', 95, 101, 'FINISHED', '2025-2026'),
(15, 5, 2001, '2026-04-08', '20:00', 'Scotiabank Arena', 112, 107, 'FINISHED', '2025-2026'),
(1, 9, 2002, '2026-04-10', '18:00', 'Crypto.com Arena', 103, 111, 'FINISHED', '2025-2026'),
(2, 12, 2002, '2026-04-10', '20:30', 'Chase Center', 119, 116, 'FINISHED', '2025-2026'),
(3, 6, 2002, '2026-04-11', '19:00', 'Barclays Center', 100, 122, 'FINISHED', '2025-2026'),
(4, 13, 2002, '2026-04-11', '21:00', 'United Center', 94, 105, 'FINISHED', '2025-2026'),
(5, 11, 2002, '2026-04-12', '18:30', 'Kaseya Center', 109, 106, 'FINISHED', '2025-2026'),
(7, 10, 2002, '2026-04-12', '20:00', 'Footprint Center', 115, 118, 'FINISHED', '2025-2026'),
(8, 14, 2002, '2026-04-13', '19:30', 'American Airlines Center', 126, 113, 'FINISHED', '2025-2026'),
(15, 16, 2002, '2026-04-13', '21:15', 'Scotiabank Arena', 104, 99, 'FINISHED', '2025-2026'),
(6, 12, 2002, '2026-04-15', '18:00', 'TD Garden', 117, 110, 'FINISHED', '2025-2026'),
(9, 8, 2002, '2026-04-15', '20:30', 'Ball Arena', 123, 120, 'FINISHED', '2025-2026'),
(11, 13, 2002, '2026-04-16', '19:00', 'Madison Square Garden', 112, 108, 'FINISHED', '2025-2026'),
(1, 5, 2002, '2026-04-16', '21:00', 'Crypto.com Arena', 101, 99, 'FINISHED', '2025-2026'),
(2, 10, 2002, '2026-04-18', '18:30', 'Chase Center', 116, 108, 'FINISHED', '2025-2026'),
(7, 3, 2002, '2026-04-18', '20:00', 'Footprint Center', 114, 103, 'FINISHED', '2025-2026'),
(14, 4, 2005, '2026-04-19', '19:30', 'AT&T Center', 102, 97, 'FINISHED', '2025-2026'),
(16, 15, 2005, '2026-04-19', '21:15', 'State Farm Arena', 108, 104, 'FINISHED', '2025-2026');
GO

-- Players
INSERT INTO Players (player_id, name_players, age, position, team_id) VALUES
(1, 'LeBron James', 39, 'SF', 1),
(2, 'Anthony Davis', 31, 'PF', 1),
(3, 'D Angelo Russell', 28, 'PG', 1),
(4, 'Austin Reaves', 26, 'SG', 1),
(5, 'Rui Hachimura', 26, 'PF', 1),
(6, 'Stephen Curry', 36, 'PG', 2),
(7, 'Klay Thompson', 34, 'SG', 2),
(8, 'Draymond Green', 34, 'PF', 2),
(9, 'Andrew Wiggins', 29, 'SF', 2),
(10, 'Chris Paul', 39, 'PG', 2),
(11, 'Mikal Bridges', 28, 'SF', 3),
(12, 'Cam Thomas', 23, 'SG', 3),
(13, 'Ben Simmons', 28, 'PG', 3),
(14, 'Nic Claxton', 25, 'C', 3),
(15, 'Dennis Schroder', 31, 'PG', 3),
(16, 'Zach LaVine', 29, 'SG', 4),
(17, 'DeMar DeRozan', 35, 'SF', 4),
(18, 'Nikola Vucevic', 34, 'C', 4),
(19, 'Lonzo Ball', 27, 'PG', 4),
(20, 'Alex Caruso', 30, 'SG', 4),
(21, 'Jimmy Butler', 35, 'SF', 5),
(22, 'Bam Adebayo', 27, 'C', 5),
(23, 'Tyler Herro', 24, 'SG', 5),
(24, 'Kyle Lowry', 38, 'PG', 5),
(25, 'Duncan Robinson', 30, 'SG', 5),
(26, 'Jayson Tatum', 27, 'SF', 6),
(27, 'Jaylen Brown', 28, 'SG', 6),
(28, 'Kristaps Porzingis', 29, 'C', 6),
(29, 'Jrue Holiday', 34, 'PG', 6),
(30, 'Derrick White', 30, 'SG', 6),
(31, 'Kevin Durant', 36, 'SF', 7),
(32, 'Devin Booker', 28, 'SG', 7),
(33, 'Bradley Beal', 31, 'SG', 7),
(34, 'Jusuf Nurkic', 30, 'C', 7),
(35, 'Grayson Allen', 29, 'SG', 7),
(36, 'Luka Doncic', 26, 'PG', 8),
(37, 'Kyrie Irving', 33, 'PG', 8),
(38, 'Tim Hardaway Jr', 32, 'SG', 8),
(39, 'Grant Williams', 26, 'PF', 8),
(40, 'Dereck Lively', 21, 'C', 8),
(41, 'Nikola Jokic', 30, 'C', 9),
(42, 'Jamal Murray', 28, 'PG', 9),
(43, 'Michael Porter Jr', 26, 'SF', 9),
(44, 'Aaron Gordon', 29, 'PF', 9),
(45, 'Kentavious Caldwell Pope', 31, 'SG', 9),
(46, 'Kawhi Leonard', 33, 'SF', 10),
(47, 'Paul George', 34, 'SF', 10),
(48, 'James Harden', 35, 'PG', 10),
(49, 'Russell Westbrook', 36, 'PG', 10),
(50, 'Ivica Zubac', 27, 'C', 10),
(51, 'Jalen Brunson', 28, 'PG', 11),
(52, 'Julius Randle', 30, 'PF', 11),
(53, 'RJ Barrett', 24, 'SF', 11),
(54, 'Mitchell Robinson', 27, 'C', 11),
(55, 'Josh Hart', 30, 'SG', 11),
(56, 'Giannis Antetokounmpo', 30, 'PF', 12),
(57, 'Damian Lillard', 34, 'PG', 12),
(58, 'Khris Middleton', 33, 'SF', 12),
(59, 'Brook Lopez', 36, 'C', 12),
(60, 'Bobby Portis', 29, 'PF', 12),
(61, 'Joel Embiid', 31, 'C', 13),
(62, 'Tyrese Maxey', 24, 'PG', 13),
(63, 'Tobias Harris', 32, 'SF', 13),
(64, 'Buddy Hield', 31, 'SG', 13),
(65, 'Kelly Oubre', 29, 'SF', 13),
(66, 'Victor Wembanyama', 21, 'C', 14),
(67, 'Devin Vassell', 24, 'SG', 14),
(68, 'Keldon Johnson', 25, 'SF', 14),
(69, 'Tre Jones', 25, 'PG', 14),
(70, 'Jeremy Sochan', 22, 'PF', 14),
(71, 'Scottie Barnes', 23, 'SF', 15),
(72, 'Pascal Siakam', 30, 'PF', 15),
(73, 'RJ Barrett', 24, 'SG', 15),
(74, 'Immanuel Quickley', 25, 'PG', 15),
(75, 'Jakob Poeltl', 29, 'C', 15),
(76, 'Trae Young', 26, 'PG', 16),
(77, 'Dejounte Murray', 28, 'PG', 16),
(78, 'Clint Capela', 30, 'C', 16),
(79, 'De Andre Hunter', 27, 'SF', 16),
(80, 'Bogdan Bogdanovic', 32, 'SG', 16);
GO

-- Player stats
INSERT INTO PlayerStats (id_game, player_id, points, rebounds, assists, minutes_played) VALUES
(1, 1, 28, 7, 9, 36), (1, 2, 24, 12, 2, 34), (1, 3, 18, 3, 7, 30), (1, 4, 12, 4, 4, 28), (1, 5, 10, 6, 1, 25),
(1, 6, 32, 5, 8, 35), (1, 7, 20, 3, 2, 33), (1, 8, 11, 10, 9, 36), (1, 9, 15, 5, 2, 31), (1, 10, 8, 2, 10, 24),
(2, 26, 30, 8, 5, 37), (2, 27, 25, 5, 4, 35), (2, 28, 18, 9, 1, 30), (2, 29, 14, 6, 8, 34), (2, 30, 12, 3, 5, 29),
(2, 16, 27, 4, 3, 36), (2, 17, 22, 6, 5, 35), (2, 18, 16, 11, 2, 33), (2, 19, 5, 4, 9, 28), (2, 20, 9, 3, 4, 25),
(3, 11, 21, 6, 4, 34), (3, 12, 24, 3, 2, 32), (3, 13, 8, 9, 10, 30), (3, 14, 12, 12, 1, 31), (3, 15, 15, 2, 7, 28),
(3, 21, 26, 7, 6, 36), (3, 22, 20, 13, 3, 35), (3, 23, 22, 4, 5, 33), (3, 24, 10, 3, 8, 29), (3, 25, 14, 2, 2, 26),
(4, 51, 33, 4, 8, 38), (4, 52, 22, 10, 4, 35), (4, 53, 17, 5, 3, 32), (4, 54, 8, 12, 1, 28), (4, 55, 11, 8, 5, 33),
(4, 56, 35, 14, 6, 37), (4, 57, 28, 4, 9, 36), (4, 58, 19, 6, 4, 34), (4, 59, 13, 8, 1, 30), (4, 60, 15, 9, 2, 27),
(5, 31, 29, 7, 4, 36), (5, 32, 27, 5, 7, 35), (5, 33, 20, 4, 4, 33), (5, 34, 12, 11, 2, 30), (5, 35, 15, 3, 2, 29),
(5, 36, 38, 9, 11, 39), (5, 37, 26, 4, 6, 36), (5, 38, 14, 3, 2, 30), (5, 39, 10, 6, 2, 28), (5, 40, 8, 10, 1, 25),
(6, 41, 30, 15, 10, 37), (6, 42, 24, 4, 7, 35), (6, 43, 18, 7, 2, 33), (6, 44, 14, 8, 3, 32), (6, 45, 12, 3, 2, 30),
(6, 46, 26, 8, 4, 35), (6, 47, 23, 6, 4, 34), (6, 48, 18, 5, 12, 36), (6, 49, 12, 6, 7, 28), (6, 50, 10, 9, 1, 26),
(7, 61, 34, 13, 4, 36), (7, 62, 26, 4, 8, 35), (7, 63, 16, 7, 3, 33), (7, 64, 15, 3, 2, 30), (7, 65, 12, 6, 2, 29),
(7, 66, 22, 14, 3, 34), (7, 67, 20, 4, 4, 33), (7, 68, 15, 6, 2, 31), (7, 69, 11, 3, 8, 29), (7, 70, 10, 8, 4, 30),
(8, 71, 23, 9, 6, 35), (8, 72, 21, 8, 4, 34), (8, 73, 19, 5, 3, 32), (8, 74, 17, 3, 7, 31), (8, 75, 12, 10, 2, 29),
(8, 76, 28, 3, 12, 36), (8, 77, 22, 6, 6, 34), (8, 78, 14, 13, 1, 32), (8, 79, 13, 5, 2, 30), (8, 80, 16, 3, 4, 28),
(9, 1, 31, 8, 9, 38), (9, 2, 27, 13, 3, 36), (9, 3, 16, 3, 7, 31), (9, 4, 14, 4, 4, 29), (9, 5, 13, 6, 2, 27),
(9, 26, 34, 9, 5, 39), (9, 27, 28, 6, 4, 37), (9, 28, 18, 10, 2, 34), (9, 29, 13, 4, 8, 31), (9, 30, 11, 3, 6, 29),
(10, 6, 36, 5, 9, 38), (10, 7, 25, 4, 3, 35), (10, 8, 16, 11, 8, 36), (10, 9, 18, 6, 2, 33), (10, 10, 16, 3, 10, 30),
(10, 11, 27, 7, 4, 36), (10, 12, 24, 3, 3, 34), (10, 13, 13, 9, 8, 32), (10, 14, 19, 12, 2, 35), (10, 15, 16, 2, 7, 30);
GO

-- Generated player stats for finished games that do not have detailed player rows yet.
;WITH GameTeams AS (
    SELECT
        G.id_game,
        G.team1_id AS team_id,
        G.home_score AS team_score,
        1 AS home_team
    FROM Game G
    WHERE G.status = 'FINISHED'
      AND G.home_score IS NOT NULL
      AND NOT EXISTS (SELECT 1 FROM PlayerStats S WHERE S.id_game = G.id_game)

    UNION ALL

    SELECT
        G.id_game,
        G.team2_id AS team_id,
        G.away_score AS team_score,
        0 AS home_team
    FROM Game G
    WHERE G.status = 'FINISHED'
      AND G.away_score IS NOT NULL
      AND NOT EXISTS (SELECT 1 FROM PlayerStats S WHERE S.id_game = G.id_game)
),
TeamPlayers AS (
    SELECT
        GT.id_game,
        GT.team_id,
        GT.team_score,
        GT.home_team,
        P.player_id,
        ROW_NUMBER() OVER (PARTITION BY GT.id_game, GT.team_id ORDER BY P.player_id) AS player_rank
    FROM GameTeams GT
    JOIN Players P ON P.team_id = GT.team_id
),
GeneratedStats AS (
    SELECT
        id_game,
        player_id,
        player_rank,
        home_team,
        CASE player_rank
            WHEN 1 THEN CAST(ROUND(team_score * 0.32, 0) AS INT)
            WHEN 2 THEN CAST(ROUND(team_score * 0.24, 0) AS INT)
            WHEN 3 THEN CAST(ROUND(team_score * 0.18, 0) AS INT)
            WHEN 4 THEN CAST(ROUND(team_score * 0.14, 0) AS INT)
            ELSE team_score
                - CAST(ROUND(team_score * 0.32, 0) AS INT)
                - CAST(ROUND(team_score * 0.24, 0) AS INT)
                - CAST(ROUND(team_score * 0.18, 0) AS INT)
                - CAST(ROUND(team_score * 0.14, 0) AS INT)
        END AS points
    FROM TeamPlayers
    WHERE player_rank <= 5
)
INSERT INTO PlayerStats (id_game, player_id, points, rebounds, assists, minutes_played)
SELECT
    id_game,
    player_id,
    points,
    CASE player_rank
        WHEN 1 THEN 5 + home_team
        WHEN 2 THEN 7
        WHEN 3 THEN 4
        WHEN 4 THEN 8 + home_team
        ELSE 3
    END AS rebounds,
    CASE player_rank
        WHEN 1 THEN 6
        WHEN 2 THEN 4
        WHEN 3 THEN 3
        WHEN 4 THEN 2
        ELSE 5 + (1 - home_team)
    END AS assists,
    CASE player_rank
        WHEN 1 THEN 37
        WHEN 2 THEN 35
        WHEN 3 THEN 32
        WHEN 4 THEN 30
        ELSE 28
    END AS minutes_played
FROM GeneratedStats;
GO

-- Awards for the new Awards page
INSERT INTO Awards (
    award_name,
    award_type,
    season,
    player_id,
    team_id,
    award_date,
    description
) VALUES
('Most Valuable Player', 'PLAYER', '2025-2026', 41, NULL, '2026-05-20', 'Best overall player of the season'),
('Scoring Leader', 'PLAYER', '2025-2026', 36, NULL, '2026-05-20', 'Highest points average among tracked players'),
('Best Playmaker', 'PLAYER', '2025-2026', 76, NULL, '2026-05-20', 'Leader in assists and offensive creation'),
('Defensive Player Award', 'PLAYER', '2025-2026', 66, NULL, '2026-05-20', 'Top defensive impact in the season'),
('Rookie Star', 'PLAYER', '2025-2026', 66, NULL, '2026-05-20', 'Best young player in the dataset'),
('Team Champion', 'TEAM', '2025-2026', NULL, 6, '2026-06-18', 'Champion team of the season'),
('Best Regular Season Team', 'TEAM', '2025-2026', NULL, 12, '2026-05-20', 'Best regular season performance'),
('Best Offensive Team', 'TEAM', '2025-2026', NULL, 8, '2026-05-20', 'Team with strong offensive production'),
('Best Defensive Team', 'TEAM', '2025-2026', NULL, 13, '2026-05-20', 'Team with strong defensive performance'),
('Playoff Finalist', 'TEAM', '2025-2026', NULL, 1, '2026-06-18', 'Reached the final stage of the playoffs');
GO

-- FullMatchStatistics объединяет матч, команды, соревнование, игрока и его показатели.
CREATE VIEW FullMatchStatistics AS
SELECT
    G.id_game AS [ID_Матча],
    G.game_date AS [Дата_Игры],
    G.game_time AS [Время_Игры],
    G.season AS [Сезон],
    C.namec AS [Турнир],
    T1.team_name AS [Хозяева],
    T2.team_name AS [Гости],
    G.home_score AS [Очки_Хозяев],
    G.away_score AS [Очки_Гостей],
    G.status AS [Статус],
    P.name_players AS [Имя_Игрока],
    P.position AS [Позиция],
    TP.team_name AS [Клуб_Игрока],
    S.points AS [Очки],
    S.rebounds AS [Подборы],
    S.assists AS [Передачи],
    S.minutes_played AS [Минуты]
FROM PlayerStats S
JOIN Game G ON S.id_game = G.id_game
JOIN Competition C ON G.id_competition = C.id_competition
JOIN Players P ON S.player_id = P.player_id
JOIN Teams TP ON P.team_id = TP.team_id
JOIN Teams T1 ON G.team1_id = T1.team_id
JOIN Teams T2 ON G.team2_id = T2.team_id;
GO

-- TeamRoster готовит состав команды для детальной карточки.
CREATE VIEW TeamRoster AS
SELECT
    T.team_id,
    T.team_name,
    T.city,
    T.arena,
    P.player_id,
    P.name_players,
    P.age,
    P.position
FROM Teams T
LEFT JOIN Players P ON T.team_id = P.team_id;
GO

-- TeamGames готовит историю и расписание команды с соперником, счетом и результатом.
CREATE VIEW TeamGames AS
SELECT
    G.id_game,
    G.season,
    G.game_date,
    G.game_time,
    G.status,
    C.namec AS competition_name,
    HomeTeam.team_id,
    HomeTeam.team_name,
    AwayTeam.team_name AS opponent_name,
    'HOME' AS home_away,
    G.court,
    G.home_score AS team_score,
    G.away_score AS opponent_score
FROM Game G
JOIN Competition C ON G.id_competition = C.id_competition
JOIN Teams HomeTeam ON G.team1_id = HomeTeam.team_id
JOIN Teams AwayTeam ON G.team2_id = AwayTeam.team_id

UNION ALL

SELECT
    G.id_game,
    G.season,
    G.game_date,
    G.game_time,
    G.status,
    C.namec AS competition_name,
    AwayTeam.team_id,
    AwayTeam.team_name,
    HomeTeam.team_name AS opponent_name,
    'AWAY' AS home_away,
    G.court,
    G.away_score AS team_score,
    G.home_score AS opponent_score
FROM Game G
JOIN Competition C ON G.id_competition = C.id_competition
JOIN Teams HomeTeam ON G.team1_id = HomeTeam.team_id
JOIN Teams AwayTeam ON G.team2_id = AwayTeam.team_id;
GO

-- TeamSeasonStats считает баланс и средние показатели команд.
CREATE VIEW TeamSeasonStats AS
WITH TeamGameResults AS (
    SELECT
        team_id,
        team_name,
        season,
        status,
        team_score,
        opponent_score
    FROM TeamGames
)
SELECT
    team_id,
    team_name,
    season,
    COUNT(CASE WHEN status = 'FINISHED' THEN 1 END) AS games_played,
    SUM(CASE WHEN status = 'FINISHED' AND team_score > opponent_score THEN 1 ELSE 0 END) AS wins,
    SUM(CASE WHEN status = 'FINISHED' AND team_score < opponent_score THEN 1 ELSE 0 END) AS losses,
    CAST(AVG(CASE WHEN status = 'FINISHED' THEN CAST(team_score AS DECIMAL(10,2)) END) AS DECIMAL(10,2)) AS avg_points_for,
    CAST(AVG(CASE WHEN status = 'FINISHED' THEN CAST(opponent_score AS DECIMAL(10,2)) END) AS DECIMAL(10,2)) AS avg_points_against
FROM TeamGameResults
GROUP BY team_id, team_name, season;
GO

-- PlayerCareerStats агрегирует карьерную/сезонную статистику игроков.
CREATE VIEW PlayerCareerStats AS
SELECT
    P.player_id,
    P.name_players,
    P.age,
    P.position,
    T.team_id,
    T.team_name,
    COUNT(S.stat_id) AS games_played,
    COALESCE(SUM(S.points), 0) AS total_points,
    COALESCE(SUM(S.rebounds), 0) AS total_rebounds,
    COALESCE(SUM(S.assists), 0) AS total_assists,
    COALESCE(SUM(S.minutes_played), 0) AS total_minutes,
    CAST(COALESCE(AVG(CAST(S.points AS DECIMAL(10,2))), 0) AS DECIMAL(10,2)) AS avg_points,
    CAST(COALESCE(AVG(CAST(S.rebounds AS DECIMAL(10,2))), 0) AS DECIMAL(10,2)) AS avg_rebounds,
    CAST(COALESCE(AVG(CAST(S.assists AS DECIMAL(10,2))), 0) AS DECIMAL(10,2)) AS avg_assists,
    CAST(COALESCE(AVG(CAST(S.minutes_played AS DECIMAL(10,2))), 0) AS DECIMAL(10,2)) AS avg_minutes
FROM Players P
JOIN Teams T ON P.team_id = T.team_id
LEFT JOIN PlayerStats S ON P.player_id = S.player_id
GROUP BY
    P.player_id,
    P.name_players,
    P.age,
    P.position,
    T.team_id,
    T.team_name;
GO

-- PlayerGameHistory показывает историю матчей одного игрока.
CREATE VIEW PlayerGameHistory AS
SELECT
    P.player_id,
    P.name_players,
    T.team_name,
    G.id_game,
    G.game_date,
    G.game_time,
    G.status,
    HomeTeam.team_name AS home_team,
    AwayTeam.team_name AS away_team,
    S.points,
    S.rebounds,
    S.assists,
    S.minutes_played
FROM PlayerStats S
JOIN Players P ON S.player_id = P.player_id
JOIN Teams T ON P.team_id = T.team_id
JOIN Game G ON S.id_game = G.id_game
JOIN Teams HomeTeam ON G.team1_id = HomeTeam.team_id
JOIN Teams AwayTeam ON G.team2_id = AwayTeam.team_id;
GO

-- AwardsDetails соединяет награды с игроками или командами для экрана наград.
CREATE VIEW AwardsDetails AS
SELECT
    A.award_id,
    A.award_name,
    A.award_type,
    A.season,
    A.award_date,
    A.description,
    A.player_id,
    P.name_players,
    P.position,
    A.team_id,
    T.team_name,
    T.city,
    CASE
        WHEN A.award_type = 'PLAYER' THEN P.name_players
        ELSE T.team_name
    END AS recipient_name
FROM Awards A
LEFT JOIN Players P ON A.player_id = P.player_id
LEFT JOIN Teams T ON A.team_id = T.team_id;
GO

-- Checks
SELECT * FROM FullMatchStatistics
ORDER BY [ID_Матча] ASC, [Очки] DESC;

SELECT * FROM TeamSeasonStats
ORDER BY wins DESC, avg_points_for DESC;

SELECT * FROM PlayerCareerStats
ORDER BY avg_points DESC;

SELECT * FROM AwardsDetails
ORDER BY season DESC, award_type, award_name;
