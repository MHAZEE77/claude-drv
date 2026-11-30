package com.silkysys.driver.app.tasks.scanPackages.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.Adapter
import com.silkysys.driver.R
import com.silkysys.driver.databinding.TimelineCardLayoutBinding
import com.silkysys.driver.domain.tasks.timeline.entity.TimelineEntity
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class TimelineAdapter(
    private val list: ArrayList<TimelineEntity.TimelineData>
) : Adapter<TimelineAdapter.TimelineViewHolder>() {


    inner class TimelineViewHolder(private val layoutBinding: TimelineCardLayoutBinding) :
        RecyclerView.ViewHolder(layoutBinding.root) {
        @SuppressLint("SetTextI18n")
        fun bind(currentItem: TimelineEntity.TimelineData?, position: Int) {
            if (position==0)
                layoutBinding.view1.visibility= View.GONE
            else
                layoutBinding.view1.visibility= View.VISIBLE
            currentItem?.let { item ->
                layoutBinding.apply {
                    orderCode.text = item.orderCode
                    textTaskStatus.text = item.name
                    textAssignerName.text =
                        layoutBinding.root.context.getString(R.string.by) + "  ${item.userName}"
                    item.notes?.let {
                        textNote.apply {
                            visibility = View.VISIBLE
                            text = it
                        }

                    }
                    customDate(item.date, this)


                }
            }
        }

    }

    @SuppressLint("SetTextI18n")
    private fun customDate(date: String, itemBinding: TimelineCardLayoutBinding) {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

        // Parse the date string into a LocalDateTime object
        val dateTime = LocalDateTime.parse(date, formatter)

        // Extract day and hour
        val day = dateTime.dayOfMonth
        val hour = dateTime.hour
        val period = if (hour < 12) itemBinding.root.context.getString(R.string.am) else itemBinding.root.context.getString(
            R.string.pm
        )
        val hour12Format = if (hour > 12) hour - 12 else hour
        val minute = dateTime.minute
        val minuteFormatted = if (minute < 10) "0$minute" else "$minute"

        // Convert month number to month name
        val monthNumber = dateTime.monthValue
        val monthName = when (monthNumber) {
            1 -> "Jan"
            2 -> "Feb"
            3 -> "March"
            4 -> "April"
            5 -> "May"
            6 -> "June"
            7 -> "July"
            8 -> "Aug"
            9 -> "Sep"
            10 -> "Oct"
            11 -> "Nov"
            12 -> "Dec"
            else -> ""
        }
        itemBinding.apply {
            textDay.text = "$day"
            textMonth.text = monthName
            textHour.text = "$hour12Format:$minuteFormatted $period"
        }

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TimelineViewHolder {
        val layoutBinding =
            TimelineCardLayoutBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TimelineViewHolder(layoutBinding)
    }

    override fun getItemCount(): Int = list.size ?: 0

    override fun onBindViewHolder(holder: TimelineViewHolder, position: Int) {
        val currentItem = list.get(position)
        holder.bind(currentItem,position)
    }

}