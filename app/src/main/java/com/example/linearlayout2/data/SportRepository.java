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

public class SportRepository {
    private final FirebaseFirestore firestore;
    private final String sportName;
    private final String gender;

    public SportRepository(String sportName, String gender) {
        this.firestore = FirebaseFirestore.getInstance();
        this.sportName = sportName;
        this.gender = gender;
    }

    private String getBaseCollectionPath() {
        return sportName + "_" + gender;
    }

    private String getPlayersCollection() { return getBaseCollectionPath() + "_Players"; }
    private String getRegistrationsCollection() { return getBaseCollectionPath() + "_Registrations"; }
    private String getMatchesCollection() { return getBaseCollectionPath() + "_Matches"; }

    public Task<DocumentReference> addPlayer(Player player) {
        Map<String, Object> playerData = new HashMap<>();
        playerData.put("Player Name", player.getName());
        playerData.put("Playing Position", player.getPosition());
        playerData.put("Gender", player.getGender());
        playerData.put("school", player.getSchool());
        playerData.put("height", player.getHeight() == null ? "" : player.getHeight());
        playerData.put("gamesPlayed", player.getGamesPlayed());
        playerData.put("pointsAvg", player.getPointsAvg());
        playerData.put("reboundsAvg", player.getReboundsAvg());
        playerData.put("assistsAvg", player.getAssistsAvg());
        playerData.put("honors", player.getHonors() == null ? "" : player.getHonors());

        return firestore.collection(getPlayersCollection()).add(playerData);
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

        return firestore.collection(getRegistrationsCollection()).add(playerData);
    }

    public Task<QuerySnapshot> getRegistrations() {
        return firestore.collection(getRegistrationsCollection())
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get();
    }

    public Task<Void> deleteRegistration(String documentId) {
        return firestore.collection(getRegistrationsCollection()).document(documentId).delete();
    }

    public Task<QuerySnapshot> getPlayers() {
        return firestore.collection(getPlayersCollection()).get();
    }

    public Task<Void> deletePlayer(String documentId) {
        return firestore.collection(getPlayersCollection()).document(documentId).delete();
    }

    public Task<Void> updatePlayerStats(String id, int games, double points, double rebounds, double assists) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("gamesPlayed", games);
        updates.put("pointsAvg", points);
        updates.put("reboundsAvg", rebounds);
        updates.put("assistsAvg", assists);
        return firestore.collection(getPlayersCollection()).document(id).update(updates);
    }

    public Task<Void> updatePlayerDetails(String id, String name, String position, String school) {
        return updatePlayerDetails(id, name, position, school, "");
    }
    public Task<Void> updatePlayerDetails(String id, String name, String position, String school, String height) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("Player Name", name);
        updates.put("Playing Position", position);
        updates.put("school", school);
        updates.put("height", height);
        return firestore.collection(getPlayersCollection()).document(id).update(updates);
    }

    public Task<Void> updatePlayerHonors(String id, String honors) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("honors", honors);
        return firestore.collection(getPlayersCollection()).document(id).update(updates);
    }

    public Task<Void> updatePlayerBiography(String id, String biography) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("biography", biography);
        return firestore.collection(getPlayersCollection()).document(id).update(updates);
    }

    public Task<DocumentReference> addMatch(Match match) {
        return firestore.collection(getMatchesCollection()).add(match);
    }

    public Task<QuerySnapshot> getMatches() {
        return firestore.collection(getMatchesCollection())
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get();
    }

    public Task<Void> updateMatchScore(String id, int score1, int score2, String status) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("score1", score1);
        updates.put("score2", score2);
        updates.put("status", status);
        return firestore.collection(getMatchesCollection()).document(id).update(updates);
    }

    public Task<Void> updateMatchDetails(String id, String team1, String team2, String venue, String date, String time) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("team1", team1); updates.put("team2", team2);
        updates.put("venue", venue); updates.put("dateText", date); updates.put("timeText", time);
        return firestore.collection(getMatchesCollection()).document(id).update(updates);
    }

    public Task<Void> deleteMatch(String documentId) {
        return firestore.collection(getMatchesCollection()).document(documentId).delete();
    }
}
