package com.example.team07application.properties

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope


import com.example.team07application.R
import com.example.team07application.properties.data.PropertyDao
import com.example.team07application.relational.property.PropertyTenantCrossRef
import com.example.team07application.relational.property.PropertyUtilitySupplierCrossRef
import com.example.team07application.relational.property.PropertyWithTenants
import com.example.team07application.relational.property.PropertyWithTenantsBillsAndSuppliers
import com.example.team07application.tenant.data.Tenant
import com.example.team07application.tenant.data.TenantDao
import com.example.team07application.utilitysuppliers.data.UtilitySupplier
import com.example.team07application.utilitysuppliers.data.UtilitySupplierDao
import kotlinx.coroutines.launch

enum class BottomSheetType(val displayName: String) {
    NONE(""),
    DIRECTIONS("Directions"),
    TENANTS("Tenant"),
    UTILITIES("Utility")
}

data class PropertyButton(
    val buttonName: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

class PropertyViewModel(
    private val propertyDao: PropertyDao,
    private val tenantDao: TenantDao,
    private val utilitySupplierDao: UtilitySupplierDao,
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
            propertyDetails  = propertyDao.getPropertyWithTenantsBillsAndSuppliers(propertyId)
        }
    }

    fun showBottomSheetType(sheetType: BottomSheetType) {
        bottomSheetType = sheetType
    }
    fun hideBottomSheet() {
        bottomSheetType = BottomSheetType.NONE
    }

    fun updateDirections(newDirections: String) {
        viewModelScope.launch {
            propertyDao.updateDirectionsToProperty(propertyId, newDirections)
            loadPropertyDetails()
        }
    }

    fun syncTenantNames(newNames: List<String>) {
        viewModelScope.launch {
            val originalTenants = propertyDetails?.tenants ?: emptyList()
            val originalSize = originalTenants.size
            val newSize = newNames.size

            originalTenants.forEachIndexed { index, tenant ->
                if (index < newSize) {
                    tenantDao.updateTenantName(tenant.id, newNames[index])
                } else {
                    tenantDao.deleteTenant(tenant.id)
                }
            }

            if (newSize > originalSize) {
                newNames.subList(originalSize, newSize).forEach { name ->
                    val newTenant = Tenant(name = name, email = "", phoneNumber = "")
                    val tenantId = tenantDao.insert(newTenant)
                    propertyDao.addTenantToProperty(PropertyTenantCrossRef(propertyId, tenantId))
                }
            }

            loadPropertyDetails()
        }
    }

    fun syncUtilityNames(newNames: List<String>) {
        viewModelScope.launch {
            val originalSupplier = propertyDetails?.utilitySuppliers ?: emptyList()
            val originalSize = originalSupplier.size
            val newSize = newNames.size

            originalSupplier.forEachIndexed { index, supplier ->
                if (index < newSize) {
                    utilitySupplierDao.updateUtilitySupplierName(supplier.id, newNames[index])
                } else {
                    utilitySupplierDao.deleteUtilitySupplier(supplier.id)
                }
            }

            // TODO show and update all values

            if (newSize > originalSize) {
                newNames.subList(originalSize, newSize).forEach { name ->
                    val newUtilitySupplier = UtilitySupplier(name = name, utilityType = "")
                    val utilitySupplierId = utilitySupplierDao.insert(newUtilitySupplier)
                    propertyDao.addUtilitySupplierToProperty(PropertyUtilitySupplierCrossRef(propertyId, utilitySupplierId))
                }
            }

            loadPropertyDetails()
        }
    }
}

