package com.example.team07application.properties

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope


import com.example.team07application.R
import com.example.team07application.properties.data.PropertyDao
import com.example.team07application.relational.property.PropertyWithTenants
import com.example.team07application.relational.property.PropertyWithTenantsBillsAndSuppliers
import kotlinx.coroutines.launch

enum class BottomSheetType {
    NONE,
    DIRECTIONS,
    TENANTS,
    UTILITIES
}

data class PropertyButton(
    val buttonName: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

class PropertyViewModel(
    private val dao: PropertyDao,
    private val propertyId: Long
) : ViewModel() {
    var propertyDetails  by mutableStateOf<PropertyWithTenantsBillsAndSuppliers?>(null)
        private set
    var bottomSheetType by mutableStateOf(BottomSheetType.NONE)
        private set

    init {
        loadPropertyDetails()
    }

    private fun loadPropertyDetails() {
        viewModelScope.launch {
            propertyDetails  = dao.getPropertyWithTenantsBillsAndSuppliers(propertyId)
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
    propertyViewModel: PropertyViewModel,
    modifier: Modifier = Modifier,
) {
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
        BottomSheetType.DIRECTIONS ->
            BottomSheetPopup(
                popupTitle = "Directions to property",
                popupDescription = propertyWithTenants.property.directionsToProperty,
                onClose = propertyViewModel::hideBottomSheet
            )

        BottomSheetType.TENANTS ->
            BottomSheetPopup(
                popupTitle = "Tenants of this property",
                popupDescription = propertyWithTenants.tenants.joinToString(separator = "\n") { tenant ->
                    "- ${tenant.name}" },
                onClose = propertyViewModel::hideBottomSheet
            )

        BottomSheetType.UTILITIES ->
            BottomSheetPopup(
                popupTitle = "Utilities of this property",
                popupDescription = utilitySuppliers.joinToString(separator = "\n") { suppliers ->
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
            onClick = { viewModel.showBottomSheetType(BottomSheetType.DIRECTIONS) },
            contentPadding = PaddingValues(horizontal = 16.dp),
            shape = RoundedCornerShape(12.dp),
            content = {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = "Directions"
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Directions")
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheetPopup(
    onClose: () -> Unit,
    popupTitle: String,
    popupDescription: String?
) {
    val sheetState = rememberModalBottomSheetState()
    val scrollState = rememberScrollState()

    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .padding(20.dp)
                .verticalScroll(scrollState)
        ) {
            Text(
                text = popupTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (popupDescription != null) {
                Text(
                    text = popupDescription,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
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