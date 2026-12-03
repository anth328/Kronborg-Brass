package ek.dk.kronborgbrass.concert;

import java.time.LocalDate;
import java.time.LocalTime;
import jakarta.validation.constraints.*;

public record ConcertRequest (
@NotBlank String title,
@NotNull LocalDate date,
@NotNull LocalTime time,
@NotBlank String location,
String description,
@NotNull ConcertType concertType,
String facebookEventUrl,
String memberInfo
) {}
