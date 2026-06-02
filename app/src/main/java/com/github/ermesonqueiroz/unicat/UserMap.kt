package com.github.ermesonqueiroz.unicat

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapColorScheme
import com.google.android.gms.maps.model.MarkerOptions
import com.google.firebase.firestore.FirebaseFirestore
import com.github.ermesonqueiroz.unicat.domain.Cat
import com.google.firebase.firestore.ListenerRegistration

class UserMap : Fragment(), OnMapReadyCallback {
    private var googleMap: GoogleMap? = null
    private val firestore = FirebaseFirestore.getInstance()
    private var catsListener: ListenerRegistration? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_user_map, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val mapFragment = childFragmentManager.findFragmentById(R.id.mapContainer) as? SupportMapFragment
        mapFragment?.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        googleMap?.mapColorScheme = MapColorScheme.FOLLOW_SYSTEM

        val campusCoordinate = LatLng(-3.7686669847977914, -38.47809954800537)
        googleMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(campusCoordinate, 16.5f))

        startListeningCatLocations()
    }

    private fun startListeningCatLocations() {
        catsListener = firestore.collection("cats")
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.e("UserMap", "Listen failed.", e)
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    googleMap?.clear()
                    for (document in snapshots) {
                        val cat = document.toObject(Cat::class.java)
                        if (cat.last_lat != null && cat.last_lng != null && cat.last_lat != 0.0) {
                            val pos = LatLng(cat.last_lat, cat.last_lng)
                            googleMap?.addMarker(
                                MarkerOptions()
                                    .position(pos)
                                    .title(cat.name)
                                    .snippet("Visto pela última vez aqui.")
                            )
                        }
                    }
                }
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        catsListener?.remove()
    }
}