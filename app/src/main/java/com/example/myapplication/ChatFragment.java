package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ChatFragment extends Fragment {

    private static final String ARG_CHAT_ID = "chat_id";
    private static final String ARG_IS_GROUP = "is_group";
    private String chatId;
    private boolean isGroup;

    private RecyclerView chatRecyclerView;
    private ChatAdapter chatAdapter;
    private TextView statusTextView;
    private TextView toolbarTitle;

    public static ChatFragment newInstance(String chatId, boolean isGroup) {
        ChatFragment fragment = new ChatFragment();
        Bundle args = new Bundle();
        args.putString(ARG_CHAT_ID, chatId);
        args.putBoolean(ARG_IS_GROUP, isGroup);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            chatId = getArguments().getString(ARG_CHAT_ID);
            isGroup = getArguments().getBoolean(ARG_IS_GROUP);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_chat, container, false);

        Toolbar toolbar = view.findViewById(R.id.chatToolbar);
        toolbar.setNavigationOnClickListener(v -> getParentFragmentManager().popBackStack());

        toolbarTitle = view.findViewById(R.id.toolbar_title);
        statusTextView = view.findViewById(R.id.textViewStatus);
        toolbarTitle.setText(chatId);

        if (isGroup) {
            statusTextView.setVisibility(View.GONE);
        }

        chatRecyclerView = view.findViewById(R.id.chatRecyclerView);
        chatRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        chatAdapter = new ChatAdapter();
        chatRecyclerView.setAdapter(chatAdapter);

        EditText editChatMessage = view.findViewById(R.id.editChatMessage);
        Button buttonSendMessage = view.findViewById(R.id.buttonSendMessage);

        buttonSendMessage.setOnClickListener(v -> {
            String message = editChatMessage.getText().toString().trim();
            if (!message.isEmpty()) {
                MainActivity activity = (MainActivity) getActivity();
                if (activity != null && activity.userPseudo != null) {
                    String command = "MSG;" + activity.userPseudo + ";" + chatId + ";" + message;
                    activity.sendUdpMessage(command);
                    editChatMessage.setText("");
                }
            }
        });

        return view;
    }

    public void displayMessages(List<ChatMessage> messages) {
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                chatAdapter.clearMessages();
                for (ChatMessage message : messages) {
                    chatAdapter.addMessage(message);
                }
                if (chatAdapter.getItemCount() > 0) {
                    chatRecyclerView.scrollToPosition(chatAdapter.getItemCount() - 1);
                }
            });
        }
    }

    public void addMessageToChat(ChatMessage message) {
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                chatAdapter.addMessage(message);
                if (chatAdapter.getItemCount() > 0) {
                    chatRecyclerView.scrollToPosition(chatAdapter.getItemCount() - 1);
                }
            });
        }
    }

    public void updateStatusBar(String statusText) {
        if (statusTextView != null && !isGroup) {
            statusTextView.setText(statusText);
        }
    }
}
