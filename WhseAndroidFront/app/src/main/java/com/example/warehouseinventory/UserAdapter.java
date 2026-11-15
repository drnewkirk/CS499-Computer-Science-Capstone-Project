package com.example.warehouseinventory;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

// Adapter for the User management RecyclerView in AdminActivity.
// Facilitates the display and interaction logic for the system's user list.
public class UserAdapter extends ListAdapter<UserInfo, UserAdapter.UserViewHolder> {

    private final OnUserActionListener listener;

    public interface OnUserActionListener {
        void onResetPassword(UserInfo user);
        void onEditRole(UserInfo user);
    }

    public UserAdapter(OnUserActionListener listener) {
        super(new UserDiffCallback());
        this.listener = listener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        UserInfo user = getItem(position);
        holder.nameText.setText(holder.itemView.getContext().getString(R.string.user_name_format, 
                user.getUsername(), user.getFirstName(), user.getLastName()));
        
        String role = user.getRole();
        if (role != null && !role.isEmpty()) {
            role = role.substring(0, 1).toUpperCase() + role.substring(1);
        }
        
        holder.roleText.setText(holder.itemView.getContext().getString(R.string.user_role_format, 
                role));

        holder.menuBtn.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(v.getContext(), v);
            popup.getMenuInflater().inflate(R.menu.user_item_menu, popup.getMenu());
            popup.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == R.id.action_reset_password) {
                    listener.onResetPassword(user);
                    return true;
                } else if (id == R.id.action_edit_role) {
                    listener.onEditRole(user);
                    return true;
                }
                return false;
            });
            popup.show();
        });
    }

    public static class UserViewHolder extends RecyclerView.ViewHolder {
        public TextView nameText, roleText;
        public ImageButton menuBtn;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.userDisplayName);
            roleText = itemView.findViewById(R.id.userRoleText);
            menuBtn = itemView.findViewById(R.id.userMenuBtn);
        }
    }

    private static class UserDiffCallback extends DiffUtil.ItemCallback<UserInfo> {
        @Override
        public boolean areItemsTheSame(@NonNull UserInfo oldItem, @NonNull UserInfo newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull UserInfo oldItem, @NonNull UserInfo newItem) {
            return oldItem.equals(newItem);
        }
    }
}
