package tn.isim.autocare.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

import tn.isim.autocare.data.entity.Intervention;
import tn.isim.autocare.data.entity.Vehicle;
import tn.isim.autocare.data.repository.AutoCareRepository;


public class VehicleViewModel extends AndroidViewModel {
    private final AutoCareRepository repo;
    private LiveData<Vehicle> vehicle;
    private LiveData<List<Intervention>> interventions;

    public VehicleViewModel(@NonNull Application app) {
        super(app);
        repo = new AutoCareRepository(app);
    }

    public LiveData<Vehicle> vehicle(long id) {
        if (vehicle == null) vehicle = repo.vehicle(id);
        return vehicle;
    }

    public LiveData<List<Intervention>> interventions(long vehicleId) {
        if (interventions == null) interventions = repo.interventions(vehicleId);
        return interventions;
    }

    public void save(Vehicle v, AutoCareRepository.Callback cb) {
        repo.saveVehicle(v, cb);
    }

    public void delete(Vehicle v, AutoCareRepository.Callback cb) {
        repo.deleteVehicle(v, cb);
    }
}
