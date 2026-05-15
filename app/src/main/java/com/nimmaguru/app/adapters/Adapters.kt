package com.nimmaguru.app.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.nimmaguru.app.R
import com.nimmaguru.app.databinding.*
import com.nimmaguru.app.models.*

// ─── FEATURED GURU ADAPTER ────────────────────────────────────────────────────
class FeaturedGuruAdapter(
    private val gurus: List<Guru>,
    private val onClick: (Guru) -> Unit
) : RecyclerView.Adapter<FeaturedGuruAdapter.VH>() {

    inner class VH(val binding: ItemFeaturedGuruBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        ItemFeaturedGuruBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun getItemCount() = gurus.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val guru = gurus[position]
        with(holder.binding) {
            tvName.text = guru.name
            tvNameKannada.text = guru.nameKannada
            tvProfession.text = guru.profession
            tvVillage.text = "📍 ${guru.village}"
            tvRating.text = "⭐ ${String.format("%.1f", guru.rating)}"
            tvThankYouCount.text = "🙏 ${guru.thankYouCount}"
            tvSkills.text = guru.skills.take(3).joinToString(" • ")
            if (guru.isVerified) ivVerified.visibility = View.VISIBLE else ivVerified.visibility = View.GONE

            Glide.with(root.context)
                .load(guru.photoUrl)
                .placeholder(R.drawable.ic_guru_placeholder)
                .circleCrop()
                .into(ivPhoto)

            root.setOnClickListener { onClick(guru) }
        }
    }
}

// ─── GURU LIST ADAPTER (Search Results) ───────────────────────────────────────
class GuruListAdapter(
    private val onClick: (Guru) -> Unit
) : ListAdapter<Guru, GuruListAdapter.VH>(GuruDiffCallback()) {

    inner class VH(val binding: ItemGuruListBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        ItemGuruListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: VH, position: Int) {
        val guru = getItem(position)
        with(holder.binding) {
            tvName.text = guru.name
            tvNameKannada.text = guru.nameKannada
            tvProfession.text = guru.profession
            tvVillage.text = "📍 ${guru.village}, ${guru.street}"
            tvSkills.text = guru.skills.take(3).joinToString(" • ")
            tvRating.text = "⭐ ${String.format("%.1f", guru.rating)} (${guru.reviewCount})"
            tvThankYouCount.text = "🙏 ${guru.thankYouCount}"
            if (guru.isVerified) ivVerified.visibility = View.VISIBLE else ivVerified.visibility = View.GONE

            Glide.with(root.context)
                .load(guru.photoUrl)
                .placeholder(R.drawable.ic_guru_placeholder)
                .circleCrop()
                .into(ivPhoto)

            // Free hours
            tvFreeHours.text = if (guru.freeHours.isNotEmpty())
                "🕐 ${guru.freeHours.first()}" else "Contact for schedule"

            root.setOnClickListener { onClick(guru) }
        }
    }
}

class GuruDiffCallback : DiffUtil.ItemCallback<Guru>() {
    override fun areItemsTheSame(oldItem: Guru, newItem: Guru) = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Guru, newItem: Guru) = oldItem == newItem
}

// ─── WALL OF FAME ADAPTER ─────────────────────────────────────────────────────
class WallOfFameAdapter(
    private val gurus: List<Guru>,
    private val onClick: (Guru) -> Unit
) : RecyclerView.Adapter<WallOfFameAdapter.VH>() {

    inner class VH(val binding: ItemWallOfFameBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        ItemWallOfFameBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun getItemCount() = gurus.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val guru = gurus[position]
        with(holder.binding) {
            tvRank.text = "#${position + 1}"
            tvName.text = guru.name
            tvNameKannada.text = guru.nameKannada
            tvProfession.text = guru.profession
            tvVillage.text = guru.village
            tvThankYouCount.text = "${guru.thankYouCount} 🙏"
            tvRating.text = "⭐ ${String.format("%.1f", guru.rating)}"

            // Special styling for top 3
            when (position) {
                0 -> tvRank.setTextColor(root.context.getColor(R.color.gold))
                1 -> tvRank.setTextColor(root.context.getColor(R.color.silver))
                2 -> tvRank.setTextColor(root.context.getColor(R.color.bronze))
                else -> tvRank.setTextColor(root.context.getColor(R.color.textSecondary))
            }

            Glide.with(root.context)
                .load(guru.photoUrl)
                .placeholder(R.drawable.ic_guru_placeholder)
                .circleCrop()
                .into(ivPhoto)

            root.setOnClickListener { onClick(guru) }
        }
    }
}

