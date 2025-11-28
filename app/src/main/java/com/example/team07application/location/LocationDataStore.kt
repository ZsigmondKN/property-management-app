package com.example.team07application.location

import androidx.datastore.preferences.preferencesDataStore
import android.content.Context

val Context.locationDataStore by preferencesDataStore("location_prefs")