package tn.isim.autocare.data.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;


@Entity(tableName = "interventions",
        foreignKeys = @ForeignKey(entity = Vehicle.class,
                parentColumns = "id",
                childColumns = "vehicleId",
                onDelete = ForeignKey.CASCADE),
        indices = @Index("vehicleId"))
public class Intervention {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long vehicleId;

    public int type;
    public long dateMillis;
    public int mileage;

    public long costMillimes;

    @NonNull public String notes = "";

    @NonNull @ColumnInfo(defaultValue = "''") public String garageName = "";
    @NonNull @ColumnInfo(defaultValue = "''") public String garagePhone = "";

    @ColumnInfo(defaultValue = "0") public int result;
}
