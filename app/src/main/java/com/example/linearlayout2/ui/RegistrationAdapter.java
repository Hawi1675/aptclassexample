package com.example.linearlayout2.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.linearlayout2.databinding.ItemRegistrationBinding;
import com.example.linearlayout2.model.Player;

import java.util.ArrayList;
import java.util.List;

public class RegistrationAdapter extends RecyclerView.Adapter<RegistrationAdapter.RegistrationViewHolder> {

    private List<Player> registrations = new ArrayList<>();
    private OnRegistrationClickListener listener;

    public interface OnRegistrationClickListener {
        void onApprove(Player player);
        void onReject(Player player);
        void onTrial(Player player);
    }

    public void setOnRegistrationClickListener(OnRegistrationClickListener listener) {
        this.listener = listener;
    }

    public void setRegistrations(List<Player> registrations) {
        this.registrations = registrations;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RegistrationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRegistrationBinding binding = ItemRegistrationBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new RegistrationViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull RegistrationViewHolder holder, int position) {
        holder.bind(registrations.get(position));
    }

    @Override
    public int getItemCount() {
        return registrations.size();
    }

    class RegistrationViewHolder extends RecyclerView.ViewHolder {
        private final ItemRegistrationBinding binding;

        public RegistrationViewHolder(ItemRegistrationBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Player player) {
            binding.regPlayerName.setText(player.getName());
            binding.regPlayerPosition.setText(player.getPosition());
            binding.regPlayerGender.setText(player.getGender());
            binding.regPlayerSchool.setText(player.getSchool());

            binding.btnApprove.setOnClickListener(v -> {
                if (listener != null) listener.onApprove(player);
            });

            binding.btnReject.setOnClickListener(v -> {
                if (listener != null) listener.onReject(player);
            });

            binding.btnTrial.setOnClickListener(v -> {
                if (listener != null) listener.onTrial(player);
            });
        }
    }
}
