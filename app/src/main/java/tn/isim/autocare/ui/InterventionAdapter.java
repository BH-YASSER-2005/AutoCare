package tn.isim.autocare.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Objects;

import tn.isim.autocare.R;
import tn.isim.autocare.data.entity.Intervention;
import tn.isim.autocare.databinding.ItemInterventionBinding;
import tn.isim.autocare.util.InterventionTypes;
import tn.isim.autocare.util.Money;

public class InterventionAdapter extends ListAdapter<Intervention, InterventionAdapter.Holder> {


    public interface OnInterventionClickListener {
        void onInterventionClick(Intervention intervention);
    }

    private static final DiffUtil.ItemCallback<Intervention> DIFF =
            new DiffUtil.ItemCallback<Intervention>() {
                @Override
                public boolean areItemsTheSame(@NonNull Intervention a, @NonNull Intervention b) {
                    return a.id == b.id;
                }

                @Override
                public boolean areContentsTheSame(@NonNull Intervention a, @NonNull Intervention b) {
                    return a.type == b.type && a.dateMillis == b.dateMillis
                            && a.mileage == b.mileage && a.costMillimes == b.costMillimes
                            && a.result == b.result
                            && Objects.equals(a.notes, b.notes)
                            && Objects.equals(a.garageName, b.garageName)
                            && Objects.equals(a.garagePhone, b.garagePhone);
                }
            };

    private final OnInterventionClickListener listener;

    public InterventionAdapter(OnInterventionClickListener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemInterventionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Intervention i = getItem(position);
        ItemInterventionBinding b = holder.binding;
        Context c = b.getRoot().getContext();
        b.icon.setImageResource(Labels.icon(i.type));
        b.title.setText(Labels.type(c, i.type));
        b.subtitle.setText(c.getString(R.string.intervention_subtitle,
                Labels.date(i.dateMillis), i.mileage));
        b.cost.setText(c.getString(R.string.money, Money.format(i.costMillimes)));
        bindOptional(b.notes, i.notes);
        bindOptional(b.garage, Labels.garage(c, i.garageName, i.garagePhone));

        boolean showResult = i.type == InterventionTypes.DIAGNOSTIC
                && i.result != InterventionTypes.RESULT_NONE;
        if (showResult) {
            int color = Labels.resultColor(c, i.result);
            b.result.setText(c.getString(R.string.result_line, Labels.result(c, i.result)));
            b.result.setTextColor(color);
            // Badge: colored dot + tinted rounded background, readable at a glance.
            b.result.setBackground(Labels.resultBadge(c, color));
            b.result.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    Labels.resultIcon(i.result), 0, 0, 0);
            b.result.setCompoundDrawableTintList(android.content.res.ColorStateList.valueOf(color));
        }

        b.result.setVisibility(showResult ? View.VISIBLE : View.GONE);
        b.getRoot().setOnClickListener(v -> listener.onInterventionClick(i));
    }

    private static void bindOptional(TextView view, String text) {
        view.setText(text);
        view.setVisibility(text.isEmpty() ? View.GONE : View.VISIBLE);
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemInterventionBinding binding;

        Holder(ItemInterventionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
