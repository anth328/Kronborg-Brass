package ek.dk.kronborgbrass.concert;

import java.time.LocalDate;
import java.time.LocalTime;

public record ConcertMemberDto(
    Long id,
    String title,
    LocalDate date,
    LocalTime time,
    String location,
    String description,
    ConcertType concertType,
    String facebookEventUrl,
    String memberInfo
) {}