package com.example.chatapp.Repository;

import android.content.Context;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;

import com.example.chatapp.model.ChatGroup;
import com.example.chatapp.model.ChatMessage;
import com.example.chatapp.views.GroupsActivity;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class Repository {

    // it acts as a bridge betwween the viewmodel and datasource
    MutableLiveData<List<ChatGroup>> chatGroupMutableLiveData;
    //it observes the data changes---
    FirebaseDatabase database;
    DatabaseReference reference;//root reference
    DatabaseReference groupreference;//child reference beacuse it contain groupname
    MutableLiveData<List<ChatMessage>> messagesLiveData;

    public Repository() {
        this.chatGroupMutableLiveData = new MutableLiveData<>();
        database = FirebaseDatabase.getInstance();
        reference = database.getReference();
        messagesLiveData = new MutableLiveData<>();
    }

    public void firebaseAnonymousAuth(Context context) {
        FirebaseAuth.getInstance().signInAnonymously().addOnCompleteListener(new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if (task.isSuccessful()) {
                    Intent i = new Intent(context, GroupsActivity.class);
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);//prevents many errors
                    context.startActivity(i);
                }
            }
        });
    }

    public String getCurrentUserid() {
        return FirebaseAuth.getInstance().getUid();//current id and unique id when they sign up
    }

    public void signOUT() {
        FirebaseAuth.getInstance().signOut();
    }

    public MutableLiveData<List<ChatGroup>> getChatGroupMutableLiveData() {
        List<ChatGroup> groupList = new ArrayList<>();

        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                groupList.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    ChatGroup group = new ChatGroup(dataSnapshot.getKey());
                    groupList.add(group);
                }
                chatGroupMutableLiveData.postValue(groupList);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });


        return chatGroupMutableLiveData;
    }

    public void createNewChatGroup(String groupName) {
        reference.child(groupName).setValue(groupName);

    }

    //getter method
//i need messages according to the group name
    public MutableLiveData<List<ChatMessage>> getMessagesLiveData(String groupName) {
        //creates a getter for flive data
        //fetching the data from the firebase
        groupreference = database.getReference().child(groupName);//firebase database

        List<ChatMessage> messageList = new ArrayList<>();
        groupreference.addValueEventListener(new ValueEventListener() {
            //will listens to changes in data at a particular refernee
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                //a data snap shot represent a specific location at db which contains data or child
                messageList.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    ChatMessage message = dataSnapshot.getValue(ChatMessage.class);
                    messageList.add(message);
                }
                messagesLiveData.postValue(messageList);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });


        return messagesLiveData;
    }

    public void sendMessage(String messageText,String chatGroup) {
        DatabaseReference ref = database.getReference(chatGroup);
        if (!messageText.trim().equals("")) {
            ChatMessage msg = new ChatMessage(
                    FirebaseAuth.getInstance().getCurrentUser().getUid(), messageText, System.currentTimeMillis()

            );
            String randomKey = ref.push().getKey();
            ref.child(randomKey).setValue(msg);

        }

    }

}
