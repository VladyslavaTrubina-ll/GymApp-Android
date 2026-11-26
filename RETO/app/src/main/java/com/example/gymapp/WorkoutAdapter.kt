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
    private val onButtonClick: ((Workout) -> Unit)? = null
) : RecyclerView.Adapter<WorkoutAdapter.WorkoutViewHolder>() {

    class WorkoutViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val icon: ImageView = itemView.findViewById(R.id.workoutIcon)
        val title: TextView = itemView.findViewById(R.id.workoutTitle)
        val exercises: TextView = itemView.findViewById(R.id.workoutExercises)
        val level: TextView = itemView.findViewById(R.id.workoutLevel)
        val button: Button = itemView.findViewById(R.id.workoutButton)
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

        holder.button.setOnClickListener {
            onButtonClick?.invoke(workout)
        }
    }

    override fun getItemCount(): Int = workoutList.size
}