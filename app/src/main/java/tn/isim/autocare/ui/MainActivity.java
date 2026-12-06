package tn.isim.autocare.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import tn.isim.autocare.R;
import tn.isim.autocare.data.repository.AuthRepository;
import tn.isim.autocare.databinding.ActivityMainBinding;
import tn.isim.autocare.util.Prefs;
import tn.isim.autocare.viewmodel.VehicleListViewModel;


public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private VehicleListViewModel viewModel;
    private Prefs prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        prefs = new Prefs(this);
        viewModel = new ViewModelProvider(this).get(VehicleListViewModel.class);

        VehicleAdapter adapter = new VehicleAdapter(summary -> startActivity(
                new Intent(this, VehicleDetailActivity.class)
                        .putExtra(VehicleDetailActivity.EXTRA_VEHICLE_ID, summary.vehicle.id)));
        binding.list.setLayoutManager(new LinearLayoutManager(this));
        binding.list.setAdapter(adapter);

        viewModel.getVehicles().observe(this, vehicles -> {
            adapter.submitList(vehicles);
            binding.empty.setVisibility(vehicles.isEmpty() ? View.VISIBLE : View.GONE);
            binding.empty.setText(search().isEmpty() ? R.string.empty_vehicles : R.string.no_result);
        });

        binding.search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { applyFilter(); }
        });
        binding.add.setOnClickListener(v ->
                startActivity(new Intent(this, VehicleFormActivity.class)));
        binding.toolbar.inflateMenu(R.menu.menu_main);
        binding.toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_logout) {
                confirmLogout();
            } else {
                startActivity(new Intent(this, SettingsActivity.class));
            }
            return true;
        });
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(this)
                .setMessage(R.string.log_out_confirm)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.log_out, (d, w) -> {
                    new AuthRepository(this).logout();
                    Navigation.startFresh(this, WelcomeActivity.class);
                })
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();

        String name = prefs.getUserName();
        binding.toolbar.setSubtitle(name.isEmpty() ? null : getString(R.string.greeting, name));
        applyFilter();
    }

    private String search() {
        Editable text = binding.search.getText();
        return text == null ? "" : text.toString().trim();
    }

    private void applyFilter() {
        viewModel.setFilter(search(), prefs.getSort());
    }
}
