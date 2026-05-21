-- Дополняет уже созданную базу завершенными матчами и автогенерирует PlayerStats,
-- чтобы dashboard, отчеты и карточки матчей имели достаточно данных.
USE NBA_Teams_App;
GO

-- Adds more completed games for dashboard/statistics accuracy without duplicating rows.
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
)
SELECT
    NewGames.team1_id,
    NewGames.team2_id,
    NewGames.id_competition,
    NewGames.game_date,
    NewGames.game_time,
    NewGames.court,
    NewGames.home_score,
    NewGames.away_score,
    NewGames.status,
    NewGames.season
FROM (VALUES
    (5, 1, 2001, CONVERT(date, '2026-04-01'), CONVERT(time, '18:00'), 'Kaseya Center', 104, 98, 'FINISHED', '2025-2026'),
    (6, 2, 2001, CONVERT(date, '2026-04-01'), CONVERT(time, '20:30'), 'TD Garden', 118, 112, 'FINISHED', '2025-2026'),
    (8, 7, 2001, CONVERT(date, '2026-04-02'), CONVERT(time, '19:00'), 'American Airlines Center', 121, 115, 'FINISHED', '2025-2026'),
    (9, 12, 2001, CONVERT(date, '2026-04-02'), CONVERT(time, '21:00'), 'Ball Arena', 109, 101, 'FINISHED', '2025-2026'),
    (10, 3, 2001, CONVERT(date, '2026-04-03'), CONVERT(time, '18:30'), 'Intuit Dome', 107, 96, 'FINISHED', '2025-2026'),
    (11, 4, 2001, CONVERT(date, '2026-04-03'), CONVERT(time, '20:00'), 'Madison Square Garden', 113, 108, 'FINISHED', '2025-2026'),
    (13, 14, 2001, CONVERT(date, '2026-04-04'), CONVERT(time, '19:30'), 'Wells Fargo Center', 116, 103, 'FINISHED', '2025-2026'),
    (16, 15, 2001, CONVERT(date, '2026-04-04'), CONVERT(time, '21:15'), 'State Farm Arena', 99, 105, 'FINISHED', '2025-2026'),
    (2, 8, 2001, CONVERT(date, '2026-04-05'), CONVERT(time, '17:00'), 'Chase Center', 124, 119, 'FINISHED', '2025-2026'),
    (1, 6, 2001, CONVERT(date, '2026-04-05'), CONVERT(time, '19:30'), 'Crypto.com Arena', 110, 114, 'FINISHED', '2025-2026'),
    (3, 11, 2001, CONVERT(date, '2026-04-06'), CONVERT(time, '18:00'), 'Barclays Center', 97, 102, 'FINISHED', '2025-2026'),
    (4, 10, 2001, CONVERT(date, '2026-04-06'), CONVERT(time, '20:30'), 'United Center', 106, 111, 'FINISHED', '2025-2026'),
    (7, 9, 2001, CONVERT(date, '2026-04-07'), CONVERT(time, '19:00'), 'Footprint Center', 108, 117, 'FINISHED', '2025-2026'),
    (12, 13, 2001, CONVERT(date, '2026-04-07'), CONVERT(time, '21:00'), 'Fiserv Forum', 120, 109, 'FINISHED', '2025-2026'),
    (14, 16, 2001, CONVERT(date, '2026-04-08'), CONVERT(time, '18:30'), 'AT&T Center', 95, 101, 'FINISHED', '2025-2026'),
    (15, 5, 2001, CONVERT(date, '2026-04-08'), CONVERT(time, '20:00'), 'Scotiabank Arena', 112, 107, 'FINISHED', '2025-2026'),
    (1, 9, 2002, CONVERT(date, '2026-04-10'), CONVERT(time, '18:00'), 'Crypto.com Arena', 103, 111, 'FINISHED', '2025-2026'),
    (2, 12, 2002, CONVERT(date, '2026-04-10'), CONVERT(time, '20:30'), 'Chase Center', 119, 116, 'FINISHED', '2025-2026'),
    (3, 6, 2002, CONVERT(date, '2026-04-11'), CONVERT(time, '19:00'), 'Barclays Center', 100, 122, 'FINISHED', '2025-2026'),
    (4, 13, 2002, CONVERT(date, '2026-04-11'), CONVERT(time, '21:00'), 'United Center', 94, 105, 'FINISHED', '2025-2026'),
    (5, 11, 2002, CONVERT(date, '2026-04-12'), CONVERT(time, '18:30'), 'Kaseya Center', 109, 106, 'FINISHED', '2025-2026'),
    (7, 10, 2002, CONVERT(date, '2026-04-12'), CONVERT(time, '20:00'), 'Footprint Center', 115, 118, 'FINISHED', '2025-2026'),
    (8, 14, 2002, CONVERT(date, '2026-04-13'), CONVERT(time, '19:30'), 'American Airlines Center', 126, 113, 'FINISHED', '2025-2026'),
    (15, 16, 2002, CONVERT(date, '2026-04-13'), CONVERT(time, '21:15'), 'Scotiabank Arena', 104, 99, 'FINISHED', '2025-2026'),
    (6, 12, 2002, CONVERT(date, '2026-04-15'), CONVERT(time, '18:00'), 'TD Garden', 117, 110, 'FINISHED', '2025-2026'),
    (9, 8, 2002, CONVERT(date, '2026-04-15'), CONVERT(time, '20:30'), 'Ball Arena', 123, 120, 'FINISHED', '2025-2026'),
    (11, 13, 2002, CONVERT(date, '2026-04-16'), CONVERT(time, '19:00'), 'Madison Square Garden', 112, 108, 'FINISHED', '2025-2026'),
    (1, 5, 2002, CONVERT(date, '2026-04-16'), CONVERT(time, '21:00'), 'Crypto.com Arena', 101, 99, 'FINISHED', '2025-2026'),
    (2, 10, 2002, CONVERT(date, '2026-04-18'), CONVERT(time, '18:30'), 'Chase Center', 116, 108, 'FINISHED', '2025-2026'),
    (7, 3, 2002, CONVERT(date, '2026-04-18'), CONVERT(time, '20:00'), 'Footprint Center', 114, 103, 'FINISHED', '2025-2026'),
    (14, 4, 2005, CONVERT(date, '2026-04-19'), CONVERT(time, '19:30'), 'AT&T Center', 102, 97, 'FINISHED', '2025-2026'),
    (16, 15, 2005, CONVERT(date, '2026-04-19'), CONVERT(time, '21:15'), 'State Farm Arena', 108, 104, 'FINISHED', '2025-2026')
) AS NewGames(team1_id, team2_id, id_competition, game_date, game_time, court, home_score, away_score, status, season)
WHERE NOT EXISTS (
    SELECT 1
    FROM Game G
    WHERE G.team1_id = NewGames.team1_id
      AND G.team2_id = NewGames.team2_id
      AND G.game_date = NewGames.game_date
      AND G.game_time = NewGames.game_time
);
GO

-- CTE ниже раскладывают командный счет на игроков тех матчей, где подробной статистики еще нет.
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
