package com.za.posttestprakpmob5.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.za.posttestprakpmob5.databinding.ItemProfileBinding

class ProfileAdapter(
    private val profiles: List<Profile>
) : RecyclerView.Adapter<ProfileAdapter.VH>() {

    inner class VH(val binding: ItemProfileBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemProfileBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val profile = profiles[position]
        holder.binding.profileImage.setImageResource(profile.imageRes)
        holder.binding.tvUsername.text = profile.username
    }

    override fun getItemCount(): Int = profiles.size
}
