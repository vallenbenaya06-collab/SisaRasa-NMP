package com.ubaya.sisarasa.activities

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.ubaya.sisarasa.R
import com.ubaya.sisarasa.adapters.ViewPagerAdapter
import com.ubaya.sisarasa.databinding.ActivityMainBinding
import com.ubaya.sisarasa.fragments.EcoImpactFragment
import com.ubaya.sisarasa.fragments.ExploreFragment
import com.ubaya.sisarasa.fragments.MyOrdersFragment
import com.ubaya.sisarasa.utils.ApiConfig
import com.ubaya.sisarasa.utils.SessionManager

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var exploreFragment: ExploreFragment
    private lateinit var myOrdersFragment: MyOrdersFragment
    private lateinit var ecoImpactFragment: EcoImpactFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarMain)
        supportActionBar?.title = "SisaRasa • Surabaya"

        val toggle = ActionBarDrawerToggle(
            this,
            binding.drawerLayout,
            binding.toolbarMain,
            R.string.drawer_open,
            R.string.drawer_close
        )
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        val user = SessionManager(this).getUser()
        val headerView = binding.navViewMain.getHeaderView(0)
        headerView.findViewById<TextView>(R.id.txtDrawerName).text = user?.name ?: "Food Hero"
        headerView.findViewById<TextView>(R.id.txtDrawerEmail).text =
            user?.email ?: getString(R.string.drawer_tagline)

        exploreFragment = ExploreFragment()
        myOrdersFragment = MyOrdersFragment()
        ecoImpactFragment = EcoImpactFragment()

        val fragments = ArrayList<Fragment>().apply {
            add(exploreFragment)
            add(myOrdersFragment)
            add(ecoImpactFragment)
        }

        binding.viewPagerMain.adapter = ViewPagerAdapter(this, fragments)

        // Two-way sync between ViewPager2 and BottomNavigationView (Week 9)
        binding.viewPagerMain.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                binding.bottomNavMain.menu.getItem(position).isChecked = true
                supportActionBar?.title = when (position) {
                    0 -> "Explore Rescue Bag"
                    1 -> "Tiket Pickup Saya"
                    else -> "Jejak Eco-Impact"
                }
            }
        })

        binding.bottomNavMain.setOnItemSelectedListener { item ->
            binding.viewPagerMain.currentItem = when (item.itemId) {
                R.id.nav_explore -> 0
                R.id.nav_orders -> 1
                else -> 2
            }
            true
        }

        binding.navViewMain.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.drawer_explore -> binding.viewPagerMain.currentItem = 0
                R.id.drawer_orders -> binding.viewPagerMain.currentItem = 1
                R.id.drawer_impact -> binding.viewPagerMain.currentItem = 2
                R.id.drawer_safety -> showFoodSafetyDialog()
                R.id.drawer_server -> startActivity(Intent(this, ServerUrlActivity::class.java))
                R.id.drawer_logout -> confirmLogout()
            }
            binding.drawerLayout.closeDrawer(GravityCompat.START)
            true
        }

        val initialTab = intent.getIntExtra(EXTRA_TAB_INDEX, 0)
        if (initialTab >= 0 && initialTab <= 2) {
            binding.viewPagerMain.currentItem = initialTab
        }
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.toolbar_main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_refresh -> {
                refreshActiveTab()
                true
            }
            R.id.action_safety -> {
                showFoodSafetyDialog()
                true
            }
            R.id.action_server_url -> {
                startActivity(Intent(this, ServerUrlActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun refreshActiveTab() {
        when (binding.viewPagerMain.currentItem) {
            0 -> exploreFragment.fetchMerchants()
            1 -> myOrdersFragment.fetchOrders()
            2 -> ecoImpactFragment.refreshStatsFromServer()
        }
    }

    private fun showFoodSafetyDialog() {
        AlertDialog.Builder(this)
            .setTitle("Jaminan Keamanan Pangan")
            .setMessage(getString(R.string.food_safety_info) + "\n\nSetiap Rescue Bag mencantumkan jam produksi dan batas aman konsumsi agar pembeli selalu tenang.")
            .setPositiveButton("Mengerti", null)
            .show()
    }

    fun openExploreTab() {
        binding.viewPagerMain.currentItem = 0
    }

    private fun confirmLogout() {
        AlertDialog.Builder(this)
            .setTitle("Keluar dari Akun?")
            .setMessage("Kamu yakin ingin keluar dari akun SisaRasa sekarang?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Keluar") { _, _ -> performLogout() }
            .show()
    }

    private fun performLogout() {
        SessionManager(this).logout()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    companion object {
        const val EXTRA_TAB_INDEX = "extra_tab_index"
    }
}
