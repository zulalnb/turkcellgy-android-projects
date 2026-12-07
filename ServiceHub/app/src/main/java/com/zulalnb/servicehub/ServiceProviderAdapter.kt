package com.zulalnb.servicehub

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView

class ServiceProviderAdapter(context: Context) : BaseAdapter() {

    private val inflater = LayoutInflater.from(context)
    private val items = mutableListOf<User>()

    override fun getCount(): Int = items.size

    override fun getItem(position: Int): User = items[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view: View
        val holder: ViewHolder

        if (convertView == null) {
            view = inflater.inflate(R.layout.item_service_provider, parent, false)
            holder = ViewHolder(
                tvFullName = view.findViewById(R.id.tvFullName),
                tvServiceCategory = view.findViewById(R.id.tvServiceCategory)
            )
            view.tag = holder
        } else {
            view = convertView
            holder = convertView.tag as ViewHolder
        }

        val user = items[position]
        holder.tvFullName.text = parent.context.getString(
            R.string.format_full_name,
            user.firstName,
            user.lastName
        ).trim()
        holder.tvServiceCategory.text = user.serviceCategory
        return view
    }

    fun replaceAll(newItems: List<User>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    fun addAll(moreItems: List<User>) {
        if (moreItems.isEmpty()) return
        items.addAll(moreItems)
        notifyDataSetChanged()
    }

    fun insertAt(index: Int, user: User) {
        val safeIndex = index.coerceIn(0, items.size)
        items.add(safeIndex, user)
        notifyDataSetChanged()
    }

    fun updateAt(index: Int, user: User) {
        if (index !in items.indices) return
        items[index] = user
        notifyDataSetChanged()
    }

    fun removeAt(index: Int) {
        if (index !in items.indices) return
        items.removeAt(index)
        notifyDataSetChanged()
    }

    private class ViewHolder(
        val tvFullName: TextView,
        val tvServiceCategory: TextView,
    )
}
