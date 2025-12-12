package com.example.team07application.tenantbills

object TenantViewModelHolder {
    private var instance: TenantViewModel? = null

    fun register(vm: TenantViewModel) {
        instance = vm
    }

    fun refresh() {
        instance?.refresh()
    }
}