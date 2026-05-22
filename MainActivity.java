package com.example.taskmanager;

import androidx.appcompat.app.AppCompatActivity;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText editTextTask;
    Button buttonAdd, buttonDelete, buttonEdit;
    ListView listViewTasks;
    DatabaseHelper dbHelper;
    ArrayAdapter<String> adapter;
    ArrayList<String> taskList;
    ArrayList<Integer> taskIds;
    int selectedTaskId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextTask = findViewById(R.id.editTextTask);
        buttonAdd = findViewById(R.id.buttonAdd);
        buttonDelete = findViewById(R.id.buttonDelete);
        buttonEdit = findViewById(R.id.buttonEdit);
        listViewTasks = findViewById(R.id.listViewTasks);


        dbHelper = new DatabaseHelper(this);
        taskList = new ArrayList<>();
        taskIds = new ArrayList<>();

        loadTasks();

        buttonAdd.setOnClickListener(v -> {
            String task = editTextTask.getText().toString().trim();
            if (!task.isEmpty()) {
                dbHelper.addTask(task);
                editTextTask.setText("");
                loadTasks();
            }
        });

        listViewTasks.setOnItemClickListener((parent, view, position, id) -> {
            selectedTaskId = taskIds.get(position);
            Cursor cursor = dbHelper.getAllTasks();
            if (cursor.moveToPosition(position)) {
                String taskDescription = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DESCRIPTION));
                //  EditText for the  task description
                editTextTask.setText(taskDescription);
            }
            cursor.close();
        });

        buttonEdit.setOnClickListener(v -> {
            if (selectedTaskId != -1) {
                String updatedTask = editTextTask.getText().toString().trim();
                if (!updatedTask.isEmpty()) {
                    dbHelper.updateTaskDescription(selectedTaskId, updatedTask);
                    editTextTask.setText("");  // Clear the EditText
                    selectedTaskId = -1;  // Reset the selected task
                    loadTasks();  // Reload tasks to reflect the change
                } else {
                    Toast.makeText(this, "Task description cannot be empty", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Select a task to edit", Toast.LENGTH_SHORT).show();
            }
        });

        buttonDelete.setOnClickListener(v -> {
            if (selectedTaskId != -1) {
                dbHelper.deleteTask(selectedTaskId);
                selectedTaskId = -1;
                loadTasks();
            } else {
                Toast.makeText(this, "Select a task to delete", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadTasks() {
        taskList.clear();
        taskIds.clear();

        Cursor cursor = dbHelper.getAllTasks();
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
                String desc = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DESCRIPTION));

                taskList.add(desc);
                taskIds.add(id);
            } while (cursor.moveToNext());
        }
        cursor.close();

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_multiple_choice, taskList);

        listViewTasks.setAdapter(adapter);
        listViewTasks.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
    }
}
