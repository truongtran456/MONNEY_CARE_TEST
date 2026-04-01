package com.example.monney_care.presentation

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.monney_care.R
import com.example.monney_care.databinding.ActivityMainBinding
import com.example.monney_care.presentation.add_transaction.AddTransactionDialog
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupWindowInsets()
        setupFabButton()
        setupNavigation()
    }

    private fun setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            binding.navHostFragment.setPadding(0, systemBars.top, 0, 0)

            // Don't add padding to bottomAppBar - let it sit flush at bottom
            // The system will handle the navigation bar automatically

            insets
        }
    }

    private fun setupFabButton() {
        binding.fabAdd.setOnClickListener {
            val navHostFragment = supportFragmentManager
                .findFragmentById(R.id.nav_host_fragment) as? NavHostFragment

            val currentFragment = navHostFragment?.childFragmentManager?.fragments?.firstOrNull()

            currentFragment?.let {
                AddTransactionDialog().show(it.childFragmentManager, "AddTransactionDialog")
            }
        }
    }

    private fun setupNavigation() { //navigation bottom
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        // Kết nối BottomNavigationView với NavController
        binding.bottomNavigation.setupWithNavController(navController)
    }
}
