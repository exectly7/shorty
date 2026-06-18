package com.example.shorty;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.view.RedirectView;

import java.sql.*;

@RestController
public class LinkController {
    private final LinkCreator linkCreator;
    private final LinkRepository linkRepository;

    LinkController(LinkCreator linkCreator, LinkRepository linkRepository) {
        this.linkCreator = linkCreator;
        this.linkRepository = linkRepository;
    }

    @GetMapping("/{link}")
    public RedirectView redirect(@PathVariable("link") String shortLink) {
        String longLink = linkRepository.findLongLink(shortLink);
        if (longLink == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Incorrect short link.");
        }
        linkRepository.updateCounter(longLink);
        return new RedirectView(longLink, false);
    }

    @PostMapping("/link")
    public String createLink(@RequestParam("link") String longLink) {
        String shortLink = linkRepository.findShortLink(longLink);
        if (shortLink != null) {
            return shortLink;
        }
        long id = linkRepository.getNextVal();
        shortLink = linkCreator.create(id);
        LinkDTO link = new LinkDTO(id, longLink, shortLink);
        linkRepository.createShortLink(link);
        return shortLink;
    }
}
