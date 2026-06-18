package com.example.data

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object FirebaseService {
    private const val TAG = "FirebaseService"
    private const val PREFS_NAME = "firebase_prefs"
    private const val KEY_API_KEY = "firebase_api_key"
    private const val KEY_PROJECT_ID = "firebase_project_id"
    private const val KEY_APP_ID = "firebase_app_id"
    private const val KEY_SYNC_ENABLED = "firebase_sync_enabled"

    private var dbInstance: FirebaseFirestore? = null
    var isInitialized = false
        private set

    fun isConfigured(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return !prefs.getString(KEY_API_KEY, "").isNullOrBlank() &&
               !prefs.getString(KEY_PROJECT_ID, "").isNullOrBlank() &&
               !prefs.getString(KEY_APP_ID, "").isNullOrBlank()
    }

    fun isSyncEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_SYNC_ENABLED, false)
    }

    fun updateConfig(
        context: Context,
        apiKey: String,
        projectId: String,
        appId: String,
        syncEnabled: Boolean
    ): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_API_KEY, apiKey.trim())
            .putString(KEY_PROJECT_ID, projectId.trim())
            .putString(KEY_APP_ID, appId.trim())
            .putBoolean(KEY_SYNC_ENABLED, syncEnabled)
            .apply()

        // Reset initialization State to force re-init with new credentials
        dbInstance = null
        isInitialized = false
        
        return tryInit(context)
    }

    fun setSyncEnabled(context: Context, enabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_SYNC_ENABLED, enabled).apply()
    }

    fun getSavedConfig(context: Context): Triple<String, String, String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return Triple(
            prefs.getString(KEY_API_KEY, "") ?: "",
            prefs.getString(KEY_PROJECT_ID, "") ?: "",
            prefs.getString(KEY_APP_ID, "") ?: ""
        )
    }

    fun tryInit(context: Context): Boolean {
        if (isInitialized && dbInstance != null) return true

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val apiKey = prefs.getString(KEY_API_KEY, "") ?: ""
        val projectId = prefs.getString(KEY_PROJECT_ID, "") ?: ""
        val appId = prefs.getString(KEY_APP_ID, "") ?: ""

        if (apiKey.isBlank() || projectId.isBlank() || appId.isBlank()) {
            Log.d(TAG, "Firebase not configured yet.")
            return false
        }

        return try {
            val app = try {
                FirebaseApp.getInstance()
            } catch (e: Exception) {
                val options = FirebaseOptions.Builder()
                    .setApiKey(apiKey)
                    .setProjectId(projectId)
                    .setApplicationId(appId)
                    .build()
                FirebaseApp.initializeApp(context.applicationContext, options)
            }
            
            dbInstance = FirebaseFirestore.getInstance(app)
            isInitialized = true
            Log.d(TAG, "Firebase successfully initialized programmatically.")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing firebase programmatically: ${e.message}", e)
            false
        }
    }

    fun syncFromFirestore(context: Context, dao: TransitDao, scope: CoroutineScope) {
        if (!tryInit(context)) return
        val firestore = dbInstance ?: return
        if (!isSyncEnabled(context)) return

        try {
            firestore.collection("bus_routes")
                .addSnapshotListener { snapshots, e ->
                    if (e != null) {
                        Log.e(TAG, "Listen failed.", e)
                        return@addSnapshotListener
                    }

                    if (snapshots != null) {
                        scope.launch(Dispatchers.IO) {
                            for (dc in snapshots.documentChanges) {
                                val doc = dc.document
                                val number = doc.getString("number") ?: continue
                                when (dc.type) {
                                    DocumentChange.Type.ADDED, DocumentChange.Type.MODIFIED -> {
                                        val route = BusRoute(
                                            id = doc.getLong("id")?.toInt() ?: Math.abs(number.hashCode()),
                                            number = number,
                                            routeFrom = doc.getString("routeFrom") ?: "",
                                            routeTo = doc.getString("routeTo") ?: "",
                                            stops = doc.getString("stops") ?: "",
                                            coordinates = doc.getString("coordinates") ?: "",
                                            timeInterval = doc.getString("timeInterval") ?: "10 daqiqa",
                                            price = doc.getString("price") ?: "2000 so'm"
                                        )
                                        dao.insertRoute(route)
                                    }
                                    DocumentChange.Type.REMOVED -> {
                                        val targetId = doc.getLong("id")?.toInt() ?: Math.abs(number.hashCode())
                                        val routes = dao.getAllRoutes()
                                        routes.find { it.id == targetId || it.number == number }?.let {
                                            dao.deleteRoute(it)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
        } catch (ex: Exception) {
            Log.e(TAG, "Error in Firestore listener: ${ex.message}")
        }
    }

    fun uploadRouteToFirestore(context: Context, route: BusRoute) {
        if (!tryInit(context) || !isSyncEnabled(context)) return
        val firestore = dbInstance ?: return
        
        val routeMap = hashMapOf(
            "id" to route.id,
            "number" to route.number,
            "routeFrom" to route.routeFrom,
            "routeTo" to route.routeTo,
            "stops" to route.stops,
            "coordinates" to route.coordinates,
            "timeInterval" to route.timeInterval,
            "price" to route.price
        )

        val docId = route.number.replace("/", "_").replace(".", "_")
        firestore.collection("bus_routes").document(docId)
            .set(routeMap)
            .addOnSuccessListener {
                Log.d(TAG, "Successfully uploaded route: ${route.number}")
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error uploading route: ${route.number}", e)
            }
    }

    fun deleteRouteFromFirestore(context: Context, route: BusRoute) {
        if (!tryInit(context) || !isSyncEnabled(context)) return
        val firestore = dbInstance ?: return

        val docId = route.number.replace("/", "_").replace(".", "_")
        firestore.collection("bus_routes").document(docId)
            .delete()
            .addOnSuccessListener {
                Log.d(TAG, "Successfully deleted route from Firestore: ${route.number}")
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error deleting route from Firestore: ${route.number}", e)
            }
    }
}
