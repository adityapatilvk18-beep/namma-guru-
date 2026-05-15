package com.nimmaguru.app.activities

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.core.firstDayOfWeekFromLocale
import com.kizitonwose.calendar.view.MonthDayBinder
import com.kizitonwose.calendar.view.ViewContainer
import com.nimmaguru.app.adapters.SessionAdapter
import com.nimmaguru.app.databinding.ActivityCalendarBinding
import com.nimmaguru.app.databinding.CalendarDayBinding
import com.nimmaguru.app.models.Session
import com.nimmaguru.app.repository.FirestoreRepository
import com.nimmaguru.app.repository.Result
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

class CalendarActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCalendarBinding
    private val repo = FirestoreRepository()
    private var allSessions = listOf<Session>()
    private var selectedDate: LocalDate = LocalDate.now()
    private val sessionDates = mutableSetOf<LocalDate>()
    private lateinit var sessionAdapter: SessionAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCalendarBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        sessionAdapter = SessionAdapter(emptyList())
        binding.rvSessions.adapter = sessionAdapter

        setupCalendar()
        loadSessions()
    }

    private fun setupCalendar() {
        val currentMonth = YearMonth.now()
        val startMonth = currentMonth.minusMonths(3)
        val endMonth = currentMonth.plusMonths(6)

        binding.calendarView.setup(startMonth, endMonth, firstDayOfWeekFromLocale())
        binding.calendarView.scrollToMonth(currentMonth)

        class DayViewContainer(view: View) : ViewContainer(view) {
            val dayBinding = CalendarDayBinding.bind(view)
            lateinit var day: CalendarDay

            init {
                view.setOnClickListener {
                    if (day.position == DayPosition.MonthDate) {
                        selectedDate = day.date
                        binding.calendarView.notifyCalendarChanged()
                        updateSessionsForDate()
                    }
                }
            }
        }

        binding.calendarView.dayBinder = object : MonthDayBinder<DayViewContainer> {
            override fun create(view: View) = DayViewContainer(view)

            override fun bind(container: DayViewContainer, data: CalendarDay) {
                container.day = data
                val textView = container.dayBinding.tvDay
                val dotView = container.dayBinding.viewDot

                textView.text = data.date.dayOfMonth.toString()

                if (data.position == DayPosition.MonthDate) {
                    textView.visibility = View.VISIBLE
                    when {
                        data.date == selectedDate -> {
                            textView.setBackgroundResource(com.nimmaguru.app.R.drawable.bg_calendar_selected)
                            textView.setTextColor(getColor(android.R.color.white))
                        }
                        data.date == LocalDate.now() -> {
                            textView.setBackgroundResource(com.nimmaguru.app.R.drawable.bg_calendar_today)
                            textView.setTextColor(getColor(com.nimmaguru.app.R.color.colorPrimary))
                        }
                        else -> {
                            textView.background = null
                            textView.setTextColor(getColor(com.nimmaguru.app.R.color.textPrimary))
                        }
                    }
                    dotView.visibility = if (sessionDates.contains(data.date)) View.VISIBLE else View.GONE
                } else {
                    textView.visibility = View.INVISIBLE
                    dotView.visibility = View.GONE
                }
            }
        }

        binding.calendarView.monthScrollListener = { month ->
            binding.tvMonthYear.text = "${month.yearMonth.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${month.yearMonth.year}"
        }
    }

    private fun loadSessions() {
        binding.shimmerCalendar.startShimmer()
        lifecycleScope.launch {
            when (val result = repo.getUpcomingSessions()) {
                is Result.Success -> {
                    allSessions = result.data
                    binding.shimmerCalendar.stopShimmer()
                    binding.shimmerCalendar.visibility = View.GONE

                    // Build set of dates with sessions
                    allSessions.forEach { session ->
                        session.date?.let { ts ->
                            val date = ts.toDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
                            sessionDates.add(date)
                        }
                    }
                    binding.calendarView.notifyCalendarChanged()
                    updateSessionsForDate()
                }
                else -> {
                    binding.shimmerCalendar.stopShimmer()
                    binding.shimmerCalendar.visibility = View.GONE
                }
            }
        }
    }

    private fun updateSessionsForDate() {
        binding.tvSelectedDate.text = selectedDate.toString()
        val sessionsOnDate = allSessions.filter { session ->
            session.date?.let { ts ->
                val date = ts.toDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
                date == selectedDate
            } ?: false
        }
        sessionAdapter.updateList(sessionsOnDate)
        binding.tvNoSessions.visibility = if (sessionsOnDate.isEmpty()) View.VISIBLE else View.GONE
    }
}
