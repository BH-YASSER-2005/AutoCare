package tn.isim.autocare.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Objects;

import tn.isim.autocare.R;
import tn.isim.autocare.data.entity.Vehicle;
import tn.isim.autocare.data.model.VehicleSummary;
import tn.isim.autocare.databinding.ItemVehicleBinding;
import tn.isim.autocare.util.Money;

public class VehicleAdapter extends ListAdapter<VehicleSummary, VehicleAdapter.Holder> {


    public interface OnVehicleClickListener {
        void onVehicleClick(VehicleSummary summary);
    }

    private static final DiffUtil.ItemCallback<VehicleSummary> DIFF =
            new DiffUtil.ItemCallback<VehicleSummary>() {
                @Override
                public boolean areItemsTheSame(@NonNull VehicleSummary a, @NonNull VehicleSummary b) {
                    return a.vehicle.id == b.vehicle.id;
                }

                @Override
                public boolean areContentsTheSame(@NonNull VehicleSummary a, @NonNull VehicleSummary b) {
                    Vehicle x = a.vehicle;
                    Vehicle y = b.vehicle;
                    return a.totalMillimes == b.totalMillimes
                            && a.interventionCount == b.interventionCount
                            && x.mileage == y.mileage
                            && x.year == y.year
                            && Objects.equals(x.brand, y.brand)
                            && Objects.equals(x.model, y.model)
                            && Objects.equals(x.plate, y.plate);
                }
            };

    private final OnVehicleClickListener listener;

    public VehicleAdapter(OnVehicleClickListener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemVehicleBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        VehicleSummary s = getItem(position);
        Context c = holder.binding.getRoot().getContext();
        holder.binding.title.setText(c.getString(R.string.vehicle_title, s.vehicle.brand, s.vehicle.model));
        holder.binding.subtitle.setText(c.getString(R.string.vehicle_subtitle,
                s.vehicle.plate, s.vehicle.year, s.vehicle.mileage));
        holder.binding.total.setText(c.getString(R.string.money, Money.format(s.totalMillimes)));
        holder.binding.count.setText(c.getString(R.string.intervention_count, s.interventionCount));
        holder.binding.getRoot().setOnClickListener(v -> listener.onVehicleClick(s));
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemVehicleBinding binding;

        Holder(ItemVehicleBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
