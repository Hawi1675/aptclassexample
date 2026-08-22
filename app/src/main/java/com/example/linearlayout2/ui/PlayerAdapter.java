package com.example.linearlayout2.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.linearlayout2.databinding.ItemPlayerBinding;
import com.example.linearlayout2.model.Player;

import java.util.ArrayList;
import java.util.List;

public class PlayerAdapter extends RecyclerView.Adapter<PlayerAdapter.PlayerViewHolder> {

    private List<Player> players = new ArrayList<>();
    private OnPlayerClickListener listener;
    private String userRole = "Student";
    private String sportName = "Basketball";
    public void setSportName(String sport) { sportName = sport == null ? "Basketball" : sport; notifyDataSetChanged(); }

    public interface OnPlayerClickListener {
        void onPlayerClick(Player player);
        void onUpdateStatsClick(Player player);
        void onDeleteClick(Player player);
    }

    public void setPlayers(List<Player> players) {
        this.players = players;
        notifyDataSetChanged();
    }

    public void setUserRole(String role) {
        this.userRole = role;
        notifyDataSetChanged();
    }

    public void setOnPlayerClickListener(OnPlayerClickListener listener) {
        this.listener = listener;
    }

    public List<Player> getPlayers() {
        return players;
    }

    @NonNull
    @Override
    public PlayerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPlayerBinding binding = ItemPlayerBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new PlayerViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PlayerViewHolder holder, int position) {
        Player player = players.get(position);
        holder.bind(player, userRole, sportName);
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onPlayerClick(player);
            }
        });
        holder.binding.btnUpdateStats.setOnClickListener(v -> {
            if (listener != null) {
                listener.onUpdateStatsClick(player);
            }
        });
        holder.binding.btnDeletePlayer.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(player);
            }
        });
    }

    @Override
    public int getItemCount() {
        return players.size();
    }

    static class PlayerViewHolder extends RecyclerView.ViewHolder {
        public final ItemPlayerBinding binding;

        public PlayerViewHolder(ItemPlayerBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Player player, String role, String sportName) {
            binding.playerName.setText(player.getName());
            binding.playerPosition.setText(player.getPosition());
            binding.playerGender.setText(player.getGender());
            binding.playerHeight.setText(player.getHeight() == null || player.getHeight().trim().isEmpty() ? "N/A" : player.getHeight());
            binding.playerSchool.setText(player.getSchool());
            
            binding.txtGamesValue.setText(String.valueOf(player.getGamesPlayed()));
            binding.txtPointsValue.setText(String.valueOf(player.getPointsAvg()));
            binding.txtReboundsValue.setText(String.valueOf(player.getReboundsAvg()));
            binding.txtAssistsValue.setText(String.valueOf(player.getAssistsAvg()));
            binding.labelGames.setText(sportName.equalsIgnoreCase("Swimming") ? "Distance: " : "Games: ");
            if (sportName.equalsIgnoreCase("Hockey") || sportName.equalsIgnoreCase("Football")) { binding.labelPoints.setText("Goals: "); binding.labelRebounds.setText("Clean Sheets: "); binding.labelAssists.setText("Assists: "); }
            else if (sportName.equalsIgnoreCase("Rugby")) { binding.labelPoints.setText("Tries: "); binding.labelRebounds.setText("Points/Carries: "); binding.labelAssists.setText("Assists: "); }
            else if (sportName.equalsIgnoreCase("Swimming")) { binding.labelPoints.setText("Times: "); binding.labelRebounds.setText("Pace: "); binding.labelAssists.setText("Split: "); }
            else if (sportName.equalsIgnoreCase("Martial Arts")) { binding.labelPoints.setText("Wins: "); binding.labelRebounds.setText("Losses: "); binding.labelAssists.setText("KO: "); }
            else if (sportName.equalsIgnoreCase("Basketball")) { binding.labelPoints.setText("Points: "); binding.labelRebounds.setText("Rebounds: "); binding.labelAssists.setText("Assists: "); }
            else { binding.labelPoints.setText("Points: "); binding.labelRebounds.setText("Rebounds: "); binding.labelAssists.setText("Assists: "); }

            boolean canManage = RolePermissions.canManageContent(role);
            binding.btnUpdateStats.setVisibility(canManage ? android.view.View.VISIBLE : android.view.View.GONE);
            binding.btnDeletePlayer.setVisibility(RolePermissions.canDelete(role) ? android.view.View.VISIBLE : android.view.View.GONE);
        }
    }
}