// ─── APPRECIATION ADAPTER ─────────────────────────────────────────────────────
class AppreciationAdapter(
    private val items: List<Appreciation>
) : RecyclerView.Adapter<AppreciationAdapter.VH>() {

    inner class VH(val binding: ItemAppreciationBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        ItemAppreciationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        with(holder.binding) {
            tvStudentName.text = item.fromStudentName
            tvMessage.text = item.message
            if (item.messageKannada.isNotEmpty()) {
                tvMessageKannada.text = item.messageKannada
                tvMessageKannada.visibility = View.VISIBLE
            }
            tvSubject.text = item.subject
            item.timestamp?.let {
                tvTime.text = android.text.format.DateUtils.getRelativeTimeSpanString(
                    it.toDate().time, System.currentTimeMillis(),
                    android.text.format.DateUtils.MINUTE_IN_MILLIS
                ).toString()
            }

            Glide.with(root.context)
                .load(item.fromStudentPhoto)
                .placeholder(R.drawable.ic_student_placeholder)
                .circleCrop()
                .into(ivStudentPhoto)
        }
    }
}

// ─── SESSION ADAPTER ──────────────────────────────────────────────────────────
class SessionAdapter(
    private var sessions: List<com.nimmaguru.app.models.Session>
) : RecyclerView.Adapter<SessionAdapter.VH>() {

    inner class VH(val binding: ItemSessionBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        ItemSessionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun getItemCount() = sessions.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val session = sessions[position]
        with(holder.binding) {
            tvTitle.text = session.title
            tvSubject.text = session.skill
            tvVenue.text = "📍 ${session.venue}, ${session.village}"
            tvTime.text = "🕐 ${session.startTime} - ${session.endTime}"
            tvGuruName.text = "By ${session.guruName}"
            tvEnrolled.text = "${session.enrolledCount}/${session.maxStudents} enrolled"

            if (session.isOnline) {
                tvOnline.visibility = View.VISIBLE
            }
        }
    }

    fun updateList(newList: List<com.nimmaguru.app.models.Session>) {
        sessions = newList
        notifyDataSetChanged()
    }
}

// ─── SKILL CHIP ADAPTER ───────────────────────────────────────────────────────
class SkillChipAdapter(
    private val skills: List<Skill>,
    private val onClick: (Skill) -> Unit
) : RecyclerView.Adapter<SkillChipAdapter.VH>() {

    inner class VH(val binding: ItemSkillChipBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        ItemSkillChipBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun getItemCount() = skills.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val skill = skills[position]
        holder.binding.chip.text = "${skill.icon} ${skill.name}"
        holder.binding.root.setOnClickListener { onClick(skill) }
    }
}

// ─── ONBOARDING ADAPTER ───────────────────────────────────────────────────────
class OnboardingAdapter(
    private val pages: List<com.nimmaguru.app.models.OnboardingPage>
) : RecyclerView.Adapter<OnboardingAdapter.VH>() {

    inner class VH(val binding: ItemOnboardingBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        ItemOnboardingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun getItemCount() = pages.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val page = pages[position]
        with(holder.binding) {
            tvTitle.text = page.title
            tvTitleKannada.text = page.titleKannada
            tvDescription.text = page.description
            tvDescriptionKannada.text = page.descriptionKannada
            root.setBackgroundColor(android.graphics.Color.parseColor(page.backgroundColor))
        }
    }
}
