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
import androidx.compose.runtime.collectAsState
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
import androidx.lifecycle.viewmodel.compose.viewModel


import com.example.team07application.R
import com.example.team07application.properties.data.PropertyDao
import com.example.team07application.relational.property.PropertyWithBills
import com.example.team07application.relational.property.PropertyWithTenants
import com.example.team07application.tenant.data.Tenant
import com.example.team07application.bills.data.Bill
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class PropertyUiState {
    object Idle : PropertyUiState()
    object ShowDirections : PropertyUiState()
    object ShowTenants : PropertyUiState()
    object ShowUtilities : PropertyUiState()
}

class PropertyViewModel(
    private val dao: PropertyDao,
    private val propertyId: Long
) : ViewModel() {
    private val _bills = MutableStateFlow<PropertyWithBills?>(null)
    val bills: StateFlow<PropertyWithBills?> = _bills

    var uiState by mutableStateOf<PropertyUiState>(PropertyUiState.Idle)
        private set

    init {
        loadBills()
    }

    private fun loadBills() {
        viewModelScope.launch {
            // TODO I'm overfitting here
            // TODO Add utility supplier data type
            _bills.value = dao.getPropertyWithBills(propertyId)
        }
    }

    fun updateUiState(state: PropertyUiState) {
        uiState = state
    }
}

@Composable
fun PropertyScreen(
    property: PropertyWithTenants,
    dao: PropertyDao,
    modifier: Modifier = Modifier,
) {
    val viewModel: PropertyViewModel = viewModel {
        PropertyViewModel(dao, property.property.id)
    }
    val uiState = viewModel.uiState

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colorScheme.background)
    ) {
        PropertyDetails(property, uiState, viewModel)
        ButtonAssigner(viewModel)
    }
}

@Composable
fun PropertyDetails(
    property: PropertyWithTenants,
    uiState: PropertyUiState,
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
                property = property,
                modifier = Modifier.weight(0.4f),
                uiState = uiState,
                viewModel = viewModel
            )
            PropertyPicture(modifier = Modifier.weight(0.6f))
        }
    }
}

@Composable
fun PropertyAddress(
    property: PropertyWithTenants,
    modifier: Modifier = Modifier,
    uiState: PropertyUiState,
    viewModel: PropertyViewModel
) {
    val bills = viewModel.bills.collectAsState().value?.bills ?: emptyList()

    Column(
        modifier = modifier.fillMaxHeight(),
    ) {
        Text(property.property.postcode, fontSize = 22.sp, color = MaterialTheme.colorScheme.onBackground)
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
            onClick = { viewModel.updateUiState(PropertyUiState.ShowDirections) },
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

        when (uiState) {
            is PropertyUiState.ShowDirections -> {
                DirectionsBottomSheet(
                    directions = property.property.directionsToProperty,
                    onClose = { viewModel.updateUiState(PropertyUiState.Idle) }
                )
            }

            is PropertyUiState.ShowTenants -> {
                ViewTenantsBottomSheet(
                    tenants = property.tenants,
                    onClose = { viewModel.updateUiState(PropertyUiState.Idle) }
                )
            }
            is PropertyUiState.ShowUtilities -> {
                ViewUtilitiesBottomSheet(
                    bills = bills,
                    onClose = { viewModel.updateUiState(PropertyUiState.Idle) }
                )
            }

            PropertyUiState.Idle -> Unit
        }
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
fun DirectionsBottomSheet(onClose: () -> Unit, directions: String?) {
    val popupTitle = "Directions to property"
    BottomSheetPopup(onClose, popupTitle, directions)
}

@Composable
fun ViewTenantsBottomSheet(onClose: () -> Unit, tenants: List<Tenant>) {
    val popupTitle = "Tenants of this property"
    val popupDescription = tenants.joinToString(separator = "\n") { tenant ->
        "- ${tenant.name}"
    }
    BottomSheetPopup(onClose, popupTitle, popupDescription)
}

@Composable
fun ViewUtilitiesBottomSheet(onClose: () -> Unit, bills: List<Bill>) {
    val popupTitle = "Utilities of this property"
    val popupDescription = bills.joinToString(separator = "\n") { bill ->
        "${bill.utilityType}: \n - Supplier: ${bill.utilitySupplier}"
    }
    BottomSheetPopup(onClose, popupTitle, popupDescription)
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheetPopup(onClose: () -> Unit, popupTitle: String, popupDescription: String?) {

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
fun ButtonAssigner(viewModel: PropertyViewModel) {
    Column(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(20.dp)
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            ButtonCreator(
                onClick = { viewModel.updateUiState(PropertyUiState.ShowTenants) },
                buttonName = "View Tenants",
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Person
            )
            ButtonCreator(
                onClick = { /* TODO */ },
                buttonName = "Email Tenants",
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.MailOutline
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            ButtonCreator(
                onClick = { viewModel.updateUiState(PropertyUiState.ShowUtilities) },
                buttonName = "View Utilities",
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Build
            )
            ButtonCreator(
                onClick = { /* TODO */ },
                buttonName = "View Bills",
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.AccountBox
            )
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