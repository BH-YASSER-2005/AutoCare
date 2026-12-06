package tn.isim.autocare.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

import tn.isim.autocare.R;
import tn.isim.autocare.data.entity.Intervention;
import tn.isim.autocare.data.entity.Vehicle;
import tn.isim.autocare.databinding.ActivityVehicleDetailBinding;
import tn.isim.autocare.databinding.ItemCategoryStatBinding;
import tn.isim.autocare.util.CostCalculator;
import tn.isim.autocare.util.InputValidator;
import tn.isim.autocare.util.IntentHelper;
import tn.isim.autocare.util.InterventionTypes;
import tn.isim.autocare.util.Money;
import tn.isim.autocare.util.Prefs;
import tn.isim.autocare.viewmodel.VehicleViewModel;


public class VehicleDetailActivity extends AppCompatActivity {
    public static final String EXTRA_VEHICLE_ID = "tn.isim.autocare.VEHICLE_ID";

    private ActivityVehicleDetailBinding binding;
    private VehicleViewModel viewModel;
    private final List<ItemCategoryStatBinding> categoryRows = new ArrayList<>();
    private Vehicle vehicle;
    private List<Intervention> interventions = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityVehicleDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        long vehicleId = getIntent().getLongExtra(EXTRA_VEHICLE_ID, 0);
        if (vehicleId == 0) {
            finish();
            return;
        }
        viewModel = new ViewModelProvider(this).get(VehicleViewModel.class);

        buildCategoryRows();

        viewModel.vehicle(vehicleId).observe(this, v -> {
            if (v == null) { // deleted or unknown id
                finish();
                return;
            }
            vehicle = v;
            showVehicle();
        });
        viewModel.interventions(vehicleId).observe(this, list -> {
            interventions = list;
            showStats();
            showVehicle();
        });

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.toolbar.inflateMenu(R.menu.menu_detail);
        binding.toolbar.setOnMenuItemClickListener(item -> {
            if (vehicle == null) return true;
            if (item.getItemId() == R.id.action_edit) {
                startActivity(new Intent(this, VehicleFormActivity.class)
                        .putExtra(EXTRA_VEHICLE_ID, vehicle.id));
            } else {
                confirmDelete();
            }
            return true;
        });
        binding.add.setOnClickListener(v -> openForm(vehicleId, 0));
        binding.history.setOnClickListener(v -> startActivity(
                new Intent(this, HistoryActivity.class).putExtra(EXTRA_VEHICLE_ID, vehicleId)));
        binding.call.setOnClickListener(v -> IntentHelper.dial(this, garagePhone()));
        binding.share.setOnClickListener(v -> shareSummary());
    }

    private void openForm(long vehicleId, long interventionId) {
        startActivity(new Intent(this, InterventionFormActivity.class)
                .putExtra(EXTRA_VEHICLE_ID, vehicleId)
                .putExtra(InterventionFormActivity.EXTRA_INTERVENTION_ID, interventionId));
    }


    private void buildCategoryRows() {
        for (int nameRes : Labels.CATEGORY_NAMES) {
            ItemCategoryStatBinding row =
                    ItemCategoryStatBinding.inflate(getLayoutInflater(), binding.categoryRows, true);
            row.label.setText(nameRes);
            categoryRows.add(row);
        }
    }

    private void showVehicle() {
        if (vehicle == null) return;
        binding.toolbar.setTitle(getString(R.string.vehicle_title, vehicle.brand, vehicle.model));
        binding.info.setText(getString(R.string.vehicle_subtitle,
                vehicle.plate, vehicle.year, vehicle.mileage));
        binding.garage.setText(vehicle.garageName.isEmpty() && vehicle.garagePhone.isEmpty()
                ? getString(R.string.no_garage)
                : getString(R.string.usual_garage_line, vehicle.garageName, vehicle.garagePhone));
    }


    private void showStats() {
        List<Long> costs = new ArrayList<>();
        List<Integer> types = new ArrayList<>();
        for (Intervention i : interventions) {
            costs.add(i.costMillimes);
            types.add(i.type);
        }
        long total = CostCalculator.total(costs);
        binding.total.setText(getString(R.string.money, Money.format(total)));
        binding.statCount.setText(String.valueOf(interventions.size()));
        binding.statAverage.setText(Money.format(CostCalculator.average(costs)));
        // The list is sorted by date, newest first.
        binding.statLast.setText(interventions.isEmpty()
                ? getString(R.string.dash) : Labels.date(interventions.get(0).dateMillis));

        long[] byCategory = CostCalculator.totalsByCategory(types, costs);
        for (int c = 0; c < categoryRows.size(); c++) {
            int percent = total == 0 ? 0 : (int) (byCategory[c] * 100 / total);
            categoryRows.get(c).amount.setText(
                    getString(R.string.money, Money.format(byCategory[c])));
            categoryRows.get(c).bar.setProgressCompat(percent, true);
        }
    }


    private String garagePhone() {
        if (vehicle != null && InputValidator.isPhone(vehicle.garagePhone)) {
            return vehicle.garagePhone;
        }
        for (Intervention i : interventions) {
            if (InputValidator.isPhone(i.garagePhone)) return i.garagePhone;
        }
        return "";
    }

    private void shareSummary() {
        if (vehicle == null) return;
        String title = getString(R.string.vehicle_title, vehicle.brand, vehicle.model);
        StringBuilder text = new StringBuilder(title).append('\n')
                .append(getString(R.string.vehicle_subtitle,
                        vehicle.plate, vehicle.year, vehicle.mileage))
                .append("\n\n");
        List<Long> costs = new ArrayList<>();
        for (Intervention i : interventions) {
            costs.add(i.costMillimes);
            text.append(getString(R.string.share_item, Labels.date(i.dateMillis),
                    Labels.type(this, i.type), i.mileage, Money.format(i.costMillimes)))
                    .append('\n');
            if (!i.notes.isEmpty()) text.append("   ").append(i.notes).append('\n');
            String garage = Labels.garage(this, i.garageName, i.garagePhone);
            if (!garage.isEmpty()) text.append("   ").append(garage).append('\n');
            if (i.type == InterventionTypes.DIAGNOSTIC && i.result != InterventionTypes.RESULT_NONE) {
                text.append("   ").append(getString(R.string.result_line,
                        Labels.result(this, i.result))).append('\n');
            }
        }
        text.append('\n').append(getString(R.string.stats_line, interventions.size(),
                Money.format(CostCalculator.average(costs)))).append('\n')
                .append(getString(R.string.share_total, Money.format(CostCalculator.total(costs))));
        String name = new Prefs(this).getUserName();
        if (!name.isEmpty()) text.append('\n').append(getString(R.string.share_owner, name));
        IntentHelper.share(this, title, text.toString());
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_vehicle)
                .setMessage(R.string.delete_vehicle_confirm)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, w) -> viewModel.delete(vehicle, ok -> {
                    Toast.makeText(this, ok ? R.string.delete_success : R.string.delete_error,
                            Toast.LENGTH_SHORT).show();
                }))
                .show();
    }
}
