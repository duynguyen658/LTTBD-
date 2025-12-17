package com.example.cuoiky;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private RecyclerView recyclerViewEvents;
    private EventAdapter eventAdapter;
    private DatabaseHelper dbHelper;
    private List<Event> eventList;
    private FloatingActionButton fabAddEvent;
    private boolean isMultiSelectMode = false;
    private List<Long> selectedEventIds = new ArrayList<>();

    private ActivityResultLauncher<Intent> addEditEventLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    loadEvents();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Kiểm tra đăng nhập
        if (!AuthHelper.isLoggedIn(this)) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        
        // Hiển thị tên người dùng trên toolbar
        String userName = AuthHelper.getUserName(this);
        if (userName != null && getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Xin chào, " + userName);
        }

        dbHelper = new DatabaseHelper(this);
        initViews();
        setupRecyclerView();
        loadEvents();
    }

    private void initViews() {
        recyclerViewEvents = findViewById(R.id.recyclerViewEvents);
        fabAddEvent = findViewById(R.id.fabAddEvent);
        
        fabAddEvent.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditEventActivity.class);
            addEditEventLauncher.launch(intent);
        });
    }

    private void setupRecyclerView() {
        eventAdapter = new EventAdapter(eventList, isMultiSelectMode, selectedEventIds, new EventAdapter.OnEventClickListener() {
            @Override
            public void onEventClick(Event event) {
                if (isMultiSelectMode) {
                    // Chế độ chọn nhiều: toggle selection
                    toggleEventSelection(event);
                } else {
                    // Chế độ bình thường: mở màn hình chỉnh sửa
                    showEventOptionsDialog(event);
                }
            }

            @Override
            public void onEventLongClick(Event event) {
                if (!isMultiSelectMode) {
                    // Hiển thị dialog xóa
                    showDeleteDialog(event);
                }
            }
        });
        eventAdapter.setMultiSelectMode(isMultiSelectMode);

        recyclerViewEvents.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewEvents.setAdapter(eventAdapter);
    }
    
    private void toggleEventSelection(Event event) {
        if (selectedEventIds.contains(event.getId())) {
            selectedEventIds.remove(event.getId());
        } else {
            selectedEventIds.add(event.getId());
        }
        eventAdapter.notifyDataSetChanged();
        updateToolbarTitle();
    }
    
    private void showEventOptionsDialog(Event event) {
        String[] options = {"Chỉnh sửa", "Gửi email", "Xóa"};
        new AlertDialog.Builder(this)
                .setTitle(event.getTitle())
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0: // Chỉnh sửa
                            Intent intent = new Intent(MainActivity.this, AddEditEventActivity.class);
                            intent.putExtra("EVENT_ID", event.getId());
                            addEditEventLauncher.launch(intent);
                            break;
                        case 1: // Gửi email
                            EmailHelper.sendEventEmail(this, event);
                            break;
                        case 2: // Xóa
                            showDeleteDialog(event);
                            break;
                    }
                })
                .show();
    }
    
    private void updateToolbarTitle() {
        if (getSupportActionBar() != null) {
            if (isMultiSelectMode) {
                int count = selectedEventIds.size();
                getSupportActionBar().setTitle("Đã chọn: " + count);
            } else {
                String userName = AuthHelper.getUserName(this);
                if (userName != null) {
                    getSupportActionBar().setTitle("Xin chào, " + userName);
                } else {
                    getSupportActionBar().setTitle("Quản lý sự kiện");
                }
            }
        }
    }

    private void loadEvents() {
        eventList = dbHelper.getAllEvents();
        eventAdapter.updateEvents(eventList);
        
        if (eventList.isEmpty()) {
            Toast.makeText(this, "Chưa có sự kiện nào. Hãy thêm sự kiện mới!", Toast.LENGTH_SHORT).show();
        }
    }

    private void showDeleteDialog(Event event) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa sự kiện")
                .setMessage("Bạn có chắc chắn muốn xóa sự kiện \"" + event.getTitle() + "\"?")
                .setPositiveButton("Xóa", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (event.isReminderSet()) {
                            NotificationHelper.cancelNotification(MainActivity.this, event.getId());
                        }
                        dbHelper.deleteEvent(event.getId());
                        Toast.makeText(MainActivity.this, "Đã xóa sự kiện", Toast.LENGTH_SHORT).show();
                        loadEvents();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.menu_refresh) {
            loadEvents();
            return true;
        } else if (itemId == R.id.menu_select_mode) {
            toggleMultiSelectMode();
            return true;
        } else if (itemId == R.id.menu_delete_selected) {
            deleteSelectedEvents();
            return true;
        } else if (itemId == R.id.menu_send_selected_email) {
            sendSelectedEventsEmail();
            return true;
        } else if (itemId == R.id.menu_logout) {
            showLogoutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    
    private void showFilterMenu(MenuItem item) {
        // Sử dụng toolbar để hiển thị popup menu
        Toolbar toolbar = findViewById(R.id.toolbar);
        View menuItemView = toolbar != null ? toolbar : findViewById(android.R.id.content);
        PopupMenu popupMenu = new PopupMenu(this, menuItemView);
        popupMenu.getMenuInflater().inflate(R.menu.menu_filter, popupMenu.getMenu());
        
        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem menuItem) {
                int itemId = menuItem.getItemId();
                if (itemId == R.id.menu_delete_selected) {
                    deleteSelectedEvents();
                    return true;
                } else if (itemId == R.id.menu_send_selected_email) {
                    sendSelectedEventsEmail();
                    return true;
                }
                return false;
            }
        });
        
        popupMenu.show();
    }
    
    private void deleteSelectedEvents() {
        if (selectedEventIds.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn ít nhất một sự kiện", Toast.LENGTH_SHORT).show();
            return;
        }
        
        new AlertDialog.Builder(this)
                .setTitle("Xóa sự kiện đã chọn")
                .setMessage("Bạn có chắc chắn muốn xóa " + selectedEventIds.size() + " sự kiện đã chọn?")
                .setPositiveButton("Xóa", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // Hủy notifications cho các sự kiện đã chọn
                        for (Long id : selectedEventIds) {
                            Event event = dbHelper.getEvent(id);
                            if (event != null && event.isReminderSet()) {
                                NotificationHelper.cancelNotification(MainActivity.this, id);
                            }
                        }
                        
                        dbHelper.deleteEvents(selectedEventIds);
                        Toast.makeText(MainActivity.this, "Đã xóa " + selectedEventIds.size() + " sự kiện", Toast.LENGTH_SHORT).show();
                        selectedEventIds.clear();
                        loadEvents();
                        toggleMultiSelectMode(); // Tắt chế độ chọn nhiều
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
    
    private void sendSelectedEventsEmail() {
        if (selectedEventIds.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn ít nhất một sự kiện", Toast.LENGTH_SHORT).show();
            return;
        }
        
        List<Event> selectedEvents = new ArrayList<>();
        for (Long id : selectedEventIds) {
            Event event = dbHelper.getEvent(id);
            if (event != null) {
                selectedEvents.add(event);
            }
        }
        
        if (!selectedEvents.isEmpty()) {
            EmailHelper.sendAllEventsEmail(this, selectedEvents);
        }
    }
    
    private void toggleMultiSelectMode() {
        isMultiSelectMode = !isMultiSelectMode;
        selectedEventIds.clear();
        
        if (isMultiSelectMode) {
            // Hiển thị nút xóa và gửi email cho các item đã chọn
            invalidateOptionsMenu();
        } else {
            invalidateOptionsMenu();
        }
        
        eventAdapter.setMultiSelectMode(isMultiSelectMode);
        eventAdapter.notifyDataSetChanged();
        updateToolbarTitle();
    }
    
    private void showDeleteAllDialog() {
        if (eventList == null || eventList.isEmpty()) {
            Toast.makeText(this, "Không có sự kiện nào để xóa", Toast.LENGTH_SHORT).show();
            return;
        }
        
        new AlertDialog.Builder(this)
                .setTitle("Xóa tất cả sự kiện")
                .setMessage("Bạn có chắc chắn muốn xóa tất cả " + eventList.size() + " sự kiện?")
                .setPositiveButton("Xóa tất cả", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // Hủy tất cả notifications
                        for (Event event : eventList) {
                            if (event.isReminderSet()) {
                                NotificationHelper.cancelNotification(MainActivity.this, event.getId());
                            }
                        }
                        
                        dbHelper.deleteAllEvents();
                        Toast.makeText(MainActivity.this, "Đã xóa tất cả sự kiện", Toast.LENGTH_SHORT).show();
                        loadEvents();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
    
    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        MenuItem selectModeItem = menu.findItem(R.id.menu_select_mode);
        MenuItem deleteSelectedItem = menu.findItem(R.id.menu_delete_selected);
        MenuItem sendSelectedEmailItem = menu.findItem(R.id.menu_send_selected_email);
        
        if (isMultiSelectMode) {
            if (selectModeItem != null) {
                selectModeItem.setTitle("Hủy chọn");
            }
            // Thêm menu items cho chế độ chọn nhiều
            if (deleteSelectedItem == null) {
                menu.add(0, R.id.menu_delete_selected, 0, "Xóa đã chọn")
                        .setIcon(android.R.drawable.ic_menu_delete)
                        .setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);
            }
            if (sendSelectedEmailItem == null) {
                menu.add(0, R.id.menu_send_selected_email, 0, "Gửi email đã chọn")
                        .setIcon(android.R.drawable.ic_dialog_email)
                        .setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);
            }
        } else {
            if (selectModeItem != null) {
                selectModeItem.setTitle("Chọn nhiều");
            }
            if (deleteSelectedItem != null) {
                menu.removeItem(R.id.menu_delete_selected);
            }
            if (sendSelectedEmailItem != null) {
                menu.removeItem(R.id.menu_send_selected_email);
            }
        }
        return super.onPrepareOptionsMenu(menu);
    }
    
    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Đăng xuất")
                .setMessage("Bạn có chắc chắn muốn đăng xuất?")
                .setPositiveButton("Đăng xuất", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        AuthHelper.logout(MainActivity.this);
                        com.google.android.gms.auth.api.signin.GoogleSignIn.getClient(
                                MainActivity.this,
                                new com.google.android.gms.auth.api.signin.GoogleSignInOptions.Builder(
                                        com.google.android.gms.auth.api.signin.GoogleSignInOptions.DEFAULT_SIGN_IN
                                ).build()
                        ).signOut();
                        
                        startActivity(new Intent(MainActivity.this, LoginActivity.class));
                        finish();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadEvents();
    }
}
