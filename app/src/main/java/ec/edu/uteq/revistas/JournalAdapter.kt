package ec.edu.uteq.revistas

import android.text.Html
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class JournalAdapter(
    private val onJournalClick: (Journal) -> Unit
) : RecyclerView.Adapter<JournalAdapter.JournalViewHolder>() {
    private val journals = mutableListOf<Journal>()

    fun submitJournals(items: List<Journal>) {
        journals.clear()
        journals.addAll(items)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JournalViewHolder {
        val context = parent.context
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(context.dp(12), context.dp(12), context.dp(12), context.dp(12))
            setBackgroundColor(0xFFFFFFFF.toInt())
        }
        val cover = ImageView(context).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = "Portada de la revista"
        }
        row.addView(
            cover,
            LinearLayout.LayoutParams(context.dp(88), context.dp(116)).apply {
                marginEnd = context.dp(14)
            }
        )

        val text = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
        }
        val name = TextView(context).apply {
            textSize = 18f
            setTextColor(0xFF173B32.toInt())
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
        val description = TextView(context).apply {
            textSize = 14f
            setTextColor(0xFF4A5753.toInt())
            maxLines = 4
        }
        text.addView(name)
        text.addView(description, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = context.dp(6)
        })
        row.addView(text, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        return JournalViewHolder(row, cover, name, description)
    }

    override fun onBindViewHolder(holder: JournalViewHolder, position: Int) {
        val journal = journals[position]
        holder.name.text = journal.name
        holder.description.text = Html.fromHtml(journal.description).toString().trim()
        Glide.with(holder.cover)
            .load(journal.coverUrl.takeIf(String::isNotBlank))
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_gallery)
            .into(holder.cover)
        holder.itemView.setOnClickListener { onJournalClick(journal) }
    }

    override fun getItemCount(): Int = journals.size

    class JournalViewHolder(
        itemView: android.view.View,
        val cover: ImageView,
        val name: TextView,
        val description: TextView
    ) : RecyclerView.ViewHolder(itemView)
}

private fun android.content.Context.dp(value: Int): Int =
    (value * resources.displayMetrics.density).toInt()
