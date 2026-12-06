package tn.isim.autocare.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.List;

import tn.isim.autocare.R;
import tn.isim.autocare.data.entity.Intervention;
import tn.isim.autocare.databinding.ActivityHistoryBinding;
import tn.isim.autocare.util.InterventionTypes;
import tn.isim.autocare.viewmodel.VehicleViewModel;


public class HistoryActivity extends AppCompatActivity {
    private ActivityHistoryBinding binding;
    private InterventionAdapter adapter;
    private List<Intervention> interventions = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        final long vehicleId = getIntent().getLongExtra(VehicleDetailActivity.EXTRA_VEHICLE_ID, 0);
        if (vehicleId == 0) {
            finish();
            return;
        }
        VehicleViewModel viewModel = new ViewModelProvider(this).get(VehicleViewModel.class);

        binding.toolbar.setTitle(R.string.history_title);
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        adapter = new InterventionAdapter(i -> openForm(vehicleId, i.id));
        binding.list.setLayoutManager(new LinearLayoutManager(this));
        binding.list.setAdapter(adapter);

        viewModel.vehicle(vehicleId).observe(this, v -> {
            if (v == null) {
                finish();
                return;
            }
            binding.toolbar.setSubtitle(getString(R.string.vehicle_title, v.brand, v.model));
        });
        viewModel.interventions(vehicleId).observe(this, list -> {
            interventions = list;
            showHistory();
        });

        binding.filters.setOnCheckedStateChangeListener((group, ids) -> showHistory());
        binding.add.setOnClickListener(v -> openForm(vehicleId, 0));
    }

    private void openForm(long vehicleId, long interventionId) {
        startActivity(new Intent(this, InterventionFormActivity.class)
                .putExtra(VehicleDetailActivity.EXTRA_VEHICLE_ID, vehicleId)
                .putExtra(InterventionFormActivity.EXTRA_INTERVENTION_ID, interventionId));
    }

    private int selectedCategory() {
        int id = binding.filters.getCheckedChipId();
        if (id == R.id.chipOil) return InterventionTypes.CAT_OIL;
        if (id == R.id.chipRepair) return InterventionTypes.CAT_REPAIR;
        if (id == R.id.chipMaintenance) return InterventionTypes.CAT_MAINTENANCE;
        if (id == R.id.chipDiagnostic) return InterventionTypes.CAT_DIAGNOSTIC;
        if (id == R.id.chipOther) return InterventionTypes.CAT_OTHER;
        return InterventionTypes.ALL;
    }


    private void showHistory() {
        int category = selectedCategory();
        List<Intervention> shown = new ArrayList<>();
        for (Intervention i : interventions) {
            if (InterventionTypes.matches(i.type, category)) shown.add(i);
        }
        adapter.submitList(shown);
        binding.empty.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
        binding.empty.setText(interventions.isEmpty()
                ? R.string.empty_interventions : R.string.empty_filtered);
    }
}
