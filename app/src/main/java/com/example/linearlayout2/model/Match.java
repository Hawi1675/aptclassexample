package com.example.linearlayout2.model;

import com.google.firebase.Timestamp;

public class Match {
    private String documentId;
    private String team1;
    private String team2;
    private int score1;
    private int score2;
    private String status; // "Fixture" or "Finished"
    private Timestamp timestamp;
    private String venue;
    private String dateText;
    private String timeText;
    private String competition;
    private String season;

    public Match() {
        // Required for Firebase
    }

    public Match(String team1, String team2, int score1, int score2, String status, Timestamp timestamp) {
        this.team1 = team1;
        this.team2 = team2;
        this.score1 = score1;
        this.score2 = score2;
        this.status = status;
        this.timestamp = timestamp;
    }

    public String getDocumentId() { return documentId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }

    public String getTeam1() { return team1; }
    public void setTeam1(String team1) { this.team1 = team1; }

    public String getTeam2() { return team2; }
    public void setTeam2(String team2) { this.team2 = team2; }

    public int getScore1() { return score1; }
    public void setScore1(int score1) { this.score1 = score1; }

    public int getScore2() { return score2; }
    public void setScore2(int score2) { this.score2 = score2; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getTimestamp() { return timestamp; }
    public void setTimestamp(Timestamp timestamp) { this.timestamp = timestamp; }
    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }
    public String getDateText() { return dateText; }
    public void setDateText(String dateText) { this.dateText = dateText; }
    public String getTimeText() { return timeText; }
    public void setTimeText(String timeText) { this.timeText = timeText; }
    public String getCompetition() { return competition; }
    public void setCompetition(String competition) { this.competition = competition; }
    public String getSeason() { return season; }
    public void setSeason(String season) { this.season = season; }
}
