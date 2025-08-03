/**
 * Dictionary Management Activity for Children's Rewards App
 * 
 * This activity allows parents to review and approve/reject dictionary words
 * that children have requested to be added to the custom dictionary.
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */

package com.jdscott.rewards.admin;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.jdscott.rewards.R;
import com.jdscott.rewards.core.Constants;
import com.jdscott.rewards.data.AppDatabase;
import com.jdscott.rewards.data.entity.DictionaryWord;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Activity for managing dictionary words requested by children.
 */
public class DictionaryManagementActivity extends AppCompatActivity {
    
    /** Database instance for data persistence */
    private AppDatabase database;
    
    /** Shared preferences for user session management */
    private SharedPreferences preferences;
    
    /** RecyclerView for displaying dictionary words */
    private RecyclerView recyclerView;
    
    /** Adapter for the RecyclerView */
    private DictionaryWordAdapter adapter;
    
    /** List of dictionary words */
    private List<DictionaryWord> dictionaryWords;
    
    /** SimpleDateFormat for formatting timestamps */
    private SimpleDateFormat dateFormat;
    
    /**
     * Called when the activity is first created.
     * Initializes the activity and loads dictionary words.
     * 
     * @param savedInstanceState If the activity is being re-initialized after previously
     *                          being shut down, this Bundle contains the data it most
     *                          recently supplied in onSaveInstanceState(Bundle).
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dictionary_management);

        // Initialize components
        database = AppDatabase.getInstance(this);
        preferences = getSharedPreferences("RewardsApp", MODE_PRIVATE);
        dateFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
        dictionaryWords = new ArrayList<>();

        initializeViews();
        loadDictionaryWords();
    }

    /**
     * Initializes all UI components and sets up their references.
     */
    private void initializeViews() {
        recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        adapter = new DictionaryWordAdapter(dictionaryWords, this::onWordAction);
        recyclerView.setAdapter(adapter);
        
        // Set up refresh button
        Button refreshButton = findViewById(R.id.btn_refresh);
        refreshButton.setOnClickListener(v -> loadDictionaryWords());
    }

    /**
     * Loads dictionary words from the database.
     */
    private void loadDictionaryWords() {
        new Thread(() -> {
            List<DictionaryWord> words = database.dictionaryWordDao().getAllWords();
            runOnUiThread(() -> {
                dictionaryWords.clear();
                dictionaryWords.addAll(words);
                adapter.notifyDataSetChanged();
                
                // Update status text
                TextView statusText = findViewById(R.id.tv_status);
                if (statusText != null) {
                    statusText.setText("Total words: " + words.size());
                }
            });
        }).start();
    }

    /**
     * Handles word approval/rejection actions.
     * 
     * @param word The dictionary word to act on
     * @param isApproved true if approved, false if rejected
     */
    private void onWordAction(DictionaryWord word, boolean isApproved) {
        new Thread(() -> {
            database.dictionaryWordDao().updateApprovalStatus(word.getId(), isApproved);
            runOnUiThread(() -> {
                String action = isApproved ? "approved" : "rejected";
                Toast.makeText(this, "Word '" + word.getWord() + "' " + action + "!", Toast.LENGTH_SHORT).show();
                loadDictionaryWords(); // Refresh the list
            });
        }).start();
    }

    /**
     * Adapter for displaying dictionary words in a RecyclerView.
     */
    private static class DictionaryWordAdapter extends RecyclerView.Adapter<DictionaryWordAdapter.ViewHolder> {
        
        private List<DictionaryWord> words;
        private WordActionListener actionListener;
        
        public interface WordActionListener {
            void onWordAction(DictionaryWord word, boolean isApproved);
        }
        
        public DictionaryWordAdapter(List<DictionaryWord> words, WordActionListener actionListener) {
            this.words = words;
            this.actionListener = actionListener;
        }
        
        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_dictionary_word, parent, false);
            return new ViewHolder(view);
        }
        
        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            DictionaryWord word = words.get(position);
            holder.bind(word);
        }
        
        @Override
        public int getItemCount() {
            return words.size();
        }
        
        class ViewHolder extends RecyclerView.ViewHolder {
            private TextView wordText;
            private TextView statusText;
            private TextView timestampText;
            private Button approveButton;
            private Button rejectButton;
            
            public ViewHolder(View itemView) {
                super(itemView);
                wordText = itemView.findViewById(R.id.tv_word);
                statusText = itemView.findViewById(R.id.tv_status);
                timestampText = itemView.findViewById(R.id.tv_timestamp);
                approveButton = itemView.findViewById(R.id.btn_approve);
                rejectButton = itemView.findViewById(R.id.btn_reject);
            }
            
            public void bind(DictionaryWord word) {
                wordText.setText(word.getWord());
                
                // Format timestamp
                SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
                timestampText.setText(dateFormat.format(new Date(word.getTimestamp())));
                
                // Set status and button visibility
                if (word.getIsCorrect() == null) {
                    statusText.setText("Status: Pending");
                    statusText.setTextColor(itemView.getContext().getResources().getColor(android.R.color.holo_orange_dark));
                    approveButton.setVisibility(View.VISIBLE);
                    rejectButton.setVisibility(View.VISIBLE);
                } else if (word.getIsCorrect()) {
                    statusText.setText("Status: Approved");
                    statusText.setTextColor(itemView.getContext().getResources().getColor(android.R.color.holo_green_dark));
                    approveButton.setVisibility(View.GONE);
                    rejectButton.setVisibility(View.GONE);
                } else {
                    statusText.setText("Status: Rejected");
                    statusText.setTextColor(itemView.getContext().getResources().getColor(android.R.color.holo_red_dark));
                    approveButton.setVisibility(View.GONE);
                    rejectButton.setVisibility(View.GONE);
                }
                
                // Set up button listeners
                approveButton.setOnClickListener(v -> {
                    if (actionListener != null) {
                        actionListener.onWordAction(word, true);
                    }
                });
                
                rejectButton.setOnClickListener(v -> {
                    if (actionListener != null) {
                        actionListener.onWordAction(word, false);
                    }
                });
            }
        }
    }
} 