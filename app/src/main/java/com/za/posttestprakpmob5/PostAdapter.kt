package com.za.posttestprakpmob5.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.za.posttestprakpmob5.R
import com.za.posttestprakpmob5.data.Post
import com.za.posttestprakpmob5.databinding.ItemPostBinding

class PostAdapter(
    private val posts: MutableList<Post>,
    private val onEdit: (Post) -> Unit,
    private val onDelete: (Post) -> Unit
) : RecyclerView.Adapter<PostAdapter.VH>() {

    inner class VH(val binding: ItemPostBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val post = posts[position]

        holder.binding.tvUsername.text = post.username
        holder.binding.tvCaption.text = post.caption

        try {
            if (!post.imageUri.isNullOrEmpty()) {
                Glide.with(holder.itemView.context)
                    .load(Uri.parse(post.imageUri))
                    .placeholder(R.drawable.img_profil_1)
                    .error(R.drawable.img_profil_1)
                    .into(holder.binding.ivPhoto)
            } else {
                val res = post.imageRes ?: R.drawable.img_profil_1
                Glide.with(holder.itemView.context)
                    .load(res)
                    .placeholder(R.drawable.img_profil_1)
                    .error(R.drawable.img_profil_1)
                    .into(holder.binding.ivPhoto)
            }
        } catch (t: Throwable) {
            holder.binding.ivPhoto.setImageResource(R.drawable.img_profil_1)
        }

        holder.binding.btnMenu.setOnClickListener { v ->
            val popup = PopupMenu(v.context, v)
            popup.menuInflater.inflate(R.menu.menu_post_item, popup.menu)
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.action_edit -> {
                        onEdit(post)
                        true
                    }
                    R.id.action_delete -> {
                        onDelete(post)
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }
    }

    override fun getItemCount(): Int = posts.size

    // helpers to mutate list from outside
    fun add(post: Post) {
        posts.add(0, post)
        notifyItemInserted(0)
    }

    fun update(post: Post) {
        val idx = posts.indexOfFirst { it.id == post.id }
        if (idx >= 0) {
            posts[idx] = post
            notifyItemChanged(idx)
        }
    }

    fun remove(post: Post) {
        val idx = posts.indexOfFirst { it.id == post.id }
        if (idx >= 0) {
            posts.removeAt(idx)
            notifyItemRemoved(idx)
        }
    }

    fun setAll(newList: List<Post>) {
        posts.clear()
        posts.addAll(newList)
        notifyDataSetChanged()
    }
}
