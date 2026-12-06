package tn.isim.autocare.ui;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import tn.isim.autocare.R;
import tn.isim.autocare.data.repository.AuthRepository;
import tn.isim.autocare.databinding.ActivitySettingsBinding;
import tn.isim.autocare.util.Prefs;

public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivitySettingsBinding binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Prefs prefs = new Prefs(this);
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.userName.setText(prefs.getUserName());
        binding.saveName.setOnClickListener(v -> {
            prefs.setUserName(String.valueOf(binding.userName.getText()).trim());
            Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show();
        });

        int[] sortIds = {R.id.sortName, R.id.sortCost, R.id.sortMileage};
        int sort = prefs.getSort();
        binding.sortGroup.check(sortIds[sort >= 0 && sort < sortIds.length ? sort : 0]);
        binding.sortGroup.setOnCheckedChangeListener((group, id) -> {
            for (int i = 0; i < sortIds.length; i++) {
                if (sortIds[i] == id) prefs.setSort(i);
            }
        });

        AuthRepository auth = new AuthRepository(this);
        binding.account.setText(getString(R.string.signed_in_as, auth.currentEmail()));
        binding.logout.setOnClickListener(v -> new MaterialAlertDialogBuilder(this)
                .setMessage(R.string.log_out_confirm)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.log_out, (d, w) -> {
                    auth.logout();
                    Navigation.startFresh(this, WelcomeActivity.class);
                })
                .show());

        binding.darkTheme.setChecked(prefs.isDarkTheme());
        binding.darkTheme.setOnCheckedChangeListener((button, checked) -> {
            prefs.setDarkTheme(checked);
            Prefs.applyTheme(checked);
        });
    }
}
