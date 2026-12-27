
package com.maxliebscher.appzuegel.ui

import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.maxliebscher.appzuegel.R
import com.maxliebscher.appzuegel.data.AppInfo
import com.maxliebscher.appzuegel.data.BlockRepository

class AppListAdapter(
    private val items: List<AppInfo>,
    private val repo: BlockRepository
) : RecyclerView.Adapter<AppListAdapter.VH>() {

    private val selected = mutableSetOf<String>()

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val icon: ImageView = v.findViewById(R.id.ivIcon)
        val label: TextView = v.findViewById(R.id.tvLabel)
        val status: TextView = v.findViewById(R.id.tvStatus)
        val cb: CheckBox = v.findViewById(R.id.cbSelect)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_app, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val ctx = holder.itemView.context
        val item = items[position]
        holder.icon.setImageDrawable(item.icon)
        holder.label.text = item.label

        val now = System.currentTimeMillis()
        val until = repo.blockedUntil(item.packageName)
        val blocked = until != null && until > now

        holder.cb.setOnCheckedChangeListener(null)
        holder.itemView.setOnClickListener(null)

        if (blocked) {
            val time = DateFormat.getTimeFormat(ctx).format(until)
            holder.status.text = ctx.getString(R.string.blocked_until, time)
            holder.cb.isEnabled = false
            holder.cb.isChecked = false
        } else {
            holder.status.text = ""
            holder.cb.isEnabled = true
            holder.cb.isChecked = selected.contains(item.packageName)
            holder.cb.setOnCheckedChangeListener { _, checked ->
                if (checked) selected.add(item.packageName) else selected.remove(item.packageName)
            }
            holder.itemView.setOnClickListener {
                holder.cb.performClick()
            }
        }
    }

    override fun getItemCount(): Int = items.size

    fun getSelectedPackages(): List<String> = selected.toList()

    fun refreshStatus() {
        selected.clear()
        notifyDataSetChanged()
    }
}
