package com.example.nba_teamsshou.db;

import com.example.nba_teamsshou.models.Award;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.time.LocalDate;

/**
 * DAO для таблицы Awards: читает, создает, обновляет и удаляет награды.
 */
public class AwardsDB {
    // Возвращает награды вместе с именем получателя и дополнительными данными для таблицы.
    public ObservableList<Award> getAwards() {
        ObservableList<Award> awards = FXCollections.observableArrayList();
        String sql = """
                SELECT award_id, award_name, award_type, season, award_date, description,
                       player_id, name_players, position, team_id, team_name, city, recipient_name
                FROM AwardsDetails
                ORDER BY season DESC, award_type, award_name
                """;

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
            ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                awards.add(mapAward(resultSet));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return awards;
    }

    // Добавляет новую награду игроку или команде.
    public boolean addAward(
            String awardName,
            String awardType,
            String season,
            int recipientId,
            LocalDate awardDate,
            String description
    ) {
        String sql = """
                INSERT INTO Awards (award_name, award_type, season, player_id, team_id, award_date, description)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            fillAwardStatement(preparedStatement, awardName, awardType, season, recipientId, awardDate, description);
            return preparedStatement.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    // Обновляет существующую награду без смены ее идентификатора.
    public boolean updateAward(
            int awardId,
            String awardName,
            String awardType,
            String season,
            int recipientId,
            LocalDate awardDate,
            String description
    ) {
        String sql = """
                UPDATE Awards
                SET award_name = ?, award_type = ?, season = ?, player_id = ?, team_id = ?,
                    award_date = ?, description = ?
                WHERE award_id = ?
                """;

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            fillAwardStatement(preparedStatement, awardName, awardType, season, recipientId, awardDate, description);
            preparedStatement.setInt(8, awardId);
            return preparedStatement.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    // Удаляет награду по первичному ключу.
    public boolean deleteAward(int awardId) {
        String sql = "DELETE FROM Awards WHERE award_id = ?";

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, awardId);
            return preparedStatement.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    // Заполняет PreparedStatement общими полями формы награды.
    private void fillAwardStatement(
            PreparedStatement preparedStatement,
            String awardName,
            String awardType,
            String season,
            int recipientId,
            LocalDate awardDate,
            String description
    ) throws Exception {
        preparedStatement.setString(1, awardName);
        preparedStatement.setString(2, awardType);
        preparedStatement.setString(3, season);

        if ("PLAYER".equals(awardType)) {
            preparedStatement.setInt(4, recipientId);
            preparedStatement.setNull(5, Types.INTEGER);
        } else {
            preparedStatement.setNull(4, Types.INTEGER);
            preparedStatement.setInt(5, recipientId);
        }

        if (awardDate == null) {
            preparedStatement.setNull(6, Types.DATE);
        } else {
            preparedStatement.setDate(6, Date.valueOf(awardDate));
        }

        if (description == null || description.isBlank()) {
            preparedStatement.setNull(7, Types.VARCHAR);
        } else {
            preparedStatement.setString(7, description);
        }
    }

    // Переводит строку ResultSet в модель Award.
    private Award mapAward(ResultSet resultSet) throws Exception {
        Award award = new Award();
        award.setAwardId(resultSet.getInt("award_id"));
        award.setAwardName(resultSet.getString("award_name"));
        award.setAwardType(resultSet.getString("award_type"));
        award.setSeason(resultSet.getString("season"));
        award.setAwardDate(String.valueOf(resultSet.getDate("award_date")));
        award.setDescription(resultSet.getString("description"));
        award.setPlayerId(getNullableInt(resultSet, "player_id"));
        award.setNamePlayers(resultSet.getString("name_players"));
        award.setPosition(resultSet.getString("position"));
        award.setTeamId(getNullableInt(resultSet, "team_id"));
        award.setTeamName(resultSet.getString("team_name"));
        award.setCity(resultSet.getString("city"));
        award.setRecipientName(resultSet.getString("recipient_name"));
        return award;
    }

    private Integer getNullableInt(ResultSet resultSet, String column) throws Exception {
        int value = resultSet.getInt(column);
        return resultSet.wasNull() ? null : value;
    }
}
