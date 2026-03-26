package com.krishna.varunaapp.ui

import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.krishna.varunaapp.R
import com.krishna.varunaapp.data.local.HealthDatabase
import com.krishna.varunaapp.data.remote.LocalChatRepository
import com.krishna.varunaapp.viewmodel.ChatViewModel
import com.krishna.varunaapp.viewmodel.ChatViewModelFactory

class ChatActivity : AppCompatActivity() {

    private lateinit var viewModel: ChatViewModel
    private lateinit var adapter: ChatAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var editText: TextInputEditText
    private lateinit var sendButton: FloatingActionButton
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        initializeViews()
        setupViewModel()
        setupRecyclerView()
        setupObservers()
        setupListeners()
    }

    private fun initializeViews() {
        recyclerView = findViewById(R.id.recyclerViewChat)
        editText = findViewById(R.id.editTextMessage)
        sendButton = findViewById(R.id.buttonSend)
        progressBar = findViewById(R.id.progressBar)
    }

    private fun setupViewModel() {
        val database = HealthDatabase.getDatabase(this)
        val repository = LocalChatRepository(this, database.diseaseDao())
        val factory = ChatViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[ChatViewModel::class.java]
    }

    private fun setupRecyclerView() {
        adapter = ChatAdapter()
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(this)
    }

    private fun setupObservers() {
        viewModel.messages.observe(this) { messages ->
            adapter.updateMessages(messages)
            recyclerView.scrollToPosition(messages.size - 1)
        }

        viewModel.isLoading.observe(this) { isLoading ->
            progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(this) { error ->
            if (error.isNotEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setupListeners() {
        sendButton.setOnClickListener {
            sendMessage()
        }

        editText.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage()
                true
            } else {
                false
            }
        }
    }

    private fun sendMessage() {
        val message = editText.text.toString().trim()
        if (message.isNotEmpty()) {
            viewModel.sendMessage(message)
            editText.text?.clear()
            hideKeyboard()
        }
    }

    private fun hideKeyboard() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(editText.windowToken, 0)
    }
}



//
//import android.content.Context
//import android.os.Bundle
//import android.view.View
//import android.view.inputmethod.EditorInfo
//import android.view.inputmethod.InputMethodManager
//import android.widget.ProgressBar
//import android.widget.Toast
//import androidx.appcompat.app.AppCompatActivity
//import androidx.lifecycle.ViewModelProvider
//import androidx.recyclerview.widget.LinearLayoutManager
//import androidx.recyclerview.widget.RecyclerView
//import com.google.android.material.floatingactionbutton.FloatingActionButton
//import com.google.android.material.textfield.TextInputEditText
//import com.google.firebase.firestore.FirebaseFirestore
//import com.krishna.varunaapp.R
//import com.krishna.varunaapp.data.local.HealthDatabase
//import com.krishna.varunaapp.data.remote.ChatRepository
//import com.krishna.varunaapp.viewmodel.ChatViewModel
//import com.krishna.varunaapp.viewmodel.ChatViewModelFactory
//
//class ChatActivity : AppCompatActivity() {
//
//    private lateinit var viewModel: ChatViewModel
//    private lateinit var adapter: ChatAdapter
//    private lateinit var recyclerView: RecyclerView
//    private lateinit var editText: TextInputEditText
//    private lateinit var sendButton: FloatingActionButton
//    private lateinit var progressBar: ProgressBar
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_chat)
//
//        initializeViews()
//        setupViewModel()
//        setupRecyclerView()
//        setupObservers()
//        setupListeners()
//    }
//
//    private fun initializeViews() {
//        recyclerView = findViewById(R.id.recyclerViewChat)
//        editText = findViewById(R.id.editTextMessage)
//        sendButton = findViewById(R.id.buttonSend)
//        progressBar = findViewById(R.id.progressBar)
//    }
//
//    private fun setupViewModel() {
//        val firestore = FirebaseFirestore.getInstance()
//        val database = HealthDatabase.getDatabase(this)
//        val repository = ChatRepository(firestore, database.diseaseDao())
//        val factory = ChatViewModelFactory(repository)
//        viewModel = ViewModelProvider(this, factory)[ChatViewModel::class.java]
//    }
//
//    private fun setupRecyclerView() {
//        adapter = ChatAdapter()
//        recyclerView.adapter = adapter
//        recyclerView.layoutManager = LinearLayoutManager(this)
//    }
//
//    private fun setupObservers() {
//        viewModel.messages.observe(this) { messages ->
//            adapter.updateMessages(messages)
//            recyclerView.scrollToPosition(messages.size - 1)
//        }
//
//        viewModel.isLoading.observe(this) { isLoading ->
//            progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
//        }
//
//        viewModel.error.observe(this) { error ->
//            if (error.isNotEmpty()) {
//                Toast.makeText(this, error, Toast.LENGTH_LONG).show()
//            }
//        }
//    }
//
//    private fun setupListeners() {
//        sendButton.setOnClickListener {
//            sendMessage()
//        }
//
//        editText.setOnEditorActionListener { _, actionId, _ ->
//            if (actionId == EditorInfo.IME_ACTION_SEND) {
//                sendMessage()
//                true
//            } else {
//                false
//            }
//        }
//    }
//
//    private fun sendMessage() {
//        val message = editText.text.toString().trim()
//        if (message.isNotEmpty()) {
//            viewModel.sendMessage(message)
//            editText.text?.clear()
//            hideKeyboard()
//        }
//    }
//
//    private fun hideKeyboard() {
//        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
//        imm.hideSoftInputFromWindow(editText.windowToken, 0)
//    }
//}