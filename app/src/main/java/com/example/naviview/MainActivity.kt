package com.example.naviview
import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI
import com.example.naviview.R
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val drawer = findViewById<DrawerLayout>(R.id.drawer_layout)
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        val navView = findViewById<NavigationView>(R.id.nav_view)
        val host = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = host.navController
        val config = AppBarConfiguration(
            setOf(R.id.homeFragment,
                R.id.clientesFragment,
                R.id.productosFragment,
                R.id.noticiasFragment,
                R.id.revistasFragment,
                R.id.videosFragment,
                R.id.tiktokFragment),
            drawer
        )
        NavigationUI.setupWithNavController(toolbar, navController, config)
        NavigationUI.setupWithNavController(navView, navController)

        // Menú desplegable de "Clientes": muestra / oculta la opción "Ver clientes"
        val clientesItem = navView.menu.findItem(R.id.menu_clientes)
        navView.setNavigationItemSelectedListener { item ->
            if (item.itemId == R.id.menu_clientes) {
                val abrir = !navView.menu.findItem(R.id.clientesFragment).isVisible
                navView.menu.setGroupVisible(R.id.grupo_clientes, abrir)
                clientesItem.title = if (abrir) "Clientes  ▴" else "Clientes  ▾"
                false // no cierra el drawer ni marca el ítem
            } else {
                val navegado = NavigationUI.onNavDestinationSelected(item, navController)
                drawer.closeDrawer(GravityCompat.START)
                navegado
            }
        }
        // Mantiene marcada la opción correcta (y despliega "Ver clientes" si se está allí)
        navController.addOnDestinationChangedListener { _, destination, _ ->
            if (navView.menu.findItem(destination.id) != null) {
                navView.setCheckedItem(destination.id)
            }
            if (destination.id == R.id.clientesFragment) {
                navView.menu.setGroupVisible(R.id.grupo_clientes, true)
                clientesItem.title = "Clientes  ▴"
            }
        }

        val closeDrawer = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() {
                drawer.closeDrawer(GravityCompat.START)
            }
        }
        onBackPressedDispatcher.addCallback(this, closeDrawer)
        drawer.addDrawerListener(object : DrawerLayout.SimpleDrawerListener() {
            override fun onDrawerSlide(view: View, offset: Float) {
                closeDrawer.isEnabled = offset > 0f
            }
            override fun onDrawerClosed(view: View) {
                closeDrawer.isEnabled = false
            }
        })

        closeDrawer.isEnabled = drawer.isDrawerVisible(GravityCompat.START)
        val content = findViewById<View>(R.id.main_content)
        ViewCompat.setOnApplyWindowInsetsListener(content) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
                    or WindowInsetsCompat.Type.displayCutout())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets



        }


}
}
