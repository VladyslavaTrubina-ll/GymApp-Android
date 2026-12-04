package com.example.gymapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class WorkoutAdapter(
    private val workoutList: List<Workout>,
    private val tipoUsuario: String = "",
    private val onButtonClick: ((Workout) -> Unit)? = null,
    private val onEditClick: ((Workout) -> Unit)? = null,
    private val onDeleteClick: ((Workout) -> Unit)? = null,
    private val onItemClick: ((Workout) -> Unit)? = null
) : RecyclerView.Adapter<WorkoutAdapter.WorkoutViewHolder>() {

    class WorkoutViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val icon: ImageView = itemView.findViewById(R.id.workoutIcon)
        val title: TextView = itemView.findViewById(R.id.workoutTitle)
        val exercises: TextView = itemView.findViewById(R.id.workoutExercises)
        val level: TextView = itemView.findViewById(R.id.workoutLevel)
        val status: TextView = itemView.findViewById(R.id.workoutStatus)

        val button: Button = itemView.findViewById(R.id.workoutButton)
        val btnEdit: Button = itemView.findViewById(R.id.btnEditWorkout)
        val btnDelete: Button = itemView.findViewById(R.id.btnDeleteWorkout)
        val trainerActionsLayout: View = itemView.findViewById(R.id.trainerActionsLayout)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WorkoutViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_workout, parent, false)
        return WorkoutViewHolder(view)
    }

    override fun onBindViewHolder(holder: WorkoutViewHolder, position: Int) {
        val workout = workoutList[position]
        holder.icon.setImageResource(workout.iconResId)
        holder.title.text = workout.title
        holder.exercises.text = workout.exercises
        holder.level.text = workout.level
        holder.status.visibility = View.GONE

        val isEntrenador = tipoUsuario.equals("Entrenador", ignoreCase = true)

        if (isEntrenador) {
            holder.button.visibility = View.GONE
            holder.trainerActionsLayout.visibility = View.VISIBLE
        } else {
            holder.button.visibility = View.VISIBLE
            holder.trainerActionsLayout.visibility = View.GONE
        }

        holder.itemView.setOnClickListener {
            onItemClick?.invoke(workout)
        }

        holder.button.setOnClickListener {
            onButtonClick?.invoke(workout)
        }

        holder.btnEdit.setOnClickListener {
            onEditClick?.invoke(workout)
        }

        holder.btnDelete.setOnClickListener {
            onDeleteClick?.invoke(workout)
        }
    }

    override fun getItemCount(): Int = workoutList.size
}
