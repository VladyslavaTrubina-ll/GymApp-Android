package com.example.gymapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.gymapp.data.entity.Exercise

class ExerciseAdapter(
    private val exerciseList: List<Exercise>
) : RecyclerView.Adapter<ExerciseAdapter.ExerciseViewHolder>() {

    private var filteredList = exerciseList.toList()
    private val completedExercises = mutableSetOf<Int>()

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

        holder.itemView.setOnClickListener {
            if (completedExercises.contains(exercise.idExercise)) {
                completedExercises.remove(exercise.idExercise)
            } else {
                completedExercises.add(exercise.idExercise)
            }
            notifyItemChanged(holder.bindingAdapterPosition)
        }
    }

    override fun getItemCount(): Int = filteredList.size

    fun filter(query: String) {
        filteredList = if (query.isBlank()) {
            exerciseList.toList()
        } else {
            exerciseList.filter { it.nombre.contains(query, ignoreCase = true) }
        }
        notifyDataSetChanged()
    }

    fun markAllCompleted() {
        completedExercises.addAll(exerciseList.map { it.idExercise })
        notifyDataSetChanged()
    }

    fun unmarkAll() {
        completedExercises.clear()
        notifyDataSetChanged()
    }
}
