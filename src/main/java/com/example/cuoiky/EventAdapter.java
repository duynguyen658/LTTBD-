package com.example.cuoiky;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {
    private List<Event> eventList;
    private OnEventClickListener listener;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
    private boolean isMultiSelectMode = false;
    private List<Long> selectedEventIds;

    public interface OnEventClickListener {
        void onEventClick(Event event);
        void onEventLongClick(Event event);
    }

    public EventAdapter(List<Event> eventList, OnEventClickListener listener) {
        this.eventList = eventList;
        this.listener = listener;
        this.selectedEventIds = new ArrayList<>();
    }
    
    public EventAdapter(List<Event> eventList, boolean isMultiSelectMode, List<Long> selectedEventIds, OnEventClickListener listener) {
        this.eventList = eventList;
        this.listener = listener;
        this.isMultiSelectMode = isMultiSelectMode;
        this.selectedEventIds = selectedEventIds != null ? selectedEventIds : new ArrayList<>();
    }
    
    public void setMultiSelectMode(boolean isMultiSelectMode) {
        this.isMultiSelectMode = isMultiSelectMode;
        if (!isMultiSelectMode) {
            selectedEventIds.clear();
        }
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event event = eventList.get(position);
        holder.textViewTitle.setText(event.getTitle());
        
        if (event.getDescription() != null && !event.getDescription().isEmpty()) {
            holder.textViewDescription.setText(event.getDescription());
            holder.textViewDescription.setVisibility(View.VISIBLE);
        } else {
            holder.textViewDescription.setVisibility(View.GONE);
        }

        holder.textViewDateTime.setText(dateFormat.format(event.getDateTime()));
        
        if (event.getLocation() != null && !event.getLocation().isEmpty()) {
            holder.textViewLocation.setText("📍 " + event.getLocation());
            holder.textViewLocation.setVisibility(View.VISIBLE);
        } else {
            holder.textViewLocation.setVisibility(View.GONE);
        }

        if (event.isReminderSet()) {
            holder.textViewReminder.setVisibility(View.VISIBLE);
        } else {
            holder.textViewReminder.setVisibility(View.GONE);
        }

        // Hiển thị checkbox trong chế độ chọn nhiều
        if (isMultiSelectMode) {
            holder.checkBox.setVisibility(View.VISIBLE);
            holder.checkBox.setChecked(selectedEventIds.contains(event.getId()));
        } else {
            holder.checkBox.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEventClick(event);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null && !isMultiSelectMode) {
                listener.onEventLongClick(event);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }

    public void updateEvents(List<Event> newEventList) {
        this.eventList = newEventList;
        notifyDataSetChanged();
    }

    static class EventViewHolder extends RecyclerView.ViewHolder {
        TextView textViewTitle;
        TextView textViewDescription;
        TextView textViewDateTime;
        TextView textViewLocation;
        TextView textViewReminder;
        CheckBox checkBox;

        EventViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewTitle = itemView.findViewById(R.id.textViewTitle);
            textViewDescription = itemView.findViewById(R.id.textViewDescription);
            textViewDateTime = itemView.findViewById(R.id.textViewDateTime);
            textViewLocation = itemView.findViewById(R.id.textViewLocation);
            textViewReminder = itemView.findViewById(R.id.textViewReminder);
            checkBox = itemView.findViewById(R.id.checkBoxSelect);
        }
    }
}

