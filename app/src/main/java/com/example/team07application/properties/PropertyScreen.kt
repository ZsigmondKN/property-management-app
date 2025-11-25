package com.example.team07application.properties

import android.app.Application
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.team07application.AppDatabase


import com.example.team07application.R
import com.example.team07application.relational.property.PropertyWithTenants
import com.example.team07application.relational.property.PropertyWithTenantsBillsAndSuppliers
import com.example.team07application.ui.components.BottomSheetCreator
import kotlinx.coroutines.launch

enum class BottomSheetType {
    NONE,
    ACCESS_INSTRUCTIONS,
    TENANTS,
    UTILITIES
}

data class PropertyButton(
    val buttonName: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

class PropertyViewModel(app: Application) : AndroidViewModel(app) {
    private val propertyDao = AppDatabase.getDatabase(app.applicationContext).propertyDao()
    var propertyDetails  by mutableStateOf<PropertyWithTenantsBillsAndSuppliers?>(null)
        private set
    var bottomSheetType by mutableStateOf(BottomSheetType.NONE)
        private set

    fun loadPropertyDetails(propertyId: Long) {
        viewModelScope.launch {
            propertyDetails  = propertyDao.getPropertyWithTenantsBillsAndSuppliers(propertyId)
        }
    }

    fun showBottomSheetType(sheetType: BottomSheetType) {
        bottomSheetType = sheetType
    }
    fun hideBottomSheet() {
        bottomSheetType = BottomSheetType.NONE
    }
}

@Composable
fun PropertyScreen(
    propertyWithTenants: PropertyWithTenants,
    propertyId: Long,
    propertyViewModel: PropertyViewModel,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(propertyId) {
        propertyViewModel.loadPropertyDetails(propertyId)
    }

    val bottomSheetType = propertyViewModel.bottomSheetType
    val utilitySuppliers = propertyViewModel.propertyDetails ?.utilitySuppliers ?: emptyList()
    val propertyButtons = listOf(
        PropertyButton("View Tenants", Icons.Filled.Person) { propertyViewModel.showBottomSheetType(BottomSheetType.TENANTS) },
        PropertyButton("Email Tenants", Icons.Filled.MailOutline) { /* TODO */ },
        PropertyButton("View Utilities", Icons.Filled.Build) { propertyViewModel.showBottomSheetType(BottomSheetType.UTILITIES) },
        PropertyButton("View Bills", Icons.Filled.AccountBox) { /* TODO */ }
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colorScheme.background)
    ) {
        PropertyDetails(propertyWithTenants, propertyViewModel)
        ButtonAssigner(propertyButtons)
    }

    when (bottomSheetType) {
        BottomSheetType.ACCESS_INSTRUCTIONS ->
            BottomSheetCreator(
                sheetTitle = "Access instructions",
                sheetDescription = propertyWithTenants.property.accessInstructions,
                onClose = propertyViewModel::hideBottomSheet
            )

        BottomSheetType.TENANTS ->
            BottomSheetCreator(
                sheetTitle = "Tenants of this property",
                sheetDescription = propertyWithTenants.tenants.joinToString(separator = "\n") { tenant ->
                    "- ${tenant.name}" },
                onClose = propertyViewModel::hideBottomSheet
            )

        BottomSheetType.UTILITIES ->
            BottomSheetCreator(
                sheetTitle = "Utilities of this property",
                sheetDescription = utilitySuppliers.joinToString(separator = "\n") { suppliers ->
                    "${suppliers.utilityType}: \n - Supplier: ${suppliers.name}" },
                onClose = propertyViewModel::hideBottomSheet
            )

        BottomSheetType.NONE -> Unit
    }
}

@Composable
fun PropertyDetails(
    propertyWithTenants: PropertyWithTenants,
    viewModel: PropertyViewModel
) {
    Column(
        modifier = Modifier
            .padding(20.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .height(160.dp)
        ) {
            PropertyAddress(
                propertyWithTenants = propertyWithTenants,
                modifier = Modifier.weight(0.4f),
                viewModel = viewModel
            )
            PropertyPicture(modifier = Modifier.weight(0.6f))
        }
    }
}

@Composable
fun PropertyAddress(
    propertyWithTenants: PropertyWithTenants,
    modifier: Modifier = Modifier,
    viewModel: PropertyViewModel,
) {
    Column(
        modifier = modifier.fillMaxHeight(),
    ) {
        Text(propertyWithTenants.property.postcode, fontSize = 22.sp, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(5.dp))
        Button(
            onClick = { /* Handle click */ },
            contentPadding = PaddingValues(horizontal = 16.dp),
            shape = RoundedCornerShape(12.dp),
            content = {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = "Location"
                )
                Text("Map")
            }
        )
        Button(
            // TODO make so it's not required
            onClick = { viewModel.showBottomSheetType(BottomSheetType.ACCESS_INSTRUCTIONS) },
            contentPadding = PaddingValues(horizontal = 16.dp),
            shape = RoundedCornerShape(12.dp),
            content = {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = "Access Instructions"
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Access Instructions")
            }
        )
    }
}

@Composable
fun PropertyPicture(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.property_picture_01),
        contentDescription = "Property picture",
        modifier = modifier
            .fillMaxSize()
    )
}

@Composable
fun ButtonAssigner(buttons: List<PropertyButton>) {
    Column(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(20.dp)
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        buttons.chunked(2).forEach { rowButtons ->
            Row(
                modifier = Modifier.fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                rowButtons.forEach { button ->
                    ButtonCreator(
                        buttonName = button.buttonName,
                        icon = button.icon,
                        onClick = button.onClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun ButtonCreator(
    onClick: () -> Unit,
    buttonName: String,
    modifier: Modifier = Modifier,
    icon: ImageVector) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxHeight(),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.onSecondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondary
        ),
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                modifier = Modifier.size(50.dp),
                contentDescription = buttonName
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = buttonName,
                fontSize = 16.sp
            )
        }
    }
}