package com.example.shorty;

import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class LinkCreator {

    //private final String BASE_URL = "localhost/";

    public String create(String link) {
        return String.valueOf(Objects.hash(link));
    }
}
