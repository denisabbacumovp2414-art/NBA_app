package com.example.nba_teamsshou.reports;

import com.example.nba_teamsshou.models.PlayerCareerStats;

import java.util.List;

/**
 * CSV-отчет по игрокам: средние показатели, сыгранные матчи и суммарные очки.
 */
public class PlayerStatsCsvReport extends AbstractReport {
    private final List<PlayerCareerStats> players;

    public PlayerStatsCsvReport(List<PlayerCareerStats> players) {
        super("player_stats_report", ReportFormat.CSV);
        this.players = players;
    }

    @Override
    // Формирует строки CSV для текущего отфильтрованного списка игроков.
    public String buildContent() {
        StringBuilder content = new StringBuilder();
        content.append(csvRow("Player", "Team", "Position", "Games", "PPG", "RPG", "APG", "MPG", "Total Points"))
                .append(System.lineSeparator());

        for (PlayerCareerStats player : players) {
            content.append(csvRow(
                            player.getNamePlayers(),
                            player.getTeamName(),
                            player.getPosition(),
                            player.getGamesPlayed(),
                            decimal(player.getAvgPoints()),
                            decimal(player.getAvgRebounds()),
                            decimal(player.getAvgAssists()),
                            decimal(player.getAvgMinutes()),
                            player.getTotalPoints()
                    ))
                    .append(System.lineSeparator());
        }

        return content.toString();
    }
}
