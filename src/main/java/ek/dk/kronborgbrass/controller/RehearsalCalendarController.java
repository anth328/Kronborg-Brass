package ek.dk.kronborgbrass.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ek.dk.kronborgbrass.concert.ConcertMemberDto;
import ek.dk.kronborgbrass.service.RehearsalCalendarService;

@RestController
@RequestMapping("/api/concerts")
public class RehearsalCalendarController {

    private final RehearsalCalendarService rehearsalCalendarService;

    public RehearsalCalendarController(
            RehearsalCalendarService rehearsalCalendarService) {
        this.rehearsalCalendarService = rehearsalCalendarService;
    }

    @GetMapping("/rehearsals/upcoming")
    public List<ConcertMemberDto> getUpcomingRehearsals() {
        return rehearsalCalendarService.getUpcomingRehearsals();
    }
}