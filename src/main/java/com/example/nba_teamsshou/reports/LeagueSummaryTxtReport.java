package com.example.nba_teamsshou.reports;

import com.example.nba_teamsshou.models.PlayerCareerStats;
import com.example.nba_teamsshou.models.TeamSeasonStats;

import java.util.Comparator;
import java.util.List;

/**
 * Текстовый сводный отчет по лиге: команды, игроки и основные лидеры.
 */
public class LeagueSummaryTxtReport extends AbstractReport {
    private final List<TeamSeasonStats> teams;
    private final List<PlayerCareerStats> players;

    public LeagueSummaryTxtReport(List<TeamSeasonStats> teams, List<PlayerCareerStats> players) {
        super("league_summary_report", ReportFormat.TXT);
        this.teams = teams;
        this.players = players;
    }

    @Override
    // Формирует человекочитаемый TXT с ключевыми выводами и топ-10 игроков.
    public String buildContent() {
        StringBuilder content = new StringBuilder();
        content.append("NBA Teams Show - League Summary").append(System.lineSeparator());
        content.append("================================").append(System.lineSeparator()).append(System.lineSeparator());
        content.append("Teams tracked: ").append(teams.size()).append(System.lineSeparator());
        content.append("Players tracked: ").append(players.size()).append(System.lineSeparator());
        content.append("Average PF: ").append(decimal(teams.stream().mapToDouble(TeamSeasonStats::getAvgPointsFor).average().orElse(0))).append(System.lineSeparator());
        content.append("Average PA: ").append(decimal(teams.stream().mapToDouble(TeamSeasonStats::getAvgPointsAgainst).average().orElse(0))).append(System.lineSeparator());
        content.append(System.lineSeparator());
        content.append("Best team: ").append(formatTeam(bestTeam())).append(System.lineSeparator());
        content.append("Best offense: ").append(formatTeam(bestOffense())).append(System.lineSeparator());
        content.append("Best defense: ").append(formatTeam(bestDefense())).append(System.lineSeparator());
        content.append("Top scorer: ").append(formatPlayer(topScorer(), "PPG")).append(System.lineSeparator());
        content.append("Top rebounder: ").append(formatPlayer(topRebounder(), "RPG")).append(System.lineSeparator());
        content.append("Top passer: ").append(formatPlayer(topPasser(), "APG")).append(System.lineSeparator());
        content.append(System.lineSeparator());
        content.append("Top 10 players by total points").append(System.lineSeparator());

        players.stream()
                .sorted(Comparator.comparingInt(PlayerCareerStats::getTotalPoints).reversed())
                .limit(10)
                .forEach(player -> content.append("- ")
                        .append(player.getNamePlayers())
                        .append(" (")
                        .append(player.getTeamName())
                        .append("): ")
                        .append(player.getTotalPoints())
                        .append(" PTS")
                        .append(System.lineSeparator()));

        return content.toString();
    }

    // Команда-лидер определяется по победам, затем по разнице очков.
    private TeamSeasonStats bestTeam() {
        return teams.stream()
                .max(Comparator.comparingInt(TeamSeasonStats::getWins)
                        .thenComparingDouble(TeamSeasonStats::getAvgPointDifferential))
                .orElse(null);
    }

    private TeamSeasonStats bestOffense() {
        return teams.stream()
                .max(Comparator.comparingDouble(TeamSeasonStats::getAvgPointsFor))
                .orElse(null);
    }

    private TeamSeasonStats bestDefense() {
        return teams.stream()
                .min(Comparator.comparingDouble(TeamSeasonStats::getAvgPointsAgainst))
                .orElse(null);
    }

    private PlayerCareerStats topScorer() {
        return players.stream()
                .max(Comparator.comparingDouble(PlayerCareerStats::getAvgPoints))
                .orElse(null);
    }

    private PlayerCareerStats topRebounder() {
        return players.stream()
                .max(Comparator.comparingDouble(PlayerCareerStats::getAvgRebounds))
                .orElse(null);
    }

    private PlayerCareerStats topPasser() {
        return players.stream()
                .max(Comparator.comparingDouble(PlayerCareerStats::getAvgAssists))
                .orElse(null);
    }

    private String formatTeam(TeamSeasonStats team) {
        if (team == null) {
            return "-";
        }
        return team.getTeamName() + " | " + team.getRecordText()
                + " | PF " + decimal(team.getAvgPointsFor())
                + " | PA " + decimal(team.getAvgPointsAgainst());
    }

    private String formatPlayer(PlayerCareerStats player, String statLabel) {
        if (player == null) {
            return "-";
        }

        double value = switch (statLabel) {
            case "RPG" -> player.getAvgRebounds();
            case "APG" -> player.getAvgAssists();
            default -> player.getAvgPoints();
        };

        return player.getNamePlayers() + " | " + player.getTeamName() + " | " + decimal(value) + " " + statLabel;
    }
}
