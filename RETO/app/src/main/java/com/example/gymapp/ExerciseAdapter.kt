package com.example.gymapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.gymapp.data.entity.Exercise

class ExerciseAdapter(
    private val exercises: List<Exercise>,
    private val onItemClick: ((Exercise) -> Unit)? = null,
    private val completedIds: Set<Int> = emptySet(),
    private val tipoUsuario: String = "",
    private val onEditClick: ((Exercise) -> Unit)? = null,
    private val onDeleteClick: ((Exercise) -> Unit)? = null
) : RecyclerView.Adapter<ExerciseAdapter.ExerciseViewHolder>() {

    private var filteredExercises: List<Exercise> = exercises

    class ExerciseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgExercise: ImageView = itemView.findViewById(R.id.imgExercise)
        val tvName: TextView = itemView.findViewById(R.id.tvExerciseName)
        val tvReps: TextView = itemView.findViewById(R.id.tvExerciseReps)
        val tvStatus: TextView = itemView.findViewById(R.id.tvExerciseStatus)

        val btnEdit: Button = itemView.findViewById(R.id.btnEditExercise)
        val btnDelete: Button = itemView.findViewById(R.id.btnDeleteExercise)
        val trainerActionsLayout: View = itemView.findViewById(R.id.trainerActionsLayout)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExerciseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_exercise, parent, false)
        return ExerciseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExerciseViewHolder, position: Int) {
        val exercise = filteredExercises[position]

        holder.tvName.text = exercise.nombre
        holder.tvReps.text = "${exercise.tipo} • ${exercise.tiempoEstimado}s"
        holder.tvStatus.text = if (completedIds.contains(exercise.idExercise)) "Completado" else "Pendiente"

        val isEntrenador = tipoUsuario.equals("Entrenador", ignoreCase = true)

        if (isEntrenador) {
            holder.tvStatus.visibility = View.GONE
            holder.trainerActionsLayout.visibility = View.VISIBLE
        } else {
            holder.tvStatus.visibility = View.VISIBLE
            holder.trainerActionsLayout.visibility = View.GONE
        }

        holder.itemView.setOnClickListener {
            onItemClick?.invoke(exercise)
        }

        holder.btnEdit.setOnClickListener {
            onEditClick?.invoke(exercise)
        }

        holder.btnDelete.setOnClickListener {
            onDeleteClick?.invoke(exercise)
        }
    }

    override fun getItemCount(): Int = filteredExercises.size

    fun filter(query: String) {
        filteredExercises = if (query.isBlank()) {
            exercises
        } else {
            exercises.filter {
                it.nombre.contains(query, ignoreCase = true) ||
                        it.tipo.contains(query, ignoreCase = true)
            }
        }
        notifyDataSetChanged()
    }
}