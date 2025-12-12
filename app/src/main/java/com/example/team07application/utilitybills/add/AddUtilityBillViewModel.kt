package com.example.team07application.utilitybills.add

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.team07application.utilitybills.data.UtilityBill
import com.example.team07application.utilitybills.data.UtilityBillDao
import kotlinx.coroutines.launch
import java.time.Instant

class AddUtilityBillViewModel(private val dao: UtilityBillDao) : ViewModel() {
    var propertyId by mutableStateOf<Long?>(null)
    var utilitySupplierId by mutableStateOf<Long?>(null)
    var amount by mutableStateOf("")
    var issueDate: Instant? by mutableStateOf(Instant.now())
    var remindMeDate by mutableStateOf<Instant?>(null)
    var imageAttachmentPath by mutableStateOf<String?>(null)

    fun setPrefilledProperty(id: Long?) {
        if (id != null && propertyId == null) {
            propertyId = id
        }
    }
    fun isValid(): Boolean {
        return propertyId != null &&
                utilitySupplierId != null &&
                amount.toDoubleOrNull() != null
    }

    fun save(onSaved: () -> Unit) {
        if (!isValid()) return

        val bill = UtilityBill(
            propertyId = propertyId!!,
            utilitySupplierId = utilitySupplierId!!,
            amount = amount.toDouble(),
            issueDate = issueDate,
            remindMeDate = remindMeDate,
            imageAttachmentPath = imageAttachmentPath
        )

        viewModelScope.launch {
            dao.insert(bill)
            onSaved()
        }
    }
}