package com.example.team07application.utilitybills

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.team07application.utilitybills.data.UtilityBill
import com.example.team07application.utilitybills.data.UtilityBillDao
import kotlinx.coroutines.launch
import java.time.Instant

class AddUtilityBillViewModel(private val dao: UtilityBillDao) : ViewModel() {
    var propertyId: Long? = null
    var supplierId: Long? = null
    var amount: String = ""
    var issueDate: Instant = Instant.now()

    var remindMeDate: Instant? = null
    var imageAttachmentPath: String? = null

    fun setPrefilledProperty(id: Long?) {
        if (id != null && propertyId == null) {
            propertyId = id
        }
    }
    fun isValid(): Boolean {
        return !amount.isBlank() &&
                amount.toDoubleOrNull() != null &&
                propertyId != null &&
                supplierId != null
    }

    fun save(onSaved: () -> Unit) {
        if (!isValid()) return

        val bill = UtilityBill(
            propertyId = propertyId!!,
            utilitySupplierId = supplierId!!,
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