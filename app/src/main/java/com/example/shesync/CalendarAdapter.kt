package com.example.shesync

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.Calendar
import java.util.Date
import java.util.concurrent.TimeUnit

class CalendarAdapter(
    private val days: ArrayList<Date?>,
    private val cycleData: CycleData,
    private val onItemClick: (Date) -> Unit
) : RecyclerView.Adapter<CalendarAdapter.ViewHolder>() {

    data class CycleData(
        val lastPeriodStartDate: Calendar,
        val periodDuration: Int,
        val cycleLength: Int
    )

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val dayText: TextView = view.findViewById(R.id.tvDay)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.calendar_day_layout, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val date = days[position]
        if (date == null) {
            holder.itemView.visibility = View.INVISIBLE
            return
        }

        holder.itemView.visibility = View.VISIBLE
        val dayCal = Calendar.getInstance().apply { time = date }
        holder.dayText.text = dayCal.get(Calendar.DAY_OF_MONTH).toString()
        holder.itemView.setOnClickListener { onItemClick(date) }

        val today = Calendar.getInstance()
        val currentDay = Calendar.getInstance().apply { time = date }

        // Set defaults for every day
        holder.dayText.background = null
        holder.dayText.setTextColor(Color.BLACK)

        val startOfCurrentDay = getMidnight(currentDay).timeInMillis
        val startOfCycle = getMidnight(cycleData.lastPeriodStartDate).timeInMillis
        val diffInMillis = startOfCurrentDay - startOfCycle
        val cycleDay = TimeUnit.MILLISECONDS.toDays(diffInMillis).toInt() + 1

        val ovulationDay = cycleData.cycleLength - 14
        val isPeriodDay = cycleDay in 1..cycleData.periodDuration
        val isFertileDay = cycleDay in (ovulationDay - 5)..(ovulationDay + 1)
        val isOvulationDay = cycleDay == ovulationDay

        when {
            isPeriodDay -> {
                holder.dayText.setBackgroundResource(R.drawable.period_day_background)
                holder.dayText.setTextColor(Color.BLACK) // CHANGED
            }
            isOvulationDay -> {
                holder.dayText.setBackgroundResource(R.drawable.ovulation_day_background)
                holder.dayText.setTextColor(Color.BLACK) // CHANGED
            }
            isFertileDay -> {
                holder.dayText.setBackgroundResource(R.drawable.fertility_day_background)
                holder.dayText.setTextColor(Color.BLACK) // CHANGED
            }
        }

        // Override for today's date to make it stand out
        if (isSameDay(today, currentDay)) {
            holder.dayText.setBackgroundResource(R.drawable.today_background)
            holder.dayText.setTextColor(Color.WHITE) // Today's text remains white for contrast
        }
    }

    override fun getItemCount() = days.size

    private fun getMidnight(calendar: Calendar): Calendar {
        val cal = calendar.clone() as Calendar
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal
    }

    private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }
}