package com.example.shorty;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@Service
public class LinkRepository {
    private static final Logger logger = LoggerFactory.getLogger(LinkRepository.class);

    private final DataSource dataSource;

    private final String FIND_LONG = "SELECT originalLink FROM Links WHERE shortLink = ?";

    private final String UPDATE_COUNTER = "UPDATE Links SET counter = counter + 1 WHERE originalLink = ?";

    private final String FIND_SHORT = "SELECT shortLink FROM Links WHERE originalLink = ?";

    private final String INSERT = "INSERT INTO Links (id, originalLink, shortLink, counter) VALUES (?, ?, ?, ?)";

    private final String SELECT_NEXTVAL = "SELECT nextval('links_id_seq')";

    LinkRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public String findLongLink(String shortLink) {
        try (var con = dataSource.getConnection(); var statement = con.prepareStatement(FIND_LONG)) {
            statement.setString(1, shortLink);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getString(1);
                }
                logger.debug("Long link for {} not found.", shortLink);
                return null;
            }
        } catch (SQLException e) {
            logger.error("Error occurred while finding long link for {}.", shortLink, e);
            throw new RuntimeException(e);
        }
    }

    public String findShortLink(String longLink) {
        try (var con = dataSource.getConnection(); var statement = con.prepareStatement(FIND_SHORT)) {
            statement.setString(1, longLink);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getString(1);
                }
                logger.debug("Short link for {} not found.", longLink);
                return null;
            }
        } catch (SQLException e) {
            logger.error("Error occurred while finding short link for {}.", longLink, e);
            throw new RuntimeException(e);
        }
    }

    public void createShortLink(LinkDTO link) {
        try (var con = dataSource.getConnection(); PreparedStatement preparedStatement = con.prepareStatement(INSERT)) {
            preparedStatement.setLong(1, link.id());
            preparedStatement.setString(2, link.longLink());
            preparedStatement.setString(3, link.shortLink());
            preparedStatement.setInt(4, 0);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error occurred while creating short link for {}.", link.longLink(), e);
            throw new RuntimeException(e);
        }
    }

    public long getNextVal() {
        long id = -1;
        try (var con = dataSource.getConnection(); PreparedStatement preparedStatement = con.prepareStatement(SELECT_NEXTVAL)) {
            try (ResultSet rs = preparedStatement.executeQuery()) {
                if (rs.next()) {
                    id = rs.getLong(1);
                }
                if (id == -1) {
                    throw new RuntimeException("Error getting next val.");
                }
                return id;
            }
        } catch (SQLException e) {
            logger.error("Error occurred while getting next val.", e);
            throw new RuntimeException(e);
        }
    }

    public void updateCounter(String longLink) {
        try (var con = dataSource.getConnection(); var statement = con.prepareStatement(UPDATE_COUNTER)) {
            statement.setString(1, longLink);
            statement.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error occurred while updating counter for {}.", longLink, e);
            throw new RuntimeException(e);
        }
    }
}
