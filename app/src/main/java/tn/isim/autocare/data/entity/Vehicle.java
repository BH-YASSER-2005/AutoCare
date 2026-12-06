package tn.isim.autocare.data.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;


@Entity(tableName = "vehicles")
public class Vehicle {
    @PrimaryKey(autoGenerate = true)
    public long id;
    @NonNull @ColumnInfo(defaultValue = "''") public String ownerEmail = "";
    @NonNull public String brand = "";
    @NonNull public String model = "";
    @NonNull public String plate = "";
    public int year;
    public int mileage;
    @NonNull public String garageName = "";
    @NonNull public String garagePhone = "";
}
