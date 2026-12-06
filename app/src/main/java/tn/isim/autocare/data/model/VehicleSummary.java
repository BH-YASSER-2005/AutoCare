package tn.isim.autocare.data.model;

import androidx.room.Embedded;

import tn.isim.autocare.data.entity.Vehicle;


public class VehicleSummary {
    @Embedded public Vehicle vehicle;
    public long totalMillimes;
    public int interventionCount;
}
