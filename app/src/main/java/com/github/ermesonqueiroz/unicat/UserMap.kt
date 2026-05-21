package com.github.ermesonqueiroz.unicat

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapColorScheme
import com.google.android.gms.maps.model.MarkerOptions

class UserMap : Fragment(), OnMapReadyCallback {
    private var googleMap: GoogleMap? = null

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

        val coordenadaCampus = LatLng(-3.7686669847977914, -38.47809954800537)

        val garfieldPos = LatLng(-3.7686669847977914, -38.47809954800537)
        googleMap?.addMarker(
            MarkerOptions()
                .position(garfieldPos)
                .title("Ponto do Garfield")
                .snippet("Gato laranja, costuma ficar perto do Bloco de Tecnologia")
        )

        googleMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(coordenadaCampus, 16.5f))
    }
}