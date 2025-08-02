package com.jdscott.rewards.child;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.jdscott.rewards.R;
import com.jdscott.rewards.core.Constants;
import com.jdscott.rewards.data.AppDatabase;
import com.jdscott.rewards.data.entity.PointsLedger;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Chores Activity for Children's Rewards App
 *
 * This activity allows the child to select from a list of chores or add a custom chore.
 * Each completed chore awards 1 point and is recorded in the PointsLedger.
 */
public class ChoresActivity extends AppCompatActivity {
    private static final List<String> DEFAULT_CHORES = Arrays.asList(
            "Cleaned up after themselves",
            "Hoovered",
            "Made their bed",
            "Been good",
            "Helped with dishes",
            "Fed the pet",
            "Did homework",
            "Brushed teeth",
            "Tidied room",
            "Helped a sibling",
            "Set the table",
            "Cleared the table",
            "Watered plants",
            "Read a book",
            "Helped cook dinner",
            "Put away toys",
            "Helped with laundry",
            "Got ready on time",
            "Helped with shopping",
            "Helped in the garden"
    );

    private AppDatabase database;
    private SharedPreferences preferences;
    private ArrayAdapter<String> adapter;
    private List<String> choresList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chores);

        database = AppDatabase.getInstance(this);
        preferences = getSharedPreferences("RewardsApp", MODE_PRIVATE);

        choresList = new ArrayList<>(DEFAULT_CHORES);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, choresList);

        ListView choresListView = findViewById(R.id.lv_chores);
        choresListView.setAdapter(adapter);

        choresListView.setOnItemClickListener((parent, view, position, id) -> {
            String chore = choresList.get(position);
            awardChorePoint(chore);
        });

        EditText customChoreInput = findViewById(R.id.et_custom_chore);
        Button addChoreButton = findViewById(R.id.btn_add_chore);
        addChoreButton.setOnClickListener(v -> {
            String customChore = customChoreInput.getText().toString().trim();
            if (!customChore.isEmpty()) {
                choresList.add(customChore);
                adapter.notifyDataSetChanged();
                customChoreInput.setText("");
                Toast.makeText(this, "Chore added! Tap to complete.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void awardChorePoint(String chore) {
        int childId = preferences.getInt(Constants.PREF_CURRENT_USER_ID, -1);
        if (childId == -1) return;
        PointsLedger ledger = new PointsLedger(childId, "CHORES", 1, chore);
        new Thread(() -> {
            database.pointsLedgerDao().insert(ledger);
            runOnUiThread(() -> Toast.makeText(this, "Chore completed! +1 point", Toast.LENGTH_SHORT).show());
        }).start();
    }
}