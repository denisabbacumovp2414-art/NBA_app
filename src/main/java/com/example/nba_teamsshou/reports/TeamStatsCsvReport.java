package com.example.nba_teamsshou.reports;

import com.example.nba_teamsshou.models.TeamSeasonStats;

import java.util.List;

/**
 * CSV-отчет по командам: баланс, процент побед и средняя результативность.
 */
public class TeamStatsCsvReport extends AbstractReport {
    private final List<TeamSeasonStats> teams;

    public TeamStatsCsvReport(List<TeamSeasonStats> teams) {
        super("team_stats_report", ReportFormat.CSV);
        this.teams = teams;
    }

    @Override
    // Формирует строки CSV для текущего отфильтрованного списка команд.
    public String buildContent() {
        StringBuilder content = new StringBuilder();
        content.append(csvRow("Team", "Season", "Games", "Wins", "Losses", "Win %", "PF", "PA", "+/-"))
                .append(System.lineSeparator());

        for (TeamSeasonStats team : teams) {
            content.append(csvRow(
                            team.getTeamName(),
                            team.getSeason(),
                            team.getGamesPlayed(),
                            team.getWins(),
                            team.getLosses(),
                            percent(team.getWinPercentage()),
                            decimal(team.getAvgPointsFor()),
                            decimal(team.getAvgPointsAgainst()),
                            decimal(team.getAvgPointDifferential())
                    ))
                    .append(System.lineSeparator());
        }

        return content.toString();
    }
}
