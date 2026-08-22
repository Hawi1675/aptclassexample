package com.example.linearlayout2.model;

public class Player {
    private String documentId;
    private String name;
    private String position;
    private String gender;
    private String school;
    private String height;
    private int gamesPlayed;
    private double pointsAvg;
    private double reboundsAvg;
    private double assistsAvg;
    private String honors;
    private String biography;

    public Player() {
        // Required for Firebase
    }

    public Player(String name, String position, String gender, String school) {
        this.name = name;
        this.position = position;
        this.gender = gender;
        this.school = school;
        this.gamesPlayed = 0;
        this.pointsAvg = 0.0;
        this.reboundsAvg = 0.0;
        this.assistsAvg = 0.0;
    }

    public String getDocumentId() { return documentId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getSchool() { return school; }
    public void setSchool(String school) { this.school = school; }
    public String getHeight() { return height; }
    public void setHeight(String height) { this.height = height; }

    public int getGamesPlayed() { return gamesPlayed; }
    public void setGamesPlayed(int gamesPlayed) { this.gamesPlayed = gamesPlayed; }

    public double getPointsAvg() { return pointsAvg; }
    public void setPointsAvg(double pointsAvg) { this.pointsAvg = pointsAvg; }

    public double getReboundsAvg() { return reboundsAvg; }
    public void setReboundsAvg(double reboundsAvg) { this.reboundsAvg = reboundsAvg; }

    public double getAssistsAvg() { return assistsAvg; }
    public void setAssistsAvg(double assistsAvg) { this.assistsAvg = assistsAvg; }
    public String getHonors() { return honors; }
    public void setHonors(String honors) { this.honors = honors; }
    public String getBiography() { return biography; }
    public void setBiography(String biography) { this.biography = biography; }
}
