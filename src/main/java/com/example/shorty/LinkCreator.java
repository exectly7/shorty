package com.example.shorty;

import org.springframework.stereotype.Service;
import org.sqids.Sqids;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Service
public class LinkCreator {

    //private final String BASE_URL = "localhost/";
    private final Sqids sqids = Sqids.builder().build();

    public String create(long id) {
        return sqids.encode(List.of(id));
    }
}
