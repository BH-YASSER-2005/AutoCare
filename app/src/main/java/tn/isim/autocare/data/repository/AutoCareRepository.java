package tn.isim.autocare.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import tn.isim.autocare.data.dao.AutoCareDao;
import tn.isim.autocare.data.database.AppDatabase;
import tn.isim.autocare.data.entity.Intervention;
import tn.isim.autocare.data.entity.Vehicle;
import tn.isim.autocare.data.model.VehicleSummary;


public class AutoCareRepository {
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private final AppDatabase db;
    private final AutoCareDao dao;
    private final AuthRepository auth;

    public AutoCareRepository(Context context) {
        db = AppDatabase.get(context);
        dao = db.dao();
        auth = new AuthRepository(context);
    }

    public LiveData<List<VehicleSummary>> vehicles(String owner, String search, int sort) {
        return dao.observeVehicles(owner, search, sort);
    }

    public LiveData<Vehicle> vehicle(long id) {
        return dao.observeVehicle(id, auth.currentEmail());
    }

    public LiveData<List<Intervention>> interventions(long vehicleId) {
        return dao.observeInterventions(vehicleId, auth.currentEmail());
    }

    public LiveData<Intervention> intervention(long id) {
        return dao.observeIntervention(id, auth.currentEmail());
    }

    public void adoptOrphans(String owner) {
        IO.execute(() -> dao.adoptOrphans(owner));
    }


    public interface Callback {
        void onDone(boolean success);
    }

    private static void post(Callback cb, boolean ok) {
        if (cb != null) MAIN.post(() -> cb.onDone(ok));
    }

    public void saveVehicle(Vehicle v, Callback cb) {
        final String owner = auth.currentEmail();
        if (owner.isEmpty()) { post(cb, false); return; }
        IO.execute(() -> {
            try {
                db.runInTransaction(() -> {
                    if (v.id == 0) {
                        v.ownerEmail = owner;
                        dao.insertVehicle(v);
                    } else {
                        if (dao.countOwned(v.id, owner) == 0) throw new IllegalStateException();
                        v.ownerEmail = owner;
                        dao.updateVehicle(v);
                    }
                });
                post(cb, true);
            } catch (RuntimeException e) {
                post(cb, false);
            }
        });
    }

    public void deleteVehicle(Vehicle v, Callback cb) {
        final String owner = auth.currentEmail();
        IO.execute(() -> {
            try {
                if (dao.countOwned(v.id, owner) == 0) throw new IllegalStateException();
                dao.deleteVehicle(v);
                post(cb, true);
            } catch (RuntimeException e) {
                post(cb, false);
            }
        });
    }

    public void saveIntervention(Intervention i, Callback cb) {
        final String owner = auth.currentEmail();
        IO.execute(() -> {
            try {
                db.runInTransaction(() -> {
                    if (dao.countOwned(i.vehicleId, owner) == 0) throw new IllegalStateException();
                    if (i.id == 0) {
                        dao.insertIntervention(i);
                    } else {
                        if (dao.countOwnedIntervention(i.id, owner) == 0) {
                            throw new IllegalStateException();
                        }
                        dao.updateIntervention(i);
                    }
                    dao.raiseMileage(i.vehicleId, i.mileage);
                });
                post(cb, true);
            } catch (RuntimeException e) {
                post(cb, false);
            }
        });
    }

    public void deleteIntervention(Intervention i, Callback cb) {
        final String owner = auth.currentEmail();
        IO.execute(() -> {
            try {
                if (dao.countOwnedIntervention(i.id, owner) == 0) throw new IllegalStateException();
                dao.deleteIntervention(i);
                post(cb, true);
            } catch (RuntimeException e) {
                post(cb, false);
            }
        });
    }
}
