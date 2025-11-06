package com.fathir.posttt

import android.content.Context
import android.net.Uri
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.core.net.toUri
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class PostAdapter(
    private val stories: List<Story>,
    private val posts: List<Post>,
    private val onEditClick: (Post) -> Unit,
    private val onDeleteClick: (Post) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val VIEW_TYPE_STORY = 0
        private const val VIEW_TYPE_POST = 1
    }

    override fun getItemViewType(position: Int): Int {
        return if (position == 0) VIEW_TYPE_STORY else VIEW_TYPE_POST
    }

    override fun getItemCount(): Int = posts.size + 1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_STORY) {
            val recyclerView = RecyclerView(parent.context).apply {
                layoutParams = RecyclerView.LayoutParams(
                    RecyclerView.LayoutParams.MATCH_PARENT,
                    100.dpToPx(context)
                )
                layoutManager =
                    LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
                adapter = StoryAdapter(stories)
            }
            object : RecyclerView.ViewHolder(recyclerView) {}
        } else {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_post, parent, false)
            PostViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (getItemViewType(position) == VIEW_TYPE_POST) {
            val post = posts[position - 1]
            (holder as PostViewHolder).bind(post)
        }
    }

    inner class PostViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val user: TextView = itemView.findViewById(R.id.tvUsername)
        private val image: ImageView = itemView.findViewById(R.id.ivPostImage)
        private val caption: TextView = itemView.findViewById(R.id.tvCaption)
        private val btnMore: ImageView = itemView.findViewById(R.id.btnMore)

        fun bind(post: Post) {
            user.text = post.username
            caption.text = post.caption

            try {
                when (val img = post.image) {
                    is Int -> image.setImageResource(img)
                    is String -> image.setImageURI(img.toUri())
                    is Uri -> image.setImageURI(img)
                    else -> image.setImageResource(R.drawable.ic_launcher_foreground)
                }
            } catch (_: Exception) {
                image.setImageResource(R.drawable.ic_launcher_foreground)
            }


            btnMore.setOnClickListener { view ->
                val popup = PopupMenu(view.context, view)
                popup.menuInflater.inflate(R.menu.menu_post, popup.menu)

                popup.setOnMenuItemClickListener { item: MenuItem ->
                    when (item.itemId) {
                        R.id.action_edit -> {
                            onEditClick(post)
                            true
                        }
                        R.id.action_delete -> {
                            onDeleteClick(post)
                            true
                        }
                        else -> false
                    }
                }
                popup.show()
            }
        }
    }


    private fun Int.dpToPx(context: Context): Int =
        (this * context.resources.displayMetrics.density).toInt()
}
