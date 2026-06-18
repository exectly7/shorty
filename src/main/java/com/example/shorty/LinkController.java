package com.example.shorty;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.view.RedirectView;
import org.sqids.Sqids;

import java.sql.*;

@RestController
public class LinkController {
    private final LinkCreator linkCreator;
    private final String CONNECTION_STRING = "jdbc:postgresql://localhost:5432/shortly";
    private final String USER = "postgres";
    private final String PASSWORD = "postgres";


    private final String FIND_LONG = "SELECT originalLink FROM Links WHERE shortLink = ?";

    private final String UPDATE_COUNTER = "UPDATE Links SET counter = counter + 1 WHERE originalLink = ?";

    private final String CREATE_TABLE = "CREATE TABLE IF NOT EXISTS Links (" +
            " id SERIAL PRIMARY KEY," +
            " originalLink TEXT NOT NULL," +
            " shortLink TEXT NOT NULL," +
            " counter INTEGER NOT NULL" +
            ");";

    private final String FIND_SHORT = "SELECT shortLink FROM Links WHERE originalLink = ?";

    private final String INSERT = "INSERT INTO Links (id, originalLink, shortLink, counter) VALUES (?, ?, ?, ?)";

    private final String SELECT_NEXTVAL = "SELECT nextval('links_id_seq')";

    LinkController(LinkCreator linkCreator) {
        this.linkCreator = linkCreator;
    }

    @GetMapping("/{link}")
    public RedirectView redirect(@PathVariable String link) {
        Connection con = null;
        try {
            con = DriverManager.getConnection(CONNECTION_STRING, USER, PASSWORD);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            PreparedStatement preparedStatement = con.prepareStatement(FIND_LONG);
            preparedStatement.setString(1, link);
            try (ResultSet rs = preparedStatement.executeQuery()) {
                if (rs.next()) {
                    String url = rs.getString("originalLink");
                    preparedStatement = con.prepareStatement(UPDATE_COUNTER);
                    preparedStatement.setString(1, url);
                    preparedStatement.executeUpdate();
                    con.close();
                    return new RedirectView(url, false);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            con.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    @GetMapping("/link/{*link}")
    public String createLink(@PathVariable String link) {
        link = link.substring(1);
        Connection con = null;
        try {
            con = DriverManager.getConnection(CONNECTION_STRING, USER, PASSWORD);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        Statement statement = null;
        try {
            statement = con.createStatement();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            statement.executeUpdate(CREATE_TABLE);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            PreparedStatement preparedStatement = con.prepareStatement(FIND_SHORT);
            preparedStatement.setString(1, link);
            try (ResultSet rs = preparedStatement.executeQuery()) {
                if (rs.next()) {
                    con.close();
                    return rs.getString("shortLink");
                }
            }
        } catch (SQLException e) {
        }
        long id = 0;
        try {
            PreparedStatement preparedStatement = con.prepareStatement(SELECT_NEXTVAL);
            try (ResultSet rs = preparedStatement.executeQuery()) {
                if (rs.next()) {
                    id = rs.getLong(1);
                }
            }
        }
        catch (SQLException e) {

        }
        String newLink = linkCreator.create(id);
        try {
            PreparedStatement preparedStatement = con.prepareStatement(INSERT);
            preparedStatement.setLong(1, id);
            preparedStatement.setString(2, link);
            preparedStatement.setString(3, newLink);
            preparedStatement.setInt(4, 0);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            con.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return newLink;
    }
}
