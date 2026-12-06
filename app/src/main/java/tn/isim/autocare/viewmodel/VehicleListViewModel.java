package tn.isim.autocare.viewmodel;

import android.app.Application;
import android.util.Pair;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import java.util.List;

import tn.isim.autocare.data.model.VehicleSummary;
import tn.isim.autocare.data.repository.AuthRepository;
import tn.isim.autocare.data.repository.AutoCareRepository;

public class VehicleListViewModel extends AndroidViewModel {
    private final MutableLiveData<Pair<String, Integer>> filter = new MutableLiveData<>();
    private final LiveData<List<VehicleSummary>> vehicles;

    public VehicleListViewModel(@NonNull Application app) {
        super(app);
        AutoCareRepository repo = new AutoCareRepository(app);
        AuthRepository auth = new AuthRepository(app);
        String owner = auth.currentEmail();
        if (!owner.isEmpty()) repo.adoptOrphans(owner);
        // A new filter automatically switches to a new database query (for this user only).
        vehicles = Transformations.switchMap(filter,
                f -> repo.vehicles(auth.currentEmail(), f.first, f.second));
    }

    public LiveData<List<VehicleSummary>> getVehicles() {
        return vehicles;
    }

    public void setFilter(String search, int sort) {
        Pair<String, Integer> next = Pair.create(search, sort);
        if (!next.equals(filter.getValue())) filter.setValue(next);
    }
}
