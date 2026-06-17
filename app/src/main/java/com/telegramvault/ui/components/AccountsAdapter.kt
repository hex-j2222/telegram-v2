package com.telegramvault.ui.components

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.telegramvault.data.model.TelegramAccount
import com.telegramvault.databinding.ItemAccountBinding

class AccountsAdapter(
    private val onItemClick: (TelegramAccount) -> Unit,
    private val onDeleteClick: (TelegramAccount) -> Unit
) : ListAdapter<TelegramAccount, AccountsAdapter.VH>(DIFF) {

    inner class VH(val b: ItemAccountBinding) : RecyclerView.ViewHolder(b.root) {

        fun bind(account: TelegramAccount) {
            // Name
            b.tvName.text = account.displayName

            // Username with @ prefix
            if (account.username.isNotEmpty()) {
                b.tvUsername.text = "@${account.username}"
                b.tvUsername.isVisible = true
            } else {
                b.tvUsername.isVisible = false
            }

            // Phone
            b.tvPhone.text = account.phoneNumber

            // Avatar: load photo or show initials
            val photoPath = account.profilePhotoPath
            if (!photoPath.isNullOrEmpty()) {
                b.ivAvatar.isVisible    = true
                b.tvInitials.isVisible  = false
                Glide.with(b.root)
                    .load(photoPath)
                    .circleCrop()
                    .transition(DrawableTransitionOptions.withCrossFade(200))
                    .into(b.ivAvatar)
            } else {
                b.ivAvatar.isVisible   = false
                b.tvInitials.isVisible = true
                b.tvInitials.text = account.displayName
                    .split(" ")
                    .take(2)
                    .mapNotNull { it.firstOrNull()?.uppercase() }
                    .joinToString("")
                    .ifEmpty { "#" }
            }

            // Clicks
            b.root.setOnClickListener { onItemClick(account) }
            b.btnDelete.setOnClickListener { onDeleteClick(account) }

            // Entrance animation: subtle fade-in per item
            b.root.alpha = 0f
            b.root.translationY = 24f
            b.root.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(280)
                .setStartDelay((adapterPosition * 60L).coerceAtMost(300))
                .start()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemAccountBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) =
        holder.bind(getItem(position))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<TelegramAccount>() {
            override fun areItemsTheSame(a: TelegramAccount, b: TelegramAccount) = a.id == b.id
            override fun areContentsTheSame(a: TelegramAccount, b: TelegramAccount) = a == b
        }
    }
}
