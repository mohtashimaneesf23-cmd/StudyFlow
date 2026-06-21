package com.example.studyflow.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studyflow.adapter.TaskAdapter
import com.example.studyflow.databinding.FragmentHomeBinding
import com.example.studyflow.model.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var listener: ListenerRegistration? = null

    private lateinit var adapter: TaskAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = TaskAdapter(
            onToggleComplete = { task -> toggleComplete(task) },
            onDelete = { task -> deleteTask(task) }
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        listenForTasks()
    }

    private fun listenForTasks() {
        val uid = auth.currentUser?.uid ?: return
        listener = firestore.collection("tasks")
            .whereEqualTo("userId", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener

                val tasks = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Task::class.java)?.copy(id = doc.id)
                }
                adapter.submitList(tasks)
                binding.tvEmptyState.visibility = if (tasks.isEmpty()) View.VISIBLE else View.GONE
            }
    }

    private fun toggleComplete(task: Task) {
        firestore.collection("tasks").document(task.id)
            .update("isCompleted", !task.isCompleted)
    }

    private fun deleteTask(task: Task) {
        firestore.collection("tasks").document(task.id).delete()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        listener?.remove()
        _binding = null
    }
}
