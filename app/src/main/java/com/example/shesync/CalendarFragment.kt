package com.example.shesync

import android.content.Context.MODE_PRIVATE
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class CalendarFragment : Fragment() {

    // --- Views ---
    private lateinit var tvMonthYear: TextView
    private lateinit var calendarRecyclerView: RecyclerView
    private lateinit var tvSelectedDate: TextView
    private lateinit var tvCycleDay: TextView
    private lateinit var ivToday: ImageView

    // --- Calendar State ---
    private val calendar = Calendar.getInstance()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_calendar, container, false)
        initializeViews(view)
        setupClickListeners()
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        updateCalendar() // Call this after the view is created
    }

    private fun initializeViews(view: View) {
        tvMonthYear = view.findViewById(R.id.tvMonthYear)
        ivToday = view.findViewById(R.id.ivToday)
        calendarRecyclerView = view.findViewById(R.id.calendarRecyclerView)
        tvSelectedDate = view.findViewById(R.id.tvSelectedDate)
        tvCycleDay = view.findViewById(R.id.tvCycleDay)
    }

    private fun setupClickListeners() {
        ivToday.setOnClickListener {
            calendar.time = Date() // Reset calendar to today's date
            updateCalendar()
        }
    }

    // --- SINGLE, CORRECTED UPDATE FUNCTION ---
    private fun updateCalendar() {
        val monthYearFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        tvMonthYear.text = monthYearFormat.format(calendar.time)

        val daysInMonth = generateDaysInMonthList()
        val prefs = requireActivity().getSharedPreferences("SheSync", MODE_PRIVATE)
        val periodDuration = prefs.getInt("periodDuration", 5)
        val cycleLength = prefs.getInt("cycleLength", 28)
        val lastPeriodStartDateMillis = prefs.getLong("lastPeriodStartDate", System.currentTimeMillis())

        val lastPeriodStartDate = Calendar.getInstance().apply { timeInMillis = lastPeriodStartDateMillis }
        val cycleData = CalendarAdapter.CycleData(lastPeriodStartDate, periodDuration, cycleLength)

        // The click listener now only handles click logic.
        val calendarAdapter = CalendarAdapter(daysInMonth, cycleData) { clickedDate ->
            updateSelectedDateInfo(clickedDate, cycleData)
        }

        calendarRecyclerView.layoutManager = GridLayoutManager(requireContext(), 7)
        calendarRecyclerView.adapter = calendarAdapter

        // Add the grid borders (ItemDecoration) here, only once.
        // Remove any previous decorations to prevent duplicates when the month changes.
        if (calendarRecyclerView.itemDecorationCount > 0) {
            calendarRecyclerView.removeItemDecorationAt(0)
        }
        calendarRecyclerView.addItemDecoration(GridDividerItemDecoration(requireContext()))

        // Set the initial selected date info to today
        updateSelectedDateInfo(Date(), cycleData)
    }

    private fun generateDaysInMonthList(): ArrayList<Date?> {
        val daysList = ArrayList<Date?>()
        val monthCalendar = calendar.clone() as Calendar

        monthCalendar.set(Calendar.DAY_OF_MONTH, 1)
        val firstDayOfWeek = monthCalendar.get(Calendar.DAY_OF_WEEK) - 1 // Sunday is 1, so we get 0-6

        // Add nulls for empty spaces before the 1st of the month
        for (i in 0 until firstDayOfWeek) {
            daysList.add(null)
        }

        // Add all valid days of the current month
        val daysInMonth = monthCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        for (day in 1..daysInMonth) {
            monthCalendar.set(Calendar.DAY_OF_MONTH, day)
            daysList.add(monthCalendar.time.clone() as Date)
        }
        return daysList
    }

    // This function was missing from your previous file but is needed for the adapter to work
    private fun updateSelectedDateInfo(date: Date, cycleData: CalendarAdapter.CycleData) {
        val dateFormatter = SimpleDateFormat("MMM d", Locale.getDefault())
        tvSelectedDate.text = dateFormatter.format(date)

        val selectedCal = Calendar.getInstance().apply { time = date }

        // Normalize calendars to midnight for accurate day difference
        val startOfSelectedDay = getMidnight(selectedCal).timeInMillis
        val startOfCycle = getMidnight(cycleData.lastPeriodStartDate).timeInMillis

        val diffInMillis = startOfSelectedDay - startOfCycle
        val cycleDay = TimeUnit.MILLISECONDS.toDays(diffInMillis).toInt() + 1

        val ovulationDay = cycleData.cycleLength - 14
        val isOvulationDay = cycleDay == ovulationDay
        val isFertileDay = cycleDay >= (ovulationDay - 5) && cycleDay <= (ovulationDay + 1)
        val isPeriodDay = cycleDay > 0 && cycleDay <= cycleData.periodDuration

        tvCycleDay.text = when {
            cycleDay < 1 -> "Before Next Cycle"
            isPeriodDay -> "Cycle Day $cycleDay"
            isOvulationDay -> "Ovulation"
            isFertileDay -> "Fertile Day"
            else -> "Cycle Day $cycleDay"
        }
    }

    private fun getMidnight(calendar: Calendar): Calendar {
        val cal = calendar.clone() as Calendar
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal
    }
}
