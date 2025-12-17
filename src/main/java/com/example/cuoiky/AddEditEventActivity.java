package com.example.cuoiky;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.Calendar;

public class AddEditEventActivity extends AppCompatActivity {
    private EditText editTextTitle;
    private EditText editTextDescription;
    private EditText editTextLocation;
    private EditText editTextDateTime;
    private CheckBox checkBoxReminder;
    private CheckBox checkBoxSendEmail;
    private RadioGroup radioGroupEmailMode;
    private RadioButton radioOpenGmail;
    private RadioButton radioAutoSend;
    private Button buttonSave;
    private DatabaseHelper dbHelper;
    private Event event;
    private boolean isEditMode = false;
    private Calendar selectedDateTime = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_event);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Thêm sự kiện");
        }

        dbHelper = new DatabaseHelper(this);
        initViews();

        // Kiểm tra xem có phải chế độ chỉnh sửa không
        long eventId = getIntent().getLongExtra("EVENT_ID", -1);
        if (eventId != -1) {
            isEditMode = true;
            event = dbHelper.getEvent(eventId);
            if (event != null) {
                loadEventData();
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle("Sửa sự kiện");
                }
            }
        }

        editTextDateTime.setOnClickListener(v -> showDateTimePicker());
        buttonSave.setOnClickListener(v -> saveEvent());
    }

    private void initViews() {
        editTextTitle = findViewById(R.id.editTextTitle);
        editTextDescription = findViewById(R.id.editTextDescription);
        editTextLocation = findViewById(R.id.editTextLocation);
        editTextDateTime = findViewById(R.id.editTextDateTime);
        checkBoxReminder = findViewById(R.id.checkBoxReminder);
        checkBoxSendEmail = findViewById(R.id.checkBoxSendEmail);
        radioGroupEmailMode = findViewById(R.id.radioGroupEmailMode);
        radioOpenGmail = findViewById(R.id.radioOpenGmail);
        radioAutoSend = findViewById(R.id.radioAutoSend);
        buttonSave = findViewById(R.id.buttonSave);
        
        // Ẩn/hiện radio group dựa trên checkbox
        checkBoxSendEmail.setOnCheckedChangeListener((buttonView, isChecked) -> {
            radioGroupEmailMode.setVisibility(isChecked ? android.view.View.VISIBLE : android.view.View.GONE);
        });
        radioGroupEmailMode.setVisibility(checkBoxSendEmail.isChecked() ? android.view.View.VISIBLE : android.view.View.GONE);
    }

    private void loadEventData() {
        editTextTitle.setText(event.getTitle());
        editTextDescription.setText(event.getDescription());
        editTextLocation.setText(event.getLocation());
        checkBoxReminder.setChecked(event.isReminderSet());
        
        selectedDateTime.setTimeInMillis(event.getDateTime());
        updateDateTimeDisplay();
    }

    private void showDateTimePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedDateTime.set(Calendar.YEAR, year);
                    selectedDateTime.set(Calendar.MONTH, month);
                    selectedDateTime.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    showTimePicker();
                },
                selectedDateTime.get(Calendar.YEAR),
                selectedDateTime.get(Calendar.MONTH),
                selectedDateTime.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void showTimePicker() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    selectedDateTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    selectedDateTime.set(Calendar.MINUTE, minute);
                    updateDateTimeDisplay();
                },
                selectedDateTime.get(Calendar.HOUR_OF_DAY),
                selectedDateTime.get(Calendar.MINUTE),
                true
        );
        timePickerDialog.show();
    }

    private void updateDateTimeDisplay() {
        String dateTimeStr = android.text.format.DateFormat.format(
                "dd/MM/yyyy HH:mm", selectedDateTime).toString();
        editTextDateTime.setText(dateTimeStr);
    }

    private void saveEvent() {
        String title = editTextTitle.getText().toString().trim();
        if (title.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập tiêu đề", Toast.LENGTH_SHORT).show();
            return;
        }

        String description = editTextDescription.getText().toString().trim();
        String location = editTextLocation.getText().toString().trim();
        boolean reminderSet = checkBoxReminder.isChecked();
        long dateTime = selectedDateTime.getTimeInMillis();

        if (isEditMode && event != null) {
            // Hủy reminder cũ trước khi cập nhật
            if (event.isReminderSet()) {
                NotificationHelper.cancelNotification(this, event.getId());
            }
            
            event.setTitle(title);
            event.setDescription(description);
            event.setLocation(location);
            event.setDateTime(dateTime);
            event.setReminderSet(reminderSet);
            dbHelper.updateEvent(event);
            Toast.makeText(this, "Đã cập nhật sự kiện", Toast.LENGTH_SHORT).show();
        } else {
            Event newEvent = new Event(title, description, dateTime, location, reminderSet);
            long id = dbHelper.addEvent(newEvent);
            event = new Event(id, title, description, dateTime, location, reminderSet);
            Toast.makeText(this, "Đã thêm sự kiện", Toast.LENGTH_SHORT).show();
        }

        // Đặt lại reminder nếu được chọn
        if (reminderSet) {
            NotificationHelper.scheduleNotification(this, event);
        }

        // Gửi email nếu được chọn
        boolean sendEmail = checkBoxSendEmail.isChecked();
        if (sendEmail) {
            try {
                boolean isAutoSend = radioAutoSend.isChecked();
                if (isAutoSend) {
                    // Chế độ tự động gửi - gửi email tự động trong nền qua Gmail API
                    AutoEmailHelper.sendEventEmailBackground(this, event);
                } else {
                    // Chế độ mở Gmail app - người dùng có thể chọn người nhận
                    EmailHelper.sendEventEmail(this, event);
                    Toast.makeText(this, "Đã mở Gmail để gửi thông tin sự kiện", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, "Không thể gửi email. Vui lòng thử lại sau", Toast.LENGTH_SHORT).show();
            }
        }

        Intent resultIntent = new Intent();
        setResult(RESULT_OK, resultIntent);
        finish();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

