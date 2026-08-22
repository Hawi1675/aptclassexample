package com.example.linearlayout2.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.linearlayout2.databinding.ItemMatchBinding;
import com.example.linearlayout2.model.Match;

import java.util.ArrayList;
import java.util.List;

public class MatchAdapter extends RecyclerView.Adapter<MatchAdapter.MatchViewHolder> {

    private List<Match> matches = new ArrayList<>();
    private OnMatchClickListener listener;
    private String userRole = "Student";

    public interface OnMatchClickListener {
        void onUpdateScoreClick(Match match);
        void onDeleteClick(Match match);
        void onEditClick(Match match);
    }

    public void setMatches(List<Match> matches) {
        this.matches = matches;
        notifyDataSetChanged();
    }

    public void setUserRole(String role) {
        this.userRole = role;
        notifyDataSetChanged();
    }

    public void setOnMatchClickListener(OnMatchClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public MatchViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMatchBinding binding = ItemMatchBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new MatchViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MatchViewHolder holder, int position) {
        Match match = matches.get(position);
        holder.bind(match, userRole);
        holder.binding.btnUpdateScore.setOnClickListener(v -> {
            if (listener != null) {
                listener.onUpdateScoreClick(match);
            }
        });
        holder.binding.btnDeleteMatch.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(match);
            }
        });
        holder.binding.btnEditMatch.setOnClickListener(v -> { if (listener != null) listener.onEditClick(match); });
    }

    @Override
    public int getItemCount() {
        return matches.size();
    }

    static class MatchViewHolder extends RecyclerView.ViewHolder {
        private final ItemMatchBinding binding;

        public MatchViewHolder(ItemMatchBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Match match, String role) {
            binding.team1Name.setText(match.getTeam1());
            binding.team2Name.setText(match.getTeam2());
            binding.team1Score.setText(String.valueOf(match.getScore1()));
            binding.team2Score.setText(String.valueOf(match.getScore2()));
            binding.matchStatus.setText(match.getStatus());

            boolean canManage = RolePermissions.canManageContent(role);
            binding.btnUpdateScore.setVisibility(canManage ? android.view.View.VISIBLE : android.view.View.GONE);
            binding.btnDeleteMatch.setVisibility(RolePermissions.canDelete(role) ? android.view.View.VISIBLE : android.view.View.GONE);
            binding.btnEditMatch.setVisibility(canManage ? android.view.View.VISIBLE : android.view.View.GONE);
        }
    }
}