@Composable
fun PropertyScreen(
    propertyWithTenants: PropertyWithTenants,
    propertyViewModel: PropertyViewModel,
    modifier: Modifier = Modifier,
) {
    val bottomSheetType = propertyViewModel.bottomSheetType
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
            BottomSheetCreator(
                propertyViewModel = propertyViewModel,
                bottomSheetType = BottomSheetType.DIRECTIONS,
                sheetTitle = "Directions to property",
                sheetContent = listOf(
                    propertyViewModel.propertyDetails?.property?.directionsToProperty ?: ""
                ),
                onClose = propertyViewModel::hideBottomSheet
            )

        BottomSheetType.TENANTS ->
            BottomSheetCreator(
                propertyViewModel = propertyViewModel,
                bottomSheetType = BottomSheetType.TENANTS,
                sheetTitle = "Tenants of this property", // TODO the scrolling with multiple elements was not nice
                sheetContent = propertyViewModel.propertyDetails?.tenants?.map { it.name } ?: emptyList(),
                onClose = propertyViewModel::hideBottomSheet
            )

        BottomSheetType.UTILITIES ->
            BottomSheetCreator(
                propertyViewModel = propertyViewModel,
                bottomSheetType = BottomSheetType.UTILITIES,
                sheetTitle = "Utilities of this property",
//                sheetSubHeading = utilitySuppliers.map { it.utilityType }, TODO make this work
                sheetContent = propertyViewModel.propertyDetails?.utilitySuppliers?.map { it.name } ?: emptyList(),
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
        Text(
            text = propertyWithTenants.property.postcode,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(5.dp))
        Button(
            onClick = { /* Handle click */ },
            contentPadding = PaddingValues(horizontal = 16.dp),
            shape = RoundedCornerShape(12.dp),
            content = {
                Icon(imageVector = Icons.Filled.LocationOn, contentDescription = "Location")
                Text("Map", style = MaterialTheme.typography.bodyMedium)
            }
        )
        Button(
            // TODO make so it's not required
            onClick = { viewModel.showBottomSheetType(BottomSheetType.DIRECTIONS) },
            contentPadding = PaddingValues(horizontal = 16.dp),
            shape = RoundedCornerShape(12.dp),
            content = {
                Icon(imageVector = Icons.Filled.Info, contentDescription = "Directions")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Directions", style = MaterialTheme.typography.bodyMedium)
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
fun TextInput(description: String, text: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = text,
        onValueChange = { onChange(it) },
        label = { Text(description, style = MaterialTheme.typography.bodyMedium) },
        modifier = Modifier.fillMaxWidth(0.8f)
    )
}

@Composable
fun BottomSheetEditOptions(
    editableList: MutableList<String>,
    sheetType: BottomSheetType,
    onCancel: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    Button(onClick = { editableList.add("") }) {
        Text("Add ${sheetType.displayName}")
    }

    Spacer(Modifier.height(16.dp))

    Row(
        horizontalArrangement = Arrangement.End,
        modifier = Modifier.fillMaxWidth()
    ) {
        TextButton(onClick = onCancel) {
            Text("Cancel", style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(Modifier.width(12.dp))

        Button(onClick = { onSave(editableList) }) {
            Text("Save", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun BottomSheetEditContent(
    sheetType: BottomSheetType,
    initialItems: List<String>,
    onCancel: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    val editableList = remember { mutableStateListOf(*initialItems.toTypedArray()) }
    editableList.forEachIndexed { index, item ->
        val description = if (editableList.size > 1)
            "${sheetType.displayName} ${index + 1}"
        else
            sheetType.displayName

        TextInput(
            description = description,
            text = item,
            onChange = { newValue ->
                editableList[index] = newValue
            }
        )
        Spacer(modifier = Modifier.height(8.dp))
    }

    BottomSheetEditOptions(editableList, sheetType, onCancel, onSave)
}

@Composable
fun BottomSheetContent(
    sheetType: BottomSheetType,
    sheetContent: List<String>,
    editing: Boolean,
    onCancel: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    if (editing) {
        BottomSheetEditContent(
            sheetType = sheetType,
            initialItems = sheetContent,
            onCancel = onCancel,
            onSave = onSave
        )
    } else {
        sheetContent.forEach { item ->
            Text(
                text = item,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun BottomSheetHeader(
    sheetTitle: String,
    editing: Boolean,
    onEditing: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = sheetTitle,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (!editing) {
            IconButton(onClick = onEditing) {
                Icon(Icons.Filled.Edit, contentDescription = "Edit")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheetCreator(
    propertyViewModel: PropertyViewModel,
    bottomSheetType: BottomSheetType,
    sheetTitle: String,
    sheetContent: List<String>?,
    onClose: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    var editing by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = sheetState
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            item {
                BottomSheetHeader(
                    sheetTitle = sheetTitle,
                    editing = editing,
                    onEditing = { editing = true }
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            if (sheetContent != null) {
                item {
                    BottomSheetContent(
                        sheetType = bottomSheetType,
                        sheetContent = sheetContent,
                        editing = editing,
                        onCancel = { editing = false },
                        onSave = { updatedList ->
                            when (bottomSheetType) {
                                BottomSheetType.DIRECTIONS -> propertyViewModel.updateDirections(
                                    updatedList.first()
                                )

                                BottomSheetType.TENANTS -> propertyViewModel.syncTenantNames(
                                    updatedList
                                )

                                BottomSheetType.UTILITIES -> propertyViewModel.syncUtilityNames(
                                    updatedList
                                )

                                else -> {}
                            }
                            editing = false
                        }
                    )
                }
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
                modifier = Modifier
                    .fillMaxWidth()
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
            Text(text = buttonName, style = MaterialTheme.typography.bodyLarge)
        }
    }
}