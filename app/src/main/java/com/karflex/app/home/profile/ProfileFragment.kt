package com.karflex.app.home.profile

import android.content.Intent
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.text.style.ForegroundColorSpan
import android.text.style.TextAppearanceSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.text.buildSpannedString
import androidx.core.text.inSpans
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.karflex.app.R
import com.karflex.app.auth.openLoginClearingTask
import com.karflex.app.core.session.SessionManager
import com.karflex.app.core.settings.ThemeMode
import com.karflex.app.core.settings.ThemePreference
import com.karflex.app.data.db.KarFlexDbHelper
import com.karflex.app.data.model.User
import com.karflex.app.data.user.UserRepository
import com.karflex.app.databinding.FragmentProfileBinding
import com.karflex.app.history.RentalHistoryActivity
import com.karflex.app.location.LocationActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** US-08: account info plus the way to Rental History, Store Location and Log out. */
class ProfileFragment : Fragment() {
    private var binding: FragmentProfileBinding? = null
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        val viewBinding = FragmentProfileBinding.inflate(inflater, container, false)
        binding = viewBinding
        return viewBinding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())
        val viewBinding = binding ?: return
        viewBinding.profileMenuHistory.setOnClickListener {
            startActivity(Intent(requireContext(), RentalHistoryActivity::class.java))
        }
        viewBinding.profileMenuLocation.setOnClickListener {
            startActivity(Intent(requireContext(), LocationActivity::class.java))
        }
        viewBinding.profileMenuTheme.setOnClickListener { chooseTheme() }
        viewBinding.profileMenuLogout.setOnClickListener { confirmLogout() }
        showThemeRow()
        loadUser()
    }

    private fun loadUser() {
        val userId = sessionManager.currentValid(System.currentTimeMillis())?.userId ?: return
        val repository = UserRepository(KarFlexDbHelper.getInstance(requireContext()))
        viewLifecycleOwner.lifecycleScope.launch {
            val user =
                withContext(Dispatchers.IO) {
                    try {
                        repository.findById(userId)
                    } catch (_: SQLiteException) {
                        null
                    }
                }
            if (user == null) {
                // The account behind this session is gone: the session is meaningless now.
                logout()
            } else {
                bind(user)
            }
        }
    }

    private fun bind(user: User) {
        val viewBinding = binding ?: return
        viewBinding.profileAvatar.text = initialOf(user.username)
        viewBinding.profileUsername.text = user.username
        viewBinding.profilePhone.text = user.phoneNumber
        viewBinding.profileHeader.isVisible = true
    }

    private fun themeLabel(mode: ThemeMode): Int =
        when (mode) {
            ThemeMode.SYSTEM -> R.string.theme_system
            ThemeMode.LIGHT -> R.string.theme_light
            ThemeMode.DARK -> R.string.theme_dark
        }

    /** "Theme" on the first line, the current choice in secondary text below it. */
    private fun showThemeRow() {
        val row = binding?.profileMenuTheme ?: return
        val context = requireContext()
        val title = getString(R.string.profile_menu_theme)
        val value = getString(themeLabel(ThemePreference(context).current()))
        row.text =
            buildSpannedString {
                append(title)
                append('\n')
                inSpans(
                    TextAppearanceSpan(context, R.style.TextAppearance_KarFlex_Sm),
                    ForegroundColorSpan(ContextCompat.getColor(context, R.color.text_secondary)),
                ) { append(value) }
            }
        row.contentDescription = "$title, $value"
    }

    private fun chooseTheme() {
        val preference = ThemePreference(requireContext())
        val modes = ThemeMode.entries
        val labels = modes.map { getString(themeLabel(it)) }.toTypedArray()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.dialog_theme_title)
            .setSingleChoiceItems(labels, modes.indexOf(preference.current())) { dialog, which ->
                dialog.dismiss()
                val chosen = modes[which]
                if (chosen != preference.current()) preference.set(chosen)
            }.show()
    }

    private fun confirmLogout() {
        val context = requireContext()
        val dialog =
            MaterialAlertDialogBuilder(context)
                .setTitle(R.string.dialog_logout_title)
                .setMessage(R.string.dialog_logout_body)
                .setPositiveButton(R.string.dialog_logout_confirm) { _, _ -> logout() }
                .setNegativeButton(R.string.dialog_logout_keep, null)
                .show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(ContextCompat.getColor(context, R.color.error))
    }

    /** Clears the session and opens Login as the only screen, so Back cannot return to Home (US-08). */
    private fun logout() {
        sessionManager.clear()
        activity?.openLoginClearingTask()
    }

    override fun onDestroyView() {
        binding = null
        super.onDestroyView()
    }

    private companion object {
        /** First character of the username, uppercased; safe for emoji/surrogate pairs. */
        fun initialOf(username: String): String {
            if (username.isEmpty()) return ""
            val end = username.offsetByCodePoints(0, 1)
            return username.substring(0, end).uppercase()
        }
    }
}
