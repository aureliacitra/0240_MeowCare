package com.example.meowcare.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.meowcare.AppContainer
import com.example.meowcare.R
import com.example.meowcare.ui.auth.AuthViewModel
import com.example.meowcare.ui.auth.LoginScreen
import com.example.meowcare.ui.auth.RegisterScreen
import com.example.meowcare.ui.catatan.CatatanScreen
import com.example.meowcare.ui.catatan.CatatanViewModel
import com.example.meowcare.ui.hewan.HewanDetailScreen
import com.example.meowcare.ui.hewan.HewanScreen
import com.example.meowcare.ui.hewan.HewanViewModel
import com.example.meowcare.ui.home.HomeScreen
import com.example.meowcare.ui.layanan.LayananScreen
import com.example.meowcare.ui.layanan.LayananViewModel
import com.example.meowcare.ui.pelanggan.PelangganScreen
import com.example.meowcare.ui.pelanggan.PelangganViewModel
import com.example.meowcare.ui.profil.ProfilScreen
import com.example.meowcare.ui.profil.ProfilViewModel
import com.example.meowcare.ui.reservasi.ReservasiDetailScreen
import com.example.meowcare.ui.reservasi.ReservasiScreen
import com.example.meowcare.ui.reservasi.ReservasiViewModel
import com.example.meowcare.util.ViewModelFactory

private data class BottomItem(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector
)

// Halaman utama setelah login
private const val HOME_ROUTE = Routes.HOME

// Menu bawah. Profil dibuka dari Beranda, jadi tidak ada di sini.
private val bottomItems = listOf(
    BottomItem(Routes.HOME, R.string.home_menu, Icons.Default.Home),
    BottomItem(Routes.RESERVASI, R.string.menu_reservasi, Icons.Default.DateRange),
    BottomItem(Routes.PELANGGAN, R.string.menu_pelanggan, Icons.Default.Person),
    BottomItem(Routes.HEWAN, R.string.menu_hewan, Icons.Default.Favorite),
    BottomItem(Routes.LAYANAN, R.string.menu_layanan, Icons.Default.Build)
)

@Composable
fun AppNavHost(container: AppContainer) {
    val factory = remember(container) { ViewModelFactory(container) }
    val authViewModel: AuthViewModel = viewModel(factory = factory)

    val isLoggedIn by container.authRepository.isLoggedIn.collectAsState(initial = null)
    val loggedIn = isLoggedIn

    if (loggedIn == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        AppNavGraph(factory = factory, authViewModel = authViewModel, loggedIn = loggedIn)
    }
}

// Menu bawah berbentuk pil yang melayang. Tab aktif tampil sebagai pil berwarna dengan nama.
@Composable
private fun FloatingNavBar(currentRoute: String?, onSelect: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(32.dp),
        color = colors.surface,
        tonalElevation = 3.dp,
        shadowElevation = 8.dp,
        modifier = Modifier
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            bottomItems.forEach { item ->
                val selected = currentRoute == item.route
                val label = stringResource(item.labelRes)
                Surface(
                    onClick = { onSelect(item.route) },
                    shape = RoundedCornerShape(24.dp),
                    color = if (selected) colors.primary else Color.Transparent
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = if (selected) 14.dp else 10.dp,
                            vertical = 10.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = label,
                            tint = if (selected) colors.onPrimary else colors.onSurfaceVariant
                        )
                        if (selected) {
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.onPrimary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppNavGraph(
    factory: ViewModelFactory,
    authViewModel: AuthViewModel,
    loggedIn: Boolean
) {
    val navController = rememberNavController()
    val startDestination = remember { if (loggedIn) HOME_ROUTE else Routes.LOGIN }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = bottomItems.any { it.route == currentRoute } || currentRoute == Routes.PROFIL

    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(HOME_ROUTE) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    // Sesi berakhir (logout atau refresh token gagal): kembali ke login
    LaunchedEffect(loggedIn) {
        val current = navController.currentDestination?.route
        val onAuthScreen = current == Routes.LOGIN || current == Routes.REGISTER
        if (!loggedIn && current != null && !onAuthScreen) {
            navController.navigate(Routes.LOGIN) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp),
        bottomBar = {
            if (showBottomBar) {
                FloatingNavBar(currentRoute = currentRoute, onSelect = navigateTab)
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.LOGIN) {
                LoginScreen(
                    viewModel = authViewModel,
                    onLoginSuccess = {
                        navController.navigate(HOME_ROUTE) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
                )
            }
            composable(Routes.REGISTER) {
                RegisterScreen(
                    viewModel = authViewModel,
                    onRegisterSuccess = { navController.popBackStack() },
                    onNavigateToLogin = { navController.popBackStack() }
                )
            }
            composable(Routes.HOME) {
                HomeScreen(
                    onOpen = navigateTab,
                    onOpenProfil = { navigateTab(Routes.PROFIL) },
                    onLogout = authViewModel::logout
                )
            }
            composable(Routes.RESERVASI) {
                val reservasiViewModel: ReservasiViewModel = viewModel(factory = factory)
                ReservasiScreen(
                    viewModel = reservasiViewModel,
                    onOpenDetail = {
                        navController.navigate(Routes.reservasiDetail(it.id))
                    }
                )
            }
            composable(
                route = Routes.RESERVASI_DETAIL,
                arguments = listOf(
                    navArgument(Routes.ARG_RESERVASI_ID) { type = NavType.IntType }
                )
            ) { entry ->
                val reservasiId = entry.arguments?.getInt(Routes.ARG_RESERVASI_ID)
                    ?: return@composable
                // Pakai ViewModel yang sama dengan daftar reservasi agar datanya ikut diperbarui
                val listEntry = remember(entry) {
                    navController.getBackStackEntry(Routes.RESERVASI)
                }
                val reservasiViewModel: ReservasiViewModel = viewModel(
                    viewModelStoreOwner = listEntry,
                    factory = factory
                )
                ReservasiDetailScreen(
                    viewModel = reservasiViewModel,
                    reservasiId = reservasiId,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.PELANGGAN) {
                val pelangganViewModel: PelangganViewModel = viewModel(factory = factory)
                // Dipakai untuk menampilkan hewan milik pelanggan di daftar dan detail pelanggan
                val hewanViewModel: HewanViewModel = viewModel(
                    key = "hewan-pelanggan",
                    factory = factory
                )
                PelangganScreen(
                    viewModel = pelangganViewModel,
                    hewanViewModel = hewanViewModel
                )
            }
            composable(Routes.HEWAN) {
                val hewanViewModel: HewanViewModel = viewModel(factory = factory)
                HewanScreen(
                    viewModel = hewanViewModel,
                    onOpenDetail = { navController.navigate(Routes.hewanDetail(it.id)) }
                )
            }
            composable(
                route = Routes.HEWAN_DETAIL,
                arguments = listOf(
                    navArgument(Routes.ARG_HEWAN_ID) { type = NavType.IntType }
                )
            ) { entry ->
                val hewanId = entry.arguments?.getInt(Routes.ARG_HEWAN_ID) ?: return@composable
                // Pakai ViewModel yang sama dengan daftar hewan agar datanya ikut diperbarui
                val listEntry = remember(entry) {
                    navController.getBackStackEntry(Routes.HEWAN)
                }
                val hewanViewModel: HewanViewModel = viewModel(
                    viewModelStoreOwner = listEntry,
                    factory = factory
                )
                HewanDetailScreen(
                    viewModel = hewanViewModel,
                    hewanId = hewanId,
                    onBack = { navController.popBackStack() },
                    onOpenCatatan = { navController.navigate(Routes.catatan(it.id, it.nama)) }
                )
            }
            composable(Routes.LAYANAN) {
                val layananViewModel: LayananViewModel = viewModel(factory = factory)
                LayananScreen(viewModel = layananViewModel)
            }
            composable(Routes.PROFIL) {
                val profilViewModel: ProfilViewModel = viewModel(factory = factory)
                ProfilScreen(viewModel = profilViewModel)
            }
            composable(Routes.CATATAN_SEMUA) {
                val catatanViewModel: CatatanViewModel = viewModel(
                    key = "catatan-semua",
                    factory = factory.forCatatan(CatatanViewModel.SEMUA_HEWAN)
                )
                CatatanScreen(
                    viewModel = catatanViewModel,
                    namaHewan = "",
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = Routes.CATATAN,
                arguments = listOf(
                    navArgument(Routes.ARG_HEWAN_ID) { type = NavType.IntType },
                    navArgument(Routes.ARG_NAMA_HEWAN) { type = NavType.StringType }
                )
            ) { entry ->
                val hewanId = entry.arguments?.getInt(Routes.ARG_HEWAN_ID) ?: return@composable
                val namaHewan = entry.arguments?.getString(Routes.ARG_NAMA_HEWAN).orEmpty()
                val catatanViewModel: CatatanViewModel = viewModel(
                    key = "catatan-$hewanId",
                    factory = factory.forCatatan(hewanId)
                )
                CatatanScreen(
                    viewModel = catatanViewModel,
                    namaHewan = namaHewan,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}