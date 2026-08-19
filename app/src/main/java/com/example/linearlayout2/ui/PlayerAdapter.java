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
        holder.bind(player, userRole);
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

        public void bind(Player player, String role) {
            binding.playerName.setText(player.getName());
            binding.playerPosition.setText(player.getPosition());
            binding.playerGender.setText(player.getGender());
            binding.playerSchool.setText(player.getSchool());
            
            binding.txtGamesValue.setText(String.valueOf(player.getGamesPlayed()));
            binding.txtPointsValue.setText(String.valueOf(player.getPointsAvg()));
            binding.txtReboundsValue.setText(String.valueOf(player.getReboundsAvg()));
            binding.txtAssistsValue.setText(String.valueOf(player.getAssistsAvg()));

            boolean isAdmin = "Admin".equals(role);
            binding.btnUpdateStats.setVisibility(isAdmin ? android.view.View.VISIBLE : android.view.View.GONE);
            binding.btnDeletePlayer.setVisibility(isAdmin ? android.view.View.VISIBLE : android.view.View.GONE);
        }
    }
}