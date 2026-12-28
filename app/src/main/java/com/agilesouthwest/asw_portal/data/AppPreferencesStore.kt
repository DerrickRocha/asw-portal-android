package com.agilesouthwest.asw_portal.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class AppPreferencesStore(private val store: DataStore<Preferences>, private val scope: CoroutineScope) {

    private val tenantIdKey = intPreferencesKey("tenantId")
    private val tenantIdFlow = store.data.map {
        it[tenantIdKey]
    }
    var tenantId: Int? = null
        private set

    init {
        scope.launch {
            tenantIdFlow.collectLatest {
                tenantId = it
            }
        }
    }

    fun saveTenantId(tenantId: Int) {
        scope.launch {
            store.edit {
                it[tenantIdKey] = tenantId
            }
        }
    }

    fun clearTenantId() {
        scope.launch {
            store.edit {
                it.remove(tenantIdKey)
            }
        }
    }

}
