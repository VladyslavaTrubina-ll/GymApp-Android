
package com.example.gymapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.gymapp.data.entity.Exercise

class ExerciseAdapter(
    private val exercises: List<Exercise>,
    private val onExerciseClick: (Exercise) -> Unit,
    completedIds: Set<Int> = emptySet()
) : RecyclerView.Adapter<ExerciseAdapter.ExerciseViewHolder>() {

    private var filteredList = exercises.toList()
    private val completedExercises = completedIds.toMutableSet()

    class ExerciseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val name: TextView = itemView.findViewById(R.id.tvExerciseName)
        val reps: TextView = itemView.findViewById(R.id.tvExerciseReps)
        val status: TextView = itemView.findViewById(R.id.tvExerciseStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExerciseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_exercise, parent, false)
        return ExerciseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExerciseViewHolder, position: Int) {
        val exercise = filteredList[position]

        holder.name.text = exercise.nombre
        holder.reps.text = exercise.descripcion

        val isCompleted = completedExercises.contains(exercise.idExercise)
        holder.status.text = if (isCompleted) "Completado" else "Pendiente"

        // Open ExerciseDetail when the card is clicked
        holder.itemView.setOnClickListener {
            onExerciseClick(exercise)
        }
    }

    override fun getItemCount(): Int = filteredList.size

    fun filter(query: String) {
        filteredList = if (query.isBlank()) {
            exercises.toList()
        } else {
            exercises.filter {
                it.nombre.contains(query, ignoreCase = true)
            }
        }
        notifyDataSetChanged()
    }

    fun markAllCompleted() {
        completedExercises.addAll(exercises.map { it.idExercise })
        notifyDataSetChanged()
    }

    fun unmarkAll() {
        completedExercises.clear()
        notifyDataSetChanged()
    }
}
