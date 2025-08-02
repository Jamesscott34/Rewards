/**
 * Children Adapter for Admin Dashboard
 * 
 * This adapter manages the display of child accounts in the admin dashboard RecyclerView.
 * It provides a clean interface for displaying child information and handling
 * click events to navigate to child details.
 * 
 * The adapter uses a ViewHolder pattern for efficient recycling of views
 * and provides click handling for navigation to child details.
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */

package com.jdscott.rewards.admin;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.jdscott.rewards.R;
import com.jdscott.rewards.data.entity.Child;

import java.util.List;

/**
 * RecyclerView adapter for displaying child accounts in the admin dashboard.
 * Provides efficient view recycling and click handling for child details navigation.
 */
public class ChildrenAdapter extends RecyclerView.Adapter<ChildrenAdapter.ChildViewHolder> {
    
    /** List of child accounts to display */
    private List<Child> children;
    
    /** Reference to the parent activity for navigation */
    private AdminDashboardActivity activity;

    /**
     * Constructor for ChildrenAdapter.
     * 
     * @param children List of child accounts to display
     * @param activity Reference to the parent activity for navigation
     */
    public ChildrenAdapter(List<Child> children, AdminDashboardActivity activity) {
        this.children = children;
        this.activity = activity;
    }

    /**
     * Creates a new ViewHolder for child items.
     * 
     * @param parent The ViewGroup into which the new View will be added
     * @param viewType The view type of the new View
     * @return A new ChildViewHolder that holds a View of the given view type
     */
    @NonNull
    @Override
    public ChildViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_child, parent, false);
        return new ChildViewHolder(view);
    }

    /**
     * Binds the child data to the ViewHolder at the specified position.
     * 
     * @param holder The ViewHolder to bind data to
     * @param position The position of the item in the data set
     */
    @Override
    public void onBindViewHolder(@NonNull ChildViewHolder holder, int position) {
        Child child = children.get(position);
        holder.bind(child);
    }

    /**
     * Returns the total number of items in the data set.
     * 
     * @return The total number of child accounts
     */
    @Override
    public int getItemCount() {
        return children.size();
    }

    /**
     * ViewHolder class for child items in the RecyclerView.
     * Manages the views for displaying child information and handles click events.
     */
    class ChildViewHolder extends RecyclerView.ViewHolder {
        
        /** TextView for displaying the child's name */
        private TextView nameTextView;
        
        /** TextView for displaying additional information */
        private TextView pointsTextView;
        
        /** Button for deleting the child account */
        private Button deleteButton;

        /**
         * Constructor for ChildViewHolder.
         * Initializes views and sets up click listener for navigation.
         * 
         * @param itemView The view for this ViewHolder
         */
        public ChildViewHolder(@NonNull View itemView) {
            super(itemView);
            
            // Initialize views
            nameTextView = itemView.findViewById(R.id.tv_child_name);
            pointsTextView = itemView.findViewById(R.id.tv_child_points);
            deleteButton = itemView.findViewById(R.id.btn_delete_child);

            // Set up click listener for navigation to child details
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    activity.viewChildDetails(children.get(position));
                }
            });

            // Set up delete button click listener
            deleteButton.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    activity.deleteChild(children.get(position));
                }
            });
        }

        /**
         * Binds child data to the views.
         * 
         * @param child The child account to display
         */
        public void bind(Child child) {
            nameTextView.setText("👶 " + child.getName());
            pointsTextView.setText("Tap to view details");
        }
    }
} 