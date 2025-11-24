package com.example.team07application

import android.location.LocationManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.HolidayVillage
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.HolidayVillage
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import com.example.team07application.bills.BillsScreen
import com.example.team07application.properties.PropertiesScreen
import com.example.team07application.ui.theme.Team07ApplicationTheme
import com.example.team07application.utils.Navigator
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import com.example.team07application.location.GeoLocationService
import com.example.team07application.location.LocationViewModel

class MainActivity : ComponentActivity() {
    private var geoLocationService: GeoLocationService? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (!hasPermission()) {
            requestFineLocationPermission()
        }
        val locationViewModel = LocationViewModel()
        var geoLocationService = GeoLocationService(this, locationViewModel)

        setContent {
            val context = LocalContext.current
            val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

            val navigator = remember { Navigator() }

            Team07ApplicationTheme {
                // This acts similarly to React Context and Providers,
                // it makes the navigator a singleton accessible by all descendants
                CompositionLocalProvider(
                    LocalNavigator provides navigator,
                    LocalLocationViewModel provides locationViewModel
                    ) {
                    NavigationScaffold()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        geoLocationService?.start()
    }
    override fun onPause() {
        super.onPause()
        geoLocationService?.stop()
    }
    private val GPS_LOCATION_PERMISSION_REQUEST = 1
    private fun requestFineLocationPermission() {
        ActivityCompat.requestPermissions(this,
            arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION,
                android.Manifest.permission.ACCESS_COARSE_LOCATION),
            GPS_LOCATION_PERMISSION_REQUEST
        )
    }

    private fun hasPermission(): Boolean {
        return PackageManager.PERMISSION_GRANTED ==
                ActivityCompat.checkSelfPermission(
                    applicationContext, android.Manifest.permission.ACCESS_FINE_LOCATION)
    }


}

enum class ScreenID {
    PROPERTIES,
    BILLS
}

data class NavigationComponent(
    val title: String,
    val iconFilled: ImageVector,
    val iconOutline: ImageVector,
    val screenID: ScreenID

) {
    @Composable
    fun iconStyled(selected: Boolean) {
        if (selected)
            Icon(iconFilled, contentDescription = title)
        else
            Icon(iconOutline, contentDescription = title)

    }
}

val navigationList = listOf(
    NavigationComponent("Properties", Icons.Filled.HolidayVillage, Icons.Outlined.HolidayVillage, ScreenID.PROPERTIES),
    NavigationComponent("Bills", Icons.Filled.Description, Icons.Outlined.Description, ScreenID.BILLS)
)


@Composable
fun NavigationComponents(
    navigator: Navigator
) {
    NavigationBar {
        navigationList.forEach { navigation ->
            // Check the whole stack so that sub-pages do not cause the primary navigation
            // to become unselected
            val isSelected = navigator.routeStack.any { it.title == navigation.title }

            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    when (navigation.screenID) {
                        ScreenID.PROPERTIES -> navigator.clearTo("Properties") {
                            padding -> PropertiesScreen(modifier = Modifier.padding(padding))
                        }
                        ScreenID.BILLS -> navigator.clearTo("Bills") {
                            padding -> BillsScreen(innerPadding = padding)
                        }
                    }
                },
                icon = { navigation.iconStyled(isSelected) },
                label = { Text(navigation.title) }
            )
        }
    }
}

val LocalNavigator = staticCompositionLocalOf<Navigator> {
    error("Navigator not found")
}

val LocalLocationViewModel = staticCompositionLocalOf<LocationViewModel> {
    error("LocationViewModel not provided")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavigationScaffold() {
    val navigator = LocalNavigator.current

    // Initialise navigator by going to the main properties page
    if (navigator.current == null) {
        navigator.to("Properties") { padding -> PropertiesScreen(modifier = Modifier.padding(padding)) }
    }

    // This will catch android swipe gestures
    BackHandler(enabled = navigator.routeStack.size > 1) {
        navigator.pop()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(navigator.current?.title ?: "") },
                navigationIcon = {
                    if (navigator.routeStack.size > 1) {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(Icons.Filled.ArrowBackIosNew, contentDescription = "Back")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        bottomBar = {
            NavigationComponents(navigator)
        },
        modifier = Modifier.fillMaxSize(),
    ) { innerPadding ->
        navigator.current?.content?.invoke(innerPadding)
    }
}