package com.example.team07application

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
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.HolidayVillage
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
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
import com.example.team07application.properties.list.PropertyListScreen
import com.example.team07application.tenantbills.TenantBillsScreen
import com.example.team07application.ui.theme.Team07ApplicationTheme
import com.example.team07application.utilitybills.UtilityBillsListScreen
import com.example.team07application.utils.Navigator
import android.Manifest
import android.content.Context
import com.example.team07application.location.GeoLocationService
import com.example.team07application.location.LocationViewModel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import android.content.Intent
import android.provider.Settings
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.activity.viewModels

class MainActivity : ComponentActivity() {
    var geoLocationService: GeoLocationService? = null
    private var shouldShowPermissionDialog = mutableStateOf(false)
    val locationViewModel: LocationViewModel by viewModels()
    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        val fine = result[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarse = result[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false

        if (!(fine || coarse)) {
            shouldShowPermissionDialog.value = true
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (locationViewModel.hasPermission(this)) {
            GeoLocationService(this, locationViewModel)
        } else{
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }

        setContent {
            val context = LocalContext.current
             val navigator = remember { Navigator() }
            Team07ApplicationTheme {
                // This acts similarly to React Context and Providers,
                // it makes the navigator a singleton accessible by all descendants
                CompositionLocalProvider(
                    LocalNavigator provides navigator,
                    LocalLocationViewModel provides locationViewModel
                ) {
                    NavigationScaffold()
                    if (shouldShowPermissionDialog.value) {
                        PermissionSettings(
                            context = context,
                            onDismiss = { shouldShowPermissionDialog.value = false }
                        )
                    }
                }
            }
        }
    }
    override fun onResume() {
        super.onResume()
        if (locationViewModel.hasPermission(this)) {
            GeoLocationService(this, locationViewModel)
        }
        Log.i(this::class.simpleName, "Resume")
        geoLocationService?.start()

    }
    override fun onPause() {
        super.onPause()
        Log.i(this::class.simpleName, "Pause")
        geoLocationService?.stop()
    }
}

@Composable
fun PermissionSettings(context: Context, onDismiss: () -> Unit){
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Location Permission Required") },
        text = {
            Text("Location permission has been denied. Please enable it in app settings so the app functions as intended.")
        },
        confirmButton = {
            TextButton(onClick = {
                context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                })
                onDismiss()
            }) {
                Text("Open Settings")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}





enum class ScreenID {
    PROPERTIES,
    UTILITY_BILLS,
    TENANT_BILLS
}

data class NavigationComponent(
    val title: String,
    val iconFilled: ImageVector,
    val iconOutline: ImageVector,
    val screenID: ScreenID

) {
    @Composable
    fun IconStyled(selected: Boolean) {
        if (selected)
            Icon(iconFilled, contentDescription = title)
        else
            Icon(iconOutline, contentDescription = title)

    }
}

val navigationList = listOf(
    NavigationComponent("Properties", Icons.Filled.HolidayVillage, Icons.Outlined.HolidayVillage, ScreenID.PROPERTIES),
    NavigationComponent("Utility Bills", Icons.Filled.Receipt, Icons.Outlined.Receipt, ScreenID.UTILITY_BILLS),
    NavigationComponent("Tenant Bills", Icons.Filled.Description, Icons.Outlined.Description, ScreenID.TENANT_BILLS)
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
                        ScreenID.PROPERTIES -> navigator.clearTo("Properties", content = {
                            padding -> PropertyListScreen(modifier = Modifier.padding(padding))
                        })
                        ScreenID.UTILITY_BILLS -> navigator.clearTo("Utility Bills", content = {
                            padding ->
                            UtilityBillsListScreen(innerPadding = padding)
                        })
                        ScreenID.TENANT_BILLS -> navigator.clearTo("Tenant Bills", content = {
                            padding ->
                            TenantBillsScreen(innerPadding = padding)
                        })
                    }
                },
                icon = { navigation.IconStyled(isSelected) },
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

    val showDiscardDialog = remember { mutableStateOf(false) }

    // Initialise navigator by going to the Utility Bills page
    if (navigator.current == null) {
        navigator.to("Utility Bills", content = { padding -> UtilityBillsListScreen(innerPadding = padding) })
    }

    // This will catch android swipe gestures
    BackHandler(enabled = navigator.routeStack.size > 1) {
        if (navigator.hasPendingChanges) {
            showDiscardDialog.value = true
        } else {
            navigator.pop()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(navigator.current?.title ?: "") },
                navigationIcon = {
                    if (navigator.routeStack.size > 1) {
                        IconButton(onClick = {
                            if (navigator.hasPendingChanges) {
                                showDiscardDialog.value = true
                            } else {
                                navigator.pop()
                            }
                        }) {
                            Icon(Icons.Filled.ArrowBackIosNew, contentDescription = "Back")
                        }
                    }
                },
                // Render an optional icon button provided by the current page
                actions = {
                    val currentEntry = navigator.current

                    // Check for multiple buttons
                    if (currentEntry?.topButtons != null) {
                        currentEntry.topButtons.invoke(this)
                    } else {
                        // Use the current NavEntry's topButtonIcon if present
                        val topIcon = navigator.current?.topButtonIcon
                        if (topIcon != null) {
                            IconButton(
                                onClick = { navigator.clickTopButton() }, colors = IconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    disabledContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(
                                        alpha = 0.3f
                                    ),
                                    disabledContentColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(
                                        alpha = 0.3f
                                    )
                                )
                            ) {
                                topIcon()
                            }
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

    // Confirmation dialog for discarding pending changes
    if (showDiscardDialog.value) {
        AlertDialog(
             onDismissRequest = { showDiscardDialog.value = false },
             title = { Text("You have pending changes") },
             text = { Text("You have pending changes, do you wish to discard them? Any unsaved changes will be lost") },
             confirmButton = {
                 TextButton(onClick = {
                     navigator.hasPendingChanges = false
                     showDiscardDialog.value = false
                     navigator.pop()
                 }) {
                     Text("Discard")
                 }
             },
             dismissButton = {
                 TextButton(onClick = {
                     showDiscardDialog.value = false
                 }) {
                     Text("Continue Editing")
                 }
             }
         )
     }
 }
