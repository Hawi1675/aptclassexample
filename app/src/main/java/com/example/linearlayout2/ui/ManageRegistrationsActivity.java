package com.example.linearlayout2.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.linearlayout2.databinding.ActivityManageRegistrationsBinding;
import com.example.linearlayout2.model.Player;
import com.example.linearlayout2.viewmodel.SportViewModel;

public class ManageRegistrationsActivity extends AppCompatActivity {

    private ActivityManageRegistrationsBinding binding;
    private SportViewModel viewModel;
    private RegistrationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityManageRegistrationsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String sportName = getIntent().getStringExtra("EXTRA_SPORT_NAME");
        String gender = getIntent().getStringExtra("EXTRA_GENDER");
        if (sportName == null) sportName = "Basketball";
        if (gender == null) gender = "Male";

        binding.toolbar.setTitle("Review Applicants");

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SportViewModel.Factory factory = new SportViewModel.Factory(sportName, gender);
        viewModel = new ViewModelProvider(this, factory).get(SportViewModel.class);

        setupRecyclerView();
        setupSwipeToRefresh();
        setupObservers();

        binding.toolbar.setNavigationOnClickListener(v -> NavigationUtils.finishWithAnimation(this));

        viewModel.fetchRegistrations();
    }

    private void setupRecyclerView() {
        adapter = new RegistrationAdapter();
        adapter.setOnRegistrationClickListener(new RegistrationAdapter.OnRegistrationClickListener() {
            @Override
            public void onApprove(Player player) {
                viewModel.approveRegistration(player);
            }

            @Override
            public void onReject(Player player) {
                viewModel.rejectRegistration(player.getDocumentId());
            }

            @Override
            public void onTrial(Player player) {
                Toast.makeText(ManageRegistrationsActivity.this, "Trial scheduled for " + player.getName(), Toast.LENGTH_SHORT).show();
            }
        });
        binding.registrationsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.registrationsRecyclerView.setAdapter(adapter);
    }

    private void setupSwipeToRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener(() -> viewModel.fetchRegistrations());
    }

    private void setupObservers() {
        viewModel.getRegistrationsList().observe(this, registrations -> {
            binding.swipeRefreshLayout.setRefreshing(false);
            if (registrations != null) {
                adapter.setRegistrations(registrations);
                binding.emptyStateText.setVisibility(registrations.isEmpty() ? View.VISIBLE : View.GONE);
            }
        });

        viewModel.getIsLoading().observe(this, isLoading -> {
            if (!binding.swipeRefreshLayout.isRefreshing()) {
                binding.registrationsProgress.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            }
        });

        viewModel.getErrorMessage().observe(this, message -> {
            binding.swipeRefreshLayout.setRefreshing(false);
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
