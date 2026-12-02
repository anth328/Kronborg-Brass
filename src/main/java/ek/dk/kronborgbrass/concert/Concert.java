package ek.dk.kronborgbrass.concert;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
public class Concert {

    @Id
    @GeneratedValue
    private Long id;

    private String title;
    private LocalDate date;
    private LocalTime time;
    private String location;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ConcertType concertType;

    private String facebookEventUrl;

    @Column(columnDefinition = "TEXT")
    private String memberInfo;

    protected Concert() {
    }

    // Constructor
    public Concert(String title, LocalDate date, LocalTime time, String location, String description,
            ConcertType concertType, String facebookEventUrl, String memberInfo) {
        this.title = title;
        this.date = date;
        this.time = time;
        this.location = location;
        this.description = description;
        this.concertType = concertType;
        this.facebookEventUrl = facebookEventUrl;
        this.memberInfo = memberInfo;

    }

    // Getters & Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ConcertType getConcertType() {
        return concertType;
    }

    public void setConcertType(ConcertType concertType) {
        this.concertType = concertType;
    }

    public String getFacebookEventUrl() {
        return facebookEventUrl;
    }

    public void setFacebookEventUrl(String facebookEventUrl) {
        this.facebookEventUrl = facebookEventUrl;
    }

    public String getMemberInfo() {
        return memberInfo;
    }

    public void setMemberInfo(String memberInfo) {
        this.memberInfo = memberInfo;
    }

}
