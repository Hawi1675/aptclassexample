package com.example.linearlayout2.data;

import com.example.linearlayout2.model.Match;
import com.example.linearlayout2.model.Player;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.HashMap;
import java.util.Map;

public class BasketballRepository {
    private final FirebaseFirestore firestore;

    public BasketballRepository() {
        this.firestore = FirebaseFirestore.getInstance();
    }

    public Task<DocumentReference> addPlayer(Player player) {
        Map<String, Object> playerData = new HashMap<>();
        playerData.put("Player Name", player.getName());
        playerData.put("Playing Position", player.getPosition());
        playerData.put("Gender", player.getGender());
        playerData.put("school", player.getSchool());
        playerData.put("gamesPlayed", player.getGamesPlayed());
        playerData.put("pointsAvg", player.getPointsAvg());
        playerData.put("reboundsAvg", player.getReboundsAvg());
        playerData.put("assistsAvg", player.getAssistsAvg());

        return firestore.collection("BasketballPlayers").add(playerData);
    }

    public Task<DocumentReference> addRegistration(Player player) {
        Map<String, Object> playerData = new HashMap<>();
        playerData.put("Player Name", player.getName());
        playerData.put("Playing Position", player.getPosition());
        playerData.put("Gender", player.getGender());
        playerData.put("school", player.getSchool());
        playerData.put("gamesPlayed", 0);
        playerData.put("pointsAvg", 0.0);
        playerData.put("reboundsAvg", 0.0);
        playerData.put("assistsAvg", 0.0);
        playerData.put("timestamp", com.google.firebase.Timestamp.now());

        return firestore.collection("BasketballRegistrations").add(playerData);
    }

    public Task<QuerySnapshot> getRegistrations() {
        return firestore.collection("BasketballRegistrations")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get();
    }

    public Task<Void> deleteRegistration(String documentId) {
        return firestore.collection("BasketballRegistrations").document(documentId).delete();
    }

    public Task<QuerySnapshot> getPlayers() {
        return firestore.collection("BasketballPlayers").get();
    }

    public Task<Void> deletePlayer(String documentId) {
        return firestore.collection("BasketballPlayers").document(documentId).delete();
    }

    public Task<Void> updatePlayerStats(String id, int games, double points, double rebounds, double assists) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("gamesPlayed", games);
        updates.put("pointsAvg", points);
        updates.put("reboundsAvg", rebounds);
        updates.put("assistsAvg", assists);
        return firestore.collection("BasketballPlayers").document(id).update(updates);
    }

    public Task<DocumentReference> addMatch(Match match) {
        return firestore.collection("BasketballMatches").add(match);
    }

    public Task<QuerySnapshot> getMatches() {
        return firestore.collection("BasketballMatches")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get();
    }

    public Task<Void> updateMatchScore(String id, int score1, int score2, String status) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("score1", score1);
        updates.put("score2", score2);
        updates.put("status", status);
        return firestore.collection("BasketballMatches").document(id).update(updates);
    }

    public Task<Void> deleteMatch(String documentId) {
        return firestore.collection("BasketballMatches").document(documentId).delete();
    }
}