package tn.isim.autocare.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import tn.isim.autocare.data.entity.Intervention;
import tn.isim.autocare.data.entity.Vehicle;
import tn.isim.autocare.data.model.VehicleSummary;

@Dao
public interface AutoCareDao {


    @Query("SELECT v.*, COALESCE(SUM(i.costMillimes), 0) AS totalMillimes, "
            + "COUNT(i.id) AS interventionCount "
            + "FROM vehicles v LEFT JOIN interventions i ON i.vehicleId = v.id "
            + "WHERE v.ownerEmail = :owner "
            + "AND (v.brand || ' ' || v.model || ' ' || v.plate) LIKE '%' || :search || '%' "
            + "GROUP BY v.id "
            + "ORDER BY CASE WHEN :sort = 1 THEN COALESCE(SUM(i.costMillimes), 0) END DESC, "
            + "CASE WHEN :sort = 2 THEN v.mileage END DESC, "
            + "v.brand COLLATE NOCASE, v.model COLLATE NOCASE")
    LiveData<List<VehicleSummary>> observeVehicles(String owner, String search, int sort);


    @Query("SELECT * FROM vehicles WHERE id = :id AND ownerEmail = :owner")
    LiveData<Vehicle> observeVehicle(long id, String owner);

    @Query("SELECT i.* FROM interventions i JOIN vehicles v ON v.id = i.vehicleId "
            + "WHERE i.vehicleId = :vehicleId AND v.ownerEmail = :owner "
            + "ORDER BY i.dateMillis DESC, i.id DESC")
    LiveData<List<Intervention>> observeInterventions(long vehicleId, String owner);

    @Query("SELECT i.* FROM interventions i JOIN vehicles v ON v.id = i.vehicleId "
            + "WHERE i.id = :id AND v.ownerEmail = :owner")
    LiveData<Intervention> observeIntervention(long id, String owner);

    @Query("SELECT COUNT(*) FROM vehicles WHERE id = :vehicleId AND ownerEmail = :owner")
    int countOwned(long vehicleId, String owner);

    @Query("SELECT COUNT(*) FROM interventions i JOIN vehicles v ON v.id = i.vehicleId "
            + "WHERE i.id = :id AND v.ownerEmail = :owner")
    int countOwnedIntervention(long id, String owner);

    @Insert
    long insertVehicle(Vehicle vehicle);


    @Update
    void updateVehicle(Vehicle vehicle);

    @Delete
    void deleteVehicle(Vehicle vehicle);

    @Insert
    long insertIntervention(Intervention intervention);

    @Update
    void updateIntervention(Intervention intervention);

    @Delete
    void deleteIntervention(Intervention intervention);


    @Query("UPDATE vehicles SET mileage = :mileage WHERE id = :vehicleId AND mileage < :mileage")
    void raiseMileage(long vehicleId, int mileage);


    @Query("UPDATE vehicles SET ownerEmail = :owner WHERE ownerEmail = ''")
    void adoptOrphans(String owner);
}
