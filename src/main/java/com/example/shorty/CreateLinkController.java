package com.example.shorty;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.sql.*;

@RestController
public class CreateLinkController {
    private final LinkCreator linkCreator;
    private final String CONNECTION_STRING = "jdbc:postgresql://localhost:5432/shortly";
    private final String USER = "postgres";
    private final String PASSWORD = "postgres";

    private final String CREATE_TABLE = "CREATE TABLE IF NOT EXISTS Links (" +
            " id SERIAL PRIMARY KEY," +
            " originalLink TEXT NOT NULL," +
            " shortLink TEXT NOT NULL" +
            ");";

    private final String FIND_SHORT = "SELECT shortLink FROM Links WHERE originalLink = ?";

    private final String FIND_LONG = "SELECT originalLink FROM Links WHERE shortLink = ?";

    private final String INSERT = "INSERT INTO Links (originalLink, shortLink) VALUES (?, ?)";

    CreateLinkController(LinkCreator linkCreator) {
        this.linkCreator = linkCreator;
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
                    return rs.getString("shortLink");
                }
            }
        } catch (SQLException e) {
        }
        String newLink = linkCreator.create(link);
        try {
            PreparedStatement preparedStatement = con.prepareStatement(INSERT);
            preparedStatement.setString(1, link);
            preparedStatement.setString(2, newLink);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return newLink;
    }
}

