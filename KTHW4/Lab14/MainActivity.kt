package com.example.lab14

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.lab14.databinding.ActivityMainBinding
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.PolylineOptions

class MainActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityMainBinding

    // 定義常數：避免座標散落在程式碼各處 (Magic Numbers)
    private val LOCATION_TAIPEI_101 = LatLng(25.033611, 121.565000)
    private val LOCATION_STATION = LatLng(25.047924, 121.517081)
    private val LOCATION_CENTER = LatLng(25.035, 121.54)
    
    // 定義權限請求碼
    private val REQUEST_PERMISSIONS_CODE = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupWindowInsets()
        loadMap()
    }

    private fun setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
    }

    private fun loadMap() {
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        if (hasLocationPermission()) {
            setupMapUI(map)
        } else {
            requestLocationPermission()
        }
    }

    // 檢查是否有定位權限
    private fun hasLocationPermission(): Boolean {
        val fineLocation = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarseLocation = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
        return fineLocation == PackageManager.PERMISSION_GRANTED && 
               coarseLocation == PackageManager.PERMISSION_GRANTED
    }

    // 請求權限
    private fun requestLocationPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
            REQUEST_PERMISSIONS_CODE
        )
    }

    // 專門負責「畫圖」的函式
    private fun setupMapUI(map: GoogleMap) {
        // 1. 啟用本身位置藍點
        try {
            map.isMyLocationEnabled = true
        } catch (e: SecurityException) {
            // 理論上前面檢查過權限，但 Android Lint 仍會要求 try-catch 或 Suppress
            e.printStackTrace()
        }

        // 2. 加入標記 (使用輔助函式簡化)
        addMarker(map, LOCATION_TAIPEI_101, "台北101")
        addMarker(map, LOCATION_STATION, "台北車站")

        // 3. 繪製線段
        val polylineOpt = PolylineOptions()
            .add(LOCATION_TAIPEI_101)
            .add(LatLng(25.032435, 121.534905)) // 中間點
            .add(LOCATION_STATION)
            .color(Color.BLUE)
            .width(10f) // 直接在這裡設定寬度
        
        map.addPolyline(polylineOpt)

        // 4. 移動視角
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(LOCATION_CENTER, 13f))
    }

    // 輔助函式：新增標記
    private fun addMarker(map: GoogleMap, position: LatLng, title: String) {
        map.addMarker(
            MarkerOptions()
                .position(position)
                .title(title)
                .draggable(true)
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_PERMISSIONS_CODE && grantResults.isNotEmpty()) {
            if (grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                loadMap()
            } else {
                finish()
            }
        }
    }
}