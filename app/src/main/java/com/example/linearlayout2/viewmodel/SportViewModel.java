package com.example.linearlayout2.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.linearlayout2.data.SportRepository;
import com.example.linearlayout2.model.Match;
import com.example.linearlayout2.model.Player;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class SportViewModel extends ViewModel {
    private final SportRepository repository;
    private final MutableLiveData<Boolean> isSuccess = new MutableLiveData<>();
    private final MutableLiveData<List<Player>> playersList = new MutableLiveData<>();
    private final MutableLiveData<List<Match>> matchesList = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<List<Player>> registrationsList = new MutableLiveData<>();

    public SportViewModel(String sportName, String gender) {
        this.repository = new SportRepository(sportName, gender);
    }

    public LiveData<Boolean> getIsSuccess() { return isSuccess; }
    public LiveData<List<Player>> getPlayersList() { return playersList; }
    public LiveData<List<Match>> getMatchesList() { return matchesList; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<List<Player>> getRegistrationsList() { return registrationsList; }

    public void addPlayer(Player player) {
        isLoading.setValue(true);
        repository.addPlayer(player).addOnCompleteListener(task -> {
            isLoading.setValue(false);
            if (task.isSuccessful()) {
                isSuccess.setValue(true);
            } else {
                errorMessage.setValue(task.getException() != null ? task.getException().getMessage() : "Failed to add player");
            }
        });
    }

    public void addRegistration(Player player) {
        isLoading.setValue(true);
        repository.addRegistration(player).addOnCompleteListener(task -> {
            isLoading.setValue(false);
            if (task.isSuccessful()) {
                isSuccess.setValue(true);
            } else {
                errorMessage.setValue(task.getException() != null ? task.getException().getMessage() : "Failed to submit registration");
            }
        });
    }

    public void fetchRegistrations() {
        isLoading.setValue(true);
        repository.getRegistrations().addOnCompleteListener(task -> {
            isLoading.setValue(false);
            if (task.isSuccessful() && task.getResult() != null) {
                List<Player> players = new ArrayList<>();
                for (DocumentSnapshot doc : task.getResult().getDocuments()) {
                    players.add(mapDocumentToPlayer(doc));
                }
                registrationsList.setValue(players);
            } else {
                errorMessage.setValue(task.getException() != null ? task.getException().getMessage() : "Failed to fetch registrations");
            }
        });
    }

    public void approveRegistration(Player player) {
        isLoading.setValue(true);
        repository.addPlayer(player).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                repository.deleteRegistration(player.getDocumentId()).addOnCompleteListener(deleteTask -> {
                    isLoading.setValue(false);
                    if (deleteTask.isSuccessful()) {
                        fetchRegistrations();
                    } else {
                        errorMessage.setValue("Player added but registration record cleanup failed");
                    }
                });
            } else {
                isLoading.setValue(false);
                errorMessage.setValue("Failed to approve player");
            }
        });
    }

    public void rejectRegistration(String registrationId) {
        isLoading.setValue(true);
        repository.deleteRegistration(registrationId).addOnCompleteListener(task -> {
            isLoading.setValue(false);
            if (task.isSuccessful()) {
                fetchRegistrations();
            } else {
                errorMessage.setValue("Failed to reject registration");
            }
        });
    }

    private Player mapDocumentToPlayer(DocumentSnapshot doc) {
        Player player = new Player();
        player.setDocumentId(doc.getId());
        player.setName(doc.getString("Player Name"));
        player.setPosition(doc.getString("Playing Position"));
        player.setGender(doc.getString("Gender"));
        player.setSchool(doc.getString("school"));
        player.setHeight(doc.getString("height"));

        Long games = doc.getLong("gamesPlayed");
        Double points = doc.getDouble("pointsAvg");
        Double rebounds = doc.getDouble("reboundsAvg");
        Double assists = doc.getDouble("assistsAvg");

        player.setGamesPlayed(games != null ? games.intValue() : 0);
        player.setPointsAvg(points != null ? points : 0.0);
        player.setReboundsAvg(rebounds != null ? rebounds : 0.0);
        player.setAssistsAvg(assists != null ? assists : 0.0);
        player.setHonors(doc.getString("honors"));
        player.setBiography(doc.getString("biography"));

        return player;
    }

    public void fetchPlayers() {
        isLoading.setValue(true);
        repository.getPlayers().addOnCompleteListener(task -> {
            isLoading.setValue(false);
            if (task.isSuccessful() && task.getResult() != null) {
                List<Player> players = new ArrayList<>();
                for (DocumentSnapshot doc : task.getResult().getDocuments()) {
                    players.add(mapDocumentToPlayer(doc));
                }
                playersList.setValue(players);
            } else {
                errorMessage.setValue(task.getException() != null ? task.getException().getMessage() : "Failed to fetch players");
            }
        });
    }

    public void updatePlayerStats(String id, int games, double points, double rebounds, double assists) {
        repository.updatePlayerStats(id, games, points, rebounds, assists).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                fetchPlayers();
            } else {
                errorMessage.setValue(task.getException() != null ? task.getException().getMessage() : "Failed to update stats");
            }
        });
    }

    public void updatePlayerDetails(String id, String name, String position, String school) {
        updatePlayerDetails(id, name, position, school, "");
    }
    public void updatePlayerDetails(String id, String name, String position, String school, String height) {
        repository.updatePlayerDetails(id, name, position, school, height).addOnCompleteListener(task -> {
            if (task.isSuccessful()) fetchPlayers();
            else errorMessage.setValue("Failed to update player");
        });
    }

    public void updatePlayerHonors(String id, String honors) {
        repository.updatePlayerHonors(id, honors).addOnCompleteListener(task -> {
            if (task.isSuccessful()) fetchPlayers();
            else errorMessage.setValue("Failed to update honors");
        });
    }

    public void updatePlayerBiography(String id, String biography) {
        repository.updatePlayerBiography(id, biography).addOnCompleteListener(task -> {
            if (task.isSuccessful()) fetchPlayers();
            else errorMessage.setValue("Failed to update biography");
        });
    }

    public void deletePlayer(String documentId) {
        repository.deletePlayer(documentId).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                fetchPlayers();
            } else {
                errorMessage.setValue(task.getException() != null ? task.getException().getMessage() : "Failed to delete player");
            }
        });
    }

    public void addMatch(Match match) {
        isLoading.setValue(true);
        repository.addMatch(match).addOnCompleteListener(task -> {
            isLoading.setValue(false);
            if (task.isSuccessful()) {
                isSuccess.setValue(true);
            } else {
                errorMessage.setValue(task.getException() != null ? task.getException().getMessage() : "Failed to add match");
            }
        });
    }

    public void fetchMatches() {
        isLoading.setValue(true);
        repository.getMatches().addOnCompleteListener(task -> {
            isLoading.setValue(false);
            if (task.isSuccessful() && task.getResult() != null) {
                List<Match> matches = new ArrayList<>();
                for (DocumentSnapshot doc : task.getResult().getDocuments()) {
                    Match match = doc.toObject(Match.class);
                    if (match != null) {
                        match.setDocumentId(doc.getId());
                        matches.add(match);
                    }
                }
                matchesList.setValue(matches);
            } else {
                errorMessage.setValue(task.getException() != null ? task.getException().getMessage() : "Failed to fetch matches");
            }
        });
    }

    public void updateMatchScore(String id, int s1, int s2, String status) {
        repository.updateMatchScore(id, s1, s2, status).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                fetchMatches();
            } else {
                errorMessage.setValue(task.getException() != null ? task.getException().getMessage() : "Failed to update score");
            }
        });
    }

    public void updateMatchDetails(String id, String team1, String team2, String venue, String date, String time) {
        repository.updateMatchDetails(id, team1, team2, venue, date, time).addOnCompleteListener(task -> {
            if (task.isSuccessful()) fetchMatches();
            else errorMessage.setValue("Failed to update match");
        });
    }

    public void deleteMatch(String documentId) {
        repository.deleteMatch(documentId).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                fetchMatches();
            } else {
                errorMessage.setValue(task.getException() != null ? task.getException().getMessage() : "Failed to delete match");
            }
        });
    }

    public static class Factory implements ViewModelProvider.Factory {
        private final String sportName;
        private final String gender;

        public Factory(String sportName, String gender) {
            this.sportName = sportName;
            this.gender = gender;
        }

        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (modelClass.isAssignableFrom(SportViewModel.class)) {
                return (T) new SportViewModel(sportName, gender);
            }
            throw new IllegalArgumentException("Unknown ViewModel class");
        }
    }
}
