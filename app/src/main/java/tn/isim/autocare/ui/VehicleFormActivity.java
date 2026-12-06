package tn.isim.autocare.ui;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;

import tn.isim.autocare.R;
import tn.isim.autocare.data.entity.Vehicle;
import tn.isim.autocare.databinding.ActivityVehicleFormBinding;
import tn.isim.autocare.util.InputValidator;
import tn.isim.autocare.util.MileageRules;
import tn.isim.autocare.viewmodel.VehicleViewModel;


public class VehicleFormActivity extends AppCompatActivity {
    private static final String STATE_LOADED = "loaded";

    private ActivityVehicleFormBinding binding;
    private long vehicleId;
    private boolean loaded;
    private int minMileage;
    private VehicleViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityVehicleFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        vehicleId = getIntent().getLongExtra(VehicleDetailActivity.EXTRA_VEHICLE_ID, 0);
        loaded = savedInstanceState != null && savedInstanceState.getBoolean(STATE_LOADED);
        viewModel = new ViewModelProvider(this).get(VehicleViewModel.class);

        binding.toolbar.setTitle(vehicleId == 0 ? R.string.add_vehicle : R.string.edit_vehicle);
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        if (vehicleId != 0) {
            binding.save.setEnabled(loaded);
            viewModel.vehicle(vehicleId).observe(this, v -> {
                if (v == null) return;
                if (!loaded) fill(v);
                loaded = true;
                binding.save.setEnabled(true);
            });
        }

        if (vehicleId != 0) {
            viewModel.interventions(vehicleId).observe(this,
                    list -> minMileage = MileageRules.highest(list));
        }

        binding.save.setOnClickListener(view -> {
            Vehicle v = read();
            if (v == null) return;
            binding.save.setEnabled(false); // prevents a double insert
            viewModel.save(v, ok -> {
                if (ok) {
                    Toast.makeText(this, R.string.save_success, Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    binding.save.setEnabled(true);
                    Toast.makeText(this, R.string.save_error, Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle out) {
        super.onSaveInstanceState(out);
        out.putBoolean(STATE_LOADED, loaded);
    }

    private void fill(Vehicle v) {
        binding.brand.setText(v.brand);
        binding.model.setText(v.model);
        binding.plate.setText(v.plate);
        binding.year.setText(String.valueOf(v.year));
        binding.mileage.setText(String.valueOf(v.mileage));
        binding.garageName.setText(v.garageName);
        binding.garagePhone.setText(v.garagePhone);
    }

    private static String text(EditText field) {
        return field.getText().toString().trim();
    }

    private boolean check(TextInputLayout layout, boolean valid, int message) {
        layout.setError(valid ? null : getString(message));
        return valid;
    }

    /** Returns null and shows the errors if the input is invalid. */
    private Vehicle read() {
        int maxYear = Calendar.getInstance().get(Calendar.YEAR) + 1;
        int year = InputValidator.parseInRange(text(binding.year), InputValidator.MIN_YEAR, maxYear);
        int mileage = InputValidator.parseInRange(text(binding.mileage), 0, InputValidator.MAX_MILEAGE);
        String phone = text(binding.garagePhone);

        boolean ok = check(binding.brandLayout, !text(binding.brand).isEmpty(), R.string.error_required);
        ok &= check(binding.modelLayout, !text(binding.model).isEmpty(), R.string.error_required);
        ok &= check(binding.plateLayout, !text(binding.plate).isEmpty(), R.string.error_required);
        ok &= check(binding.yearLayout, year != -1, R.string.error_year);
        ok &= check(binding.mileageLayout, mileage != -1, R.string.error_mileage);
        if (mileage != -1 && mileage < minMileage) {
            binding.mileageLayout.setError(getString(R.string.error_vehicle_mileage_low, minMileage));
            ok = false;
        }
        ok &= check(binding.garagePhoneLayout,
                phone.isEmpty() || InputValidator.isPhone(phone), R.string.error_phone);
        if (!ok) return null;

        Vehicle v = new Vehicle();
        v.id = vehicleId;
        v.brand = text(binding.brand);
        v.model = text(binding.model);
        v.plate = text(binding.plate);
        v.year = year;
        v.mileage = mileage;
        v.garageName = text(binding.garageName);
        v.garagePhone = phone;
        return v;
    }
}
