package com.silkysys.driver.app.reportIssue.reportsHistory.fragment

import android.app.Dialog
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.android.material.imageview.ShapeableImageView
import com.silkysys.driver.R
import com.silkysys.driver.app.reportIssue.reportsHistory.ReportsHistoryViewModel
import com.silkysys.driver.app.reportIssue.reportsHistory.adapter.ResolvedIssuesAdapter
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.databinding.FragmentResolvedIssuesBinding
import com.silkysys.driver.domain.reportIssue.reportsHistory.entity.ReportsHistoryEntity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ResolvedIssuesFragment(private val resolved: ArrayList<ReportsHistoryEntity.Resolved>) : Fragment(), ResolvedIssuesAdapter.OnClickListener {

    private lateinit var binding: FragmentResolvedIssuesBinding
     override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,savedInstanceState: Bundle?
    ): View{
        binding= FragmentResolvedIssuesBinding.inflate(layoutInflater)
        return binding.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
            Log.i("qqq resolved observe ", resolved.toString())
            if(resolved.isNotEmpty()) {
                binding.linEmptyContainer.visibility= View.GONE
                binding.rvResolvedIssues.visibility = View.VISIBLE
                val reportsAdapter = ResolvedIssuesAdapter(resolved, this)
                binding.rvResolvedIssues.layoutManager = LinearLayoutManager(requireContext())
                binding.rvResolvedIssues.adapter = reportsAdapter
            }else{
                binding.linEmptyContainer.visibility= View.VISIBLE
                binding.rvResolvedIssues.visibility = View.GONE
            }
    }
    override fun onClick(report: ReportsHistoryEntity.Resolved) {
        val reportDialog= Dialog(requireContext())
        reportDialog.setContentView(R.layout.report_dialog_item)
        val title=  reportDialog.findViewById<TextView>(R.id.tv_reportType)
        val date=  reportDialog.findViewById<TextView>(R.id.tv_reportDate)
        val description=  reportDialog.findViewById<TextView>(R.id.tv_reportDescription)
        val image=  reportDialog.findViewById<ShapeableImageView>(R.id.iv_reportImage)
        title.text= report.issueName
        date.text= Constants.dateTimeConverter(report.created_at)
        description.text= report.description
        val url = report.imageUrl
        if (!url.isNullOrEmpty())
            Glide.with(this).load(url).centerCrop()
                .placeholder(R.drawable.image_placeholder)
                .error(R.drawable.image_placeholder).into(image)
        reportDialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT)
        reportDialog.window?.attributes?.windowAnimations = R.style.animation
        reportDialog.show()
    }
}