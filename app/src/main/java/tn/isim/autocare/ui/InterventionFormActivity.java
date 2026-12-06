package tn.isim.autocare.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.Calendar;

import tn.isim.autocare.R;
import tn.isim.autocare.data.entity.Intervention;
import tn.isim.autocare.databinding.ActivityInterventionFormBinding;
import tn.isim.autocare.util.InputValidator;
import tn.isim.autocare.util.MileageRules;
import tn.isim.autocare.util.InterventionTypes;
import tn.isim.autocare.util.Money;
import tn.isim.autocare.viewmodel.InterventionViewModel;


public class InterventionFormActivity extends AppCompatActivity {
    public static final String EXTRA_INTERVENTION_ID = "tn.isim.autocare.INTERVENTION_ID";
    private static final String STATE_DATE = "date";
    private static final String STATE_LOADED = "loaded";

    private ActivityInterventionFormBinding binding;
    private InterventionViewModel viewModel;
    private long vehicleId;
    private long interventionId;
    private long dateMillis;
    private boolean loaded;
    private boolean garageSuggested;
    private Intervention existing;
    private java.util.List<Intervention> history = new java.util.ArrayList<>();
    private tn.isim.autocare.data.entity.Vehicle usualGarage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityInterventionFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        vehicleId = getIntent().getLongExtra(VehicleDetailActivity.EXTRA_VEHICLE_ID, 0);
        interventionId = getIntent().getLongExtra(EXTRA_INTERVENTION_ID, 0);
        if (vehicleId == 0) {
            finish();
            return;
        }

        dateMillis = savedInstanceState == null
                ? System.currentTimeMillis() : savedInstanceState.getLong(STATE_DATE);
        loaded = savedInstanceState != null && savedInstanceState.getBoolean(STATE_LOADED);
        viewModel = new ViewModelProvider(this).get(InterventionViewModel.class);

        binding.toolbar.setTitle(interventionId == 0
                ? R.string.add_intervention : R.string.edit_intervention);
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        showDate();


        binding.type.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                showResultBlock();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        if (interventionId != 0) {
            binding.save.setEnabled(loaded);
            binding.delete.setVisibility(View.VISIBLE);
            viewModel.intervention(interventionId).observe(this, i -> {
                if (i == null) return;
                existing = i;
                if (!loaded) fill(i);
                loaded = true;
                binding.save.setEnabled(true);
            });
        } else if (savedInstanceState == null) {
            // New intervention: suggest the garage already saved on the vehicle.
            viewModel.vehicle(vehicleId).observe(this, v -> {
                if (v == null || garageSuggested) return;
                garageSuggested = true;
                binding.garageName.setText(v.garageName);
                binding.garagePhone.setText(v.garagePhone);
            });
        }

        viewModel.interventions(vehicleId).observe(this, list -> history = list);
        viewModel.vehicle(vehicleId).observe(this, v -> {
            if (v == null) { finish(); return; }
            usualGarage = v;
        });


        binding.useUsualGarage.setOnClickListener(v -> {
            if (usualGarage == null) return;
            binding.garageName.setText(usualGarage.garageName);
            binding.garagePhone.setText(usualGarage.garagePhone);
        });
        binding.date.setOnClickListener(v -> pickDate());
        binding.save.setOnClickListener(v -> save());
        binding.delete.setOnClickListener(v -> confirmDelete());
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle out) {
        super.onSaveInstanceState(out);
        out.putLong(STATE_DATE, dateMillis);
        out.putBoolean(STATE_LOADED, loaded);
    }

    private void fill(Intervention i) {
        binding.type.setSelection(i.type);
        binding.mileage.setText(String.valueOf(i.mileage));
        binding.cost.setText(Money.toInput(i.costMillimes));
        binding.notes.setText(i.notes);
        binding.garageName.setText(i.garageName);
        binding.garagePhone.setText(i.garagePhone);
        binding.resultGroup.check(resultViewId(i.result));
        dateMillis = i.dateMillis;
        showDate();
        showResultBlock();
    }

    private boolean isDiagnostic() {
        return binding.type.getSelectedItemPosition() == InterventionTypes.DIAGNOSTIC;
    }

    private void showResultBlock() {
        binding.resultBlock.setVisibility(isDiagnostic() ? View.VISIBLE : View.GONE);
    }

    private static int resultViewId(int result) {
        if (result == InterventionTypes.RESULT_WATCH) return R.id.resultWatch;
        if (result == InterventionTypes.RESULT_CRITICAL) return R.id.resultCritical;
        return R.id.resultOk;
    }

    private int selectedResult() {
        int id = binding.resultGroup.getCheckedRadioButtonId();
        if (id == R.id.resultWatch) return InterventionTypes.RESULT_WATCH;
        if (id == R.id.resultCritical) return InterventionTypes.RESULT_CRITICAL;
        return InterventionTypes.RESULT_OK;
    }

    private void showDate() {
        binding.date.setText(getString(R.string.date_value, Labels.date(dateMillis)));
    }

    private void pickDate() {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(dateMillis);
        DatePickerDialog dialog = new DatePickerDialog(this, (picker, year, month, day) -> {
            Calendar chosen = Calendar.getInstance();
            chosen.set(year, month, day, 12, 0, 0);
            dateMillis = chosen.getTimeInMillis();
            showDate();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis()); // no future date
        dialog.show();
    }

    private static String text(EditText field) {
        return String.valueOf(field.getText()).trim();
    }

    private void save() {
        int mileage = InputValidator.parseInRange(
                text(binding.mileage), 0, InputValidator.MAX_MILEAGE);
        long cost = Money.parse(text(binding.cost));
        String phone = text(binding.garagePhone);
        boolean phoneOk = phone.isEmpty() || InputValidator.isPhone(phone);
        binding.mileageLayout.setError(mileage == -1 ? getString(R.string.error_mileage) : null);
        binding.costLayout.setError(cost == -1 ? getString(R.string.error_cost) : null);
        binding.garagePhoneLayout.setError(phoneOk ? null : getString(R.string.error_phone));
        if (mileage == -1 || cost == -1 || !phoneOk) return;
        MileageRules.Check check = MileageRules.checkIntervention(
                history, interventionId, dateMillis, mileage);
        if (check.status != MileageRules.OK) {
            binding.mileageLayout.setError(getString(check.status == MileageRules.TOO_LOW
                    ? R.string.error_mileage_low : R.string.error_mileage_high, check.bound));
            return;
        }

        Intervention i = new Intervention();
        i.id = interventionId;
        i.vehicleId = vehicleId;
        i.type = binding.type.getSelectedItemPosition();
        i.dateMillis = dateMillis;
        i.mileage = mileage;
        i.costMillimes = cost;
        i.notes = text(binding.notes);
        i.garageName = text(binding.garageName);
        i.garagePhone = phone;
        i.result = isDiagnostic() ? selectedResult() : InterventionTypes.RESULT_NONE;
        binding.save.setEnabled(false);
        viewModel.save(i, ok -> {
            if (ok) {
                Toast.makeText(this, R.string.save_success, Toast.LENGTH_SHORT).show();
                finish();
            } else {
                binding.save.setEnabled(true);
                Toast.makeText(this, R.string.save_error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setMessage(R.string.delete_intervention_confirm)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, w) -> {
                    if (existing == null) return;
                    viewModel.delete(existing, ok -> {
                        Toast.makeText(this, ok ? R.string.delete_success : R.string.delete_error,
                                Toast.LENGTH_SHORT).show();
                        if (ok) finish();
                    });
                })
                .show();
    }
}
