package tn.isim.autocare.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import tn.isim.autocare.data.entity.Intervention;
import tn.isim.autocare.data.entity.Vehicle;
import tn.isim.autocare.data.repository.AutoCareRepository;

public class InterventionViewModel extends AndroidViewModel {
    private final AutoCareRepository repo;
    private LiveData<Intervention> intervention;
    private LiveData<Vehicle> vehicle;
    private LiveData<java.util.List<Intervention>> history;

    public InterventionViewModel(@NonNull Application app) {
        super(app);
        repo = new AutoCareRepository(app);
    }

    public LiveData<Intervention> intervention(long id) {
        if (intervention == null) intervention = repo.intervention(id);
        return intervention;
    }

    /** The vehicle the intervention belongs to (used to suggest its garage). */
    public LiveData<Vehicle> vehicle(long id) {
        if (vehicle == null) vehicle = repo.vehicle(id);
        return vehicle;
    }

    /** All interventions of the vehicle (used to check mileage consistency). */
    public LiveData<java.util.List<Intervention>> interventions(long vehicleId) {
        if (history == null) history = repo.interventions(vehicleId);
        return history;
    }

    public void save(Intervention i, AutoCareRepository.Callback cb) {
        repo.saveIntervention(i, cb);
    }

    public void delete(Intervention i, AutoCareRepository.Callback cb) {
        repo.deleteIntervention(i, cb);
    }
}
