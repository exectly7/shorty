package com.example.shorty;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.view.RedirectView;

import java.sql.*;

@Controller
public class LinkController {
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
                    System.out.println("redirect:" + rs.getString("originalLink"));
                    return new RedirectView(url, false);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }
}
