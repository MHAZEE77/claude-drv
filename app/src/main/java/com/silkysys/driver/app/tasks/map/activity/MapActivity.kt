package com.silkysys.driver.app.tasks.map.activity

import android.annotation.SuppressLint
import android.app.ProgressDialog
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.Polyline
import com.google.android.gms.maps.model.PolylineOptions
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.maps.DirectionsApi
import com.google.maps.GeoApiContext
import com.google.maps.android.PolyUtil
import com.google.maps.android.SphericalUtil
import com.google.maps.model.DirectionsResult
import com.google.maps.model.TravelMode
import com.silkysys.driver.R
import com.silkysys.driver.app.tasks.collectMoney.activity.CompleteTaskActivity
import com.silkysys.driver.app.tasks.map.*
import com.silkysys.driver.app.tasks.map.adapter.CancelReasonsAdapter
import com.silkysys.driver.app.tasks.map.adapter.CancelSubReasonsAdapter
import com.silkysys.driver.app.tasks.map.adapter.OrdersAdapter
import com.silkysys.driver.app.tasks.map.adapter.TripsAdapter
import com.silkysys.driver.app.tasks.map.adapter.TripOrdersAdapter
import com.silkysys.driver.app.tasks.scanPackages.activity.ScanPackagesActivity
import com.silkysys.driver.app.tasks.taskDetails.TaskStatus
import com.silkysys.driver.app.utility.BaseActivity
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.app.utility.Constants.ARRIVAL_DISTANCE
import com.silkysys.driver.app.utility.MarkerAnimator
import com.silkysys.driver.app.utility.SavePref
import com.silkysys.driver.app.utility.Utility
import com.silkysys.driver.data.tasks.cancelTask.dto.CancelTaskRequest
import com.silkysys.driver.data.tasks.startTask.dto.StartTaskRequest
import com.silkysys.driver.data.tasks.taskArrival.dto.TaskArrivalRequest
import com.silkysys.driver.databinding.ActivityMapBinding
import com.silkysys.driver.domain.tasks.cancelReasons.entity.CancelReasonsEntity
import com.silkysys.driver.domain.tasks.cancelSubReasons.entity.CancelSubReasonsEntity
import com.silkysys.driver.domain.tasks.cancelTask.entity.CancelTaskEntity
import com.silkysys.driver.domain.tasks.nearestTasks.entity.NearestTasksEntity
import com.silkysys.driver.domain.tasks.sortOrder.entity.SortOrderEntity
import com.silkysys.driver.domain.tasks.startTask.entity.StartTaskEntity
import com.silkysys.driver.domain.tasks.taskArrival.entity.TaskArrivalEntity
import com.silkysys.driver.domain.tasks.taskDetails.entity.TaskDetailsEntity
import com.silkysys.driver.temp.extension.showErrorAlert
import com.silkysys.driver.temp.extension.showSuccessAlert
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@AndroidEntryPoint
class MapActivity : BaseActivity(),

    CancelReasonsAdapter.ReasonClick,
    LocationListener,
    CancelSubReasonsAdapter.ReasonClick,
    OnMapReadyCallback, OrdersAdapter.OrderClickInterface {
    @Inject
    lateinit var savePref: SavePref
    val SCAN_PACKAGE_REQUEST_CODE = 1
    private lateinit var progressDialog: ProgressDialog
    private lateinit var optimizationProgressDialog: ProgressDialog
    private var mapFragment: SupportMapFragment? = null
    private var latitude: String = "0"
    private var longitude: String = "0"
    private var remarkId: Int = 0
    private var orderID = 0
    private lateinit var remarkValue: String
    private var nearestTasksEntity: NearestTasksEntity? = null
    private val mapViewModel: MapViewModel by viewModels()
    private lateinit var googleMap: GoogleMap
    private var currentLocationMarker: Marker? = null
    private lateinit var locationManager: LocationManager
    private lateinit var fusedLocationProviderClient: FusedLocationProviderClient
    private lateinit var binding: ActivityMapBinding
    private var allPointsLatLang = ArrayList<LatLng>()
    private var allPointRouteOptimizing = ArrayList<LatLng>()
    private val drawnPolylines: MutableList<Polyline> = mutableListOf()
    private var fitPointsOnMap: Boolean = true
    private lateinit var orderEntity: SortOrderEntity
    private var shouldTracking = false
    private var destinationLocation: LatLng? = null

    @SuppressLint("MissingPermission")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMapBinding.inflate(layoutInflater)
        progressDialog = Constants.getProgressDialog(this)
        optimizationProgressDialog = Constants.getOptimizationLoading(this)
        getCurrentLocation()
        setBottomSheet(binding.nearestContainer)
        Log.d("TEST-TAG", "OnCreate")
        observeNearestTasks()
        observeShowTaskDetails()
        observeStartTask()
        observeTaskArrival()
        observeCancelTask()
        observeReasons()
        observeSubReasons()
        setOnClicks()
        observeToStartTrip()
        observeToSortOrders()
        setContentView(binding.root)
        mapFragment =
            supportFragmentManager.findFragmentById(R.id.google_map) as SupportMapFragment
        mapFragment?.getMapAsync(this)

        onBackPressedDispatcher.addCallback {
            savePref.tripCompleted=false
            finish()
        }
    }

    private fun getLoggedData(title: String) {
        Log.d(
            "SHARED-PREF",
            "$title    TRIP-ID = ${savePref.tripIdPref} / ORDER-ID = ${savePref.orderIdPref}/ Has Arrived = ${savePref.hasOrderArrived}"
        )
    }

    private fun observeToSortOrders() {
        mapViewModel.sortOrderList.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { sortedOrders ->
                handleSortedOrders(sortedOrders)
            }
            .launchIn(lifecycleScope)
    }

    private fun observeToStartTrip() {
        mapViewModel.startTaskStatus.flowWithLifecycle(lifecycle, Lifecycle.State.RESUMED)
            .onEach { trips ->
                handleStartResult(trips)
            }
            .launchIn(lifecycleScope)
    }

    private fun setBottomSheet(frameLayout: FrameLayout) {
        val bottomSheetBehavior = BottomSheetBehavior.from(frameLayout)
        bottomSheetBehavior.peekHeight = 700
    }

    private fun getAllTasks(lat: Double, lng: Double) {
        mapViewModel.getNearestTasks(lat, lng)
    }

    private fun observeNearestTasks() {
        mapViewModel.nearestStatus.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { result -> handleNearest(result) }
            .launchIn(lifecycleScope)
    }
    private fun getSortedOrders(id: Int, lat: Double, lng: Double) {
        mapViewModel.getSortedOrderList(id, lat, lng)
    }
    private fun handleSortedOrders(sortedOrders: SortOrder) {
        when (sortedOrders) {
            is SortOrder.Init -> Unit
            is SortOrder.ErrorSortOrder -> {
                showErrorAlert(sortedOrders.error.message) {
                    finish()
                }
            }
            is SortOrder.Loading -> {
                if (sortedOrders.isLoading) {
                    optimizationProgressDialog.show()
                } else {
                    optimizationProgressDialog.dismiss()
                }
            }
            is SortOrder.ShowIssueSortOrders -> {
                Log.i("error in sorted", sortedOrders.message)
                showErrorAlert(getString(R.string.api_request_error)) { finish() }
            }
            is SortOrder.Success -> {
                handleSuccessSorted(sortedOrders.data)
            }
        }
    }

    @SuppressLint("SetTextI18n")
    private fun handleSuccessSorted(sortedOrders: SortOrderEntity) {
        allPointRouteOptimizing.clear()
        googleMap.clear()
        binding.btOptimizeRoute.visibility = View.GONE
        if (!sortedOrders.orders.isNullOrEmpty()) {
            for (position in sortedOrders.orders) {
                allPointRouteOptimizing.add(
                    LatLng(
                        position?.latitude!!.toDouble(),
                        position.longitude!!.toDouble()
                    )
                )
            }
            this.orderEntity = sortedOrders
            orderID = sortedOrders.orders[0]?.orderId!!
            // id in sharedPref should take value if sorted success
            savePref.tripIdPref = sortedOrders.id!!
            // in this ine we make this flag false to prevent call getCurrentLocation in onResume()
            Log.d("SORTED_ORDERS", "$sortedOrders")
            binding.nearestContainer.visibility = View.GONE
            binding.flReasonsBottomSheet.visibility = View.GONE
            binding.taskContainer.visibility = View.VISIBLE
            val tripOrdersAdapter = TripOrdersAdapter(sortedOrders.orders) {
                Log.d("ORDER_CODE", "handleSuccessSorted: $it")
            }
            drawMarkerSortedOrders(sortedOrders.orders)
            binding.apply {
                setBottomSheet(taskContainer)
                bottomSheetStartTrip.totalOrders.text = "${sortedOrders.totalOrders}"
                bottomSheetStartTrip.totalPackages.text = "${sortedOrders.totalPackages}"
                bottomSheetStartTrip.date.text = "${sortedOrders.dateAndSlot?.split(" (", ")")?.get(0)}"
                bottomSheetStartTrip.slot.text = "${sortedOrders.dateAndSlot?.split(" (", ")")?.get(1)}"
                bottomSheetStartTrip.tripID.text = "(${sortedOrders.code})"
                bottomSheetStartTrip.rvTrips.adapter = tripOrdersAdapter
                bottomSheetStartTrip.rvTrips.layoutManager =
                    LinearLayoutManager(this@MapActivity)
            }
            binding.bottomSheetStartTrip.buttonStartTrip.setOnClickListener {
                mapViewModel.apply {
                    startTask(
                        sortedOrders.orders[0]?.orderId!!,
                        StartTaskRequest(
                            latitude,
                            longitude,
                            getCurrentTime()
                        )
                    )
                }
            }
            calculateAndDrawShortestPath(
                currentLocation = LatLng(latitude.toDouble(), longitude.toDouble()),
                destinationLocation = allPointRouteOptimizing.last(),
                allTaskLocations = allPointRouteOptimizing
            )
        } else {
            showErrorAlert(getString(R.string.no_trips_founded)) {
                savePref.apply {
                    tripIdPref = 0
                    orderIdPref = 0
                    hasOrderArrived = false
                }
                finish()
            }
        }
        Log.d("SORTED_ORDERS", "$allPointRouteOptimizing")
    }

    private fun setMarkerIcon(marker: Marker?) {
        marker?.setIcon(
            BitmapDescriptorFactory.fromBitmap(
                Utility.convertFromDrawableToBitmap(
                    this, 24,
                    24, R.drawable.ic_current_location
                )
            )
        )
    }

    private fun drawMarkerSortedOrders(orders: List<SortOrderEntity.OrderItem?>?) {
        val markerOptions = MarkerOptions()
        val currentCoordinates = LatLng(latitude.toDouble(), longitude.toDouble())
        markerOptions.position(currentCoordinates)
        currentLocationMarker = googleMap.addMarker(markerOptions)!!
        setMarkerIcon(currentLocationMarker)
        for ((i, task) in orders!!.withIndex()) {
            val bitmap = Utility.makeBitmap(
                this, "${i + 1}",
                92, 108
            )
            val taskMarkerOptions = MarkerOptions()
            taskMarkerOptions.position(
                LatLng(
                    task!!.latitude!!.toDouble(),
                    task.longitude!!.toDouble()
                )
            )
            allPointRouteOptimizing.add(
                LatLng(
                    task.latitude!!.toDouble(),
                    task.longitude.toDouble()
                )
            )
            addMarker(taskMarkerOptions, task.code.toString(), bitmap)
        }
        animateCamera(markerOptions.position)

    }

    private fun animateCamera(position: LatLng) {
        googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(position, 11f))
    }

    private fun addMarker(options: MarkerOptions, title: String, bitmap: Bitmap) {
        googleMap.addMarker(options.title(title).icon(BitmapDescriptorFactory.fromBitmap(bitmap)))
    }

    private fun handleNearest(result: NearestStatus) {
        when (result) {
            is NearestStatus.Init -> Unit
            is NearestStatus.SuccessNearest -> handleSuccessNearest(result.nearestTasksEntity)
            is NearestStatus.ErrorNearest -> {
                showErrorAlert(result.nearestResponse.message) {
                    finish()
                }
            }

            is NearestStatus.SetLoading -> handleLoading(result.loading)
            is NearestStatus.ShowNearestError -> {
                Log.i("error in nearest", result.message)
                showErrorAlert(getString(R.string.api_request_error)) { finish() }
            }
        }
    }

    private fun handleLoading(loading: Boolean) {
        if (loading) {
            progressDialog.show()
        } else {
            progressDialog.dismiss()
        }
    }

    private fun handleSuccessNearest(nearestTasksEntity: NearestTasksEntity) {
        Log.d("NEAREST-tASK", "before check")
        if (nearestTasksEntity.trips.isNotEmpty()) {
            binding.nearestContainer.visibility= View.VISIBLE
            binding.ivNavigation.visibility= View.VISIBLE
            binding.btOptimizeRoute.visibility= View.VISIBLE
            binding.emptyContainer.visibility= View.GONE
            this.nearestTasksEntity = nearestTasksEntity
            Log.d("NEAREST-tASK", "$nearestTasksEntity")
            drawMarkersNearest()
            // hide optimize button
            binding.btOptimizeRoute.isVisible = nearestTasksEntity.canStart
            val tripsAdapter = TripsAdapter(nearestTasksEntity.trips, this)
            binding.rvNearestTasks.adapter = tripsAdapter
            binding.rvNearestTasks.layoutManager = LinearLayoutManager(this)

        } else {
              notTripsFound()
        }
    }

    private fun drawMarkersNearest() {
        allPointsLatLang = ArrayList<LatLng>()
        val markerOptions = MarkerOptions()
        val currentCoordinates = LatLng(latitude.toDouble(), longitude.toDouble())
        markerOptions.position(currentCoordinates)
        currentLocationMarker = googleMap.addMarker(markerOptions)!!
        setMarkerIcon(currentLocationMarker)
//       save current coordinates first to show current location and add marker to the map
        allPointsLatLang.add(currentCoordinates)
        allPointRouteOptimizing.add(currentCoordinates)
        Log.d("CheckNearest", "$nearestTasksEntity")
        if (nearestTasksEntity != null && nearestTasksEntity?.trips!!.isNotEmpty()) {
            for ((i, task) in nearestTasksEntity?.trips!![0].orders.withIndex()) {
                val bitmap = Utility.makeBitmap(
                    this, "${i + 1}",
                    92, 108
                )
                val taskMarkerOptions = MarkerOptions()
                taskMarkerOptions.position(
                    LatLng(
                        task.latitude.toDouble(),
                        task.longitude.toDouble()
                    )
                )
                allPointsLatLang.add(
                    LatLng(
                        task.latitude.toDouble(),
                        task.longitude.toDouble()
                    )
                )
                addMarker(taskMarkerOptions, task.status, bitmap)
            }
            animateCamera(markerOptions.position)

        }
    }

    private fun observeShowTaskDetails() {
        mapViewModel.taskStatus.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { result -> handleShowTaskDetails(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleShowTaskDetails(result: TaskStatus) {
        when (result) {
            is TaskStatus.Init -> Unit
            is TaskStatus.TskSuccess -> {}
            is TaskStatus.TaskError -> showErrorAlert(result.taskDetailsResponse.message) { finish() }
            is TaskStatus.SetTaskLoading -> handleLoading(result.loading)
            is TaskStatus.ShowError -> {
                Log.i("error in show task", result.message)
                showErrorAlert(getString(R.string.api_request_error)) { finish() }
            }
        }
    }

    private fun observeStartTask() {
        mapViewModel.startTaskStatus.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { result -> handleStartResult(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleStartResult(result: StartTaskStatus) {
        when (result) {
            is StartTaskStatus.Init -> Unit
            is StartTaskStatus.StartSucceeded -> handleSuccessStart(result.startTaskEntity)
            is StartTaskStatus.StartTaskError -> showErrorAlert(result.startTaskResponse.message) { finish() }
            is StartTaskStatus.SetStartTaskLoading -> handleStartTaskLoading(result.loading)
            is StartTaskStatus.ShowStartTaskError -> {
                Log.i("error in start", result.message)
                showErrorAlert(getString(R.string.api_request_error)) { finish() }
            }
        }
    }

    private fun handleStartTaskLoading(loading: Boolean) {
        if (loading && !shouldTracking) {
            progressDialog.show()
        } else {
            progressDialog.dismiss()
        }
    }

    @SuppressLint("SetTextI18n")
    private fun handleSuccessStart(startTaskEntity: StartTaskEntity) {
        shouldTracking = true
        orderID = startTaskEntity.id!!
        savePref.orderIdPref = startTaskEntity.id
        // optimize button
        binding.btOptimizeRoute.visibility = View.GONE
        //show  arrival button
        binding.frameStartTrip.buttonArriveAuto.visibility=View.VISIBLE
        // clear map from all markers to add only current and destination points
        googleMap.clear()
        allPointsLatLang.clear()
        // get destination points
        destinationLocation = LatLng(
            startTaskEntity.destination.lat.toDouble(),
            startTaskEntity.destination.lng!!.toDouble()
        )
        // add current location
        val currentLocation = LatLng(
            startTaskEntity.currentLocation.lat!!.toDouble(),
            startTaskEntity.currentLocation.lng!!.toDouble()
        )
        allPointsLatLang.add(currentLocation)
        // add destination location
        allPointsLatLang.add(destinationLocation!!)
        Log.i("START_CURRENT_LAT_LANG",currentLocation.toString())
        Log.i("START_DESTINATION_LAT_LANG",destinationLocation.toString())
        // draw path
        drawCurrentOrderPath(currentLocation, destinationLocation!!)
        // all tasks layout
        binding.nearestContainer.visibility = View.GONE
        // before start task layout
        binding.taskContainer.visibility = View.GONE
        // after start task layout
        binding.frameCancelTrip.visibility = View.VISIBLE
        Log.d("START_TRIP", "$startTaskEntity")
        binding.frameStartTrip.apply {
            itemCancelSource.apply {
                tripAddress.text = startTaskEntity.source.address
                textView3.text = getString(R.string.trip_start_here)
            }
            itemCancelCurrentLocation.apply {
                tripAddress.text = startTaskEntity.currentLocation.address
                icRecord.setImageResource(R.drawable.location_group)
                root.setBackgroundColor(resources.getColor(R.color.item_trip_bg))
                textView3.text = startTaskEntity.distance + "  " + startTaskEntity.distance_Unit

            }
            itemCancelDestination.apply {
                tripAddress.text = startTaskEntity.destination.address
                icRecord.setImageResource(R.drawable.destination_ic)
                textView3.text =
                    "${getString(R.string.trip_end_here)}   ${startTaskEntity.distance}  ${startTaskEntity.distance_Unit}"
            }
            tripHeader.apply {
                orderPrice.text = startTaskEntity.price
                orderNumber.text = "${startTaskEntity.code}"
                tripTime.text = startTaskEntity.duration
                tripDistance.text = startTaskEntity.distance + "  " + startTaskEntity.distance_Unit
                packageCount.text =
                    "${startTaskEntity.piecesCount} ${getString(R.string.total_packages)}"
            }
            buttonCancelTrip.apply {
                text = getString(R.string.cancel_trip)
                setTextColor(Color.RED)
                setBackgroundResource(R.drawable.button_cancel_bg)
                setOnClickListener {
                    Log.d("CANCEL-TRIP", "button clicked ")
                    mapViewModel.getCancelReasons()
//                        }
                }
            }
            buttonArriveAuto.setOnClickListener {
                mapViewModel.taskArrival(orderID,
                    TaskArrivalRequest(latitude,longitude,getCurrentTime())
                )
            }
        }
    }

    private fun goToCollectMoneyScreen(orderID: Int) {
        val intent = Intent(this, CompleteTaskActivity::class.java)
        Log.i(Constants.ORDER_ID_KEY, "in MAP  $orderID")
        intent.putExtra(Constants.ORDER_ID_KEY, orderID)
        startActivity(intent)
    }

    @OptIn(DelicateCoroutinesApi::class)
    private fun drawCurrentOrderPath(
        currentLocation: LatLng,
        destinationLocation: LatLng
    ) {

        // currentLocation
        val markerOptions = MarkerOptions()
        markerOptions.position(currentLocation)
        currentLocationMarker = googleMap.addMarker(markerOptions)!!
        setMarkerIcon(currentLocationMarker)

        // currentOrderLocation
        val bitmap = Utility.makeBitmap(
            this, "${1}",
            92, 108
        )
        val taskMarkerOptions = MarkerOptions()
        taskMarkerOptions.position(
            destinationLocation
        )
        addMarker(taskMarkerOptions, "", bitmap)

        // Use Directions API to get the route and draw the path
        try {
            GlobalScope.launch(Dispatchers.Main) {
                val result = getDirectionsResultCurrentOrder(currentLocation, destinationLocation)
                drawPathCurrentOrder(result)
            }
        } catch (e: Exception) {
            e.localizedMessage?.let { Log.i("DRAW_LINE_EX: ", it) }
        }
    }

    private fun drawPathCurrentOrder(result: DirectionsResult) {
        for (polyline in drawnPolylines) {
            polyline.remove()
        }
        drawnPolylines.clear()
        val path = mutableListOf<LatLng>()
        for (route in result.routes) {
            for (leg in route.legs) {
                for (step in leg.steps) {
                    path.addAll(PolyUtil.decode(step.polyline.encodedPath))
                }
            }
            // Add the new polyline
            val polylineOptions = PolylineOptions().addAll(path).color(Color.BLUE)
            val polyline = googleMap.addPolyline(polylineOptions)
            drawnPolylines.add(polyline)
            // Move camera to fit the bounds of the path
            if (fitPointsOnMap) {
                fitPointsOnMap = false
                val builder = LatLngBounds.Builder()
                for (point in path) {
                    builder.include(point)
                }
                val bounds = builder.build()
                val padding = 100 // Padding in pix
                googleMap.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding))
            }
        }
    }

    private fun getDirectionsResultCurrentOrder(
        currentLatLng: LatLng,
        destinationLatLng: LatLng
    ): DirectionsResult {
        val context = getGeoContext()
        val originLatLng = getOrigin(currentLatLng.latitude, currentLatLng.longitude)
        val destinationLatLngCurrentOrder =
            getDestination(destinationLatLng.latitude, destinationLatLng.longitude)

        return DirectionsApi.newRequest(context)
            .mode(TravelMode.DRIVING)
            .origin(originLatLng)
            .destination(destinationLatLngCurrentOrder)
            .await()
    }

    private fun observeTaskArrival() {
        mapViewModel.arrivalStatus.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { result -> handleArrivalResult(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleArrivalResult(result: TaskArrivalStatus) {
        when (result) {
            is TaskArrivalStatus.Init -> Unit
            is TaskArrivalStatus.SuccessArrival -> handleSuccessArrival(result.taskArrivalEntity)
            is TaskArrivalStatus.ErrorArrival -> showErrorAlert(result.taskArrivalResponse.message)
            is TaskArrivalStatus.SetArrivalLoading -> handleLoading(result.loading)
            is TaskArrivalStatus.ShowArrivalError -> {
                Log.i("error in arrival", result.message)
                showErrorAlert(getString(R.string.api_request_error))
            }
        }
    }

    @SuppressLint("SetTextI18n")
    private fun handleSuccessArrival(taskArrivalEntity: TaskArrivalEntity) {
        googleMap.clear()
        orderID = taskArrivalEntity.id!!
        savePref.hasOrderArrived = true
        // optimize button
        binding.btOptimizeRoute.visibility = View.GONE
        // all tasks layout
        binding.nearestContainer.visibility = View.GONE
        // before start task layout
        binding.taskContainer.visibility = View.GONE
        // after start task layout
        binding.frameCancelTrip.visibility = View.VISIBLE
        drawCurrentOrderPath(
            LatLng(
                latitude.toDouble(),
                longitude.toDouble()
            ),
            LatLng(
                taskArrivalEntity.destination.lat.toDouble(),
                taskArrivalEntity.destination.lng!!.toDouble()
            )
        )
        shouldTracking = false
        showSuccessAlert(taskArrivalEntity.message)
        Utility.createNotificationChannel(this@MapActivity)
        binding.frameStartTrip.apply {
            itemCancelSource.apply {
                tripAddress.text = taskArrivalEntity.source.address
                textView3.text = getString(R.string.trip_start_here)
            }
            itemCancelCurrentLocation.apply {
                tripAddress.text = taskArrivalEntity.currentLocation.address
                icRecord.setImageResource(R.drawable.location_group)
                root.setBackgroundColor(resources.getColor(R.color.item_trip_bg))
                textView3.text = taskArrivalEntity.distance + "  " + taskArrivalEntity.distance_Unit

            }
            itemCancelDestination.apply {
                tripAddress.text = taskArrivalEntity.destination.address
                icRecord.setImageResource(R.drawable.destination_ic)
                textView3.text =
                    "${getString(R.string.trip_end_here)}   ${taskArrivalEntity.distance}  ${taskArrivalEntity.distance_Unit}"
            }
            tripHeader.apply {
                orderPrice.text = taskArrivalEntity.price
                orderNumber.text = "${taskArrivalEntity.code}"
                tripTime.text = taskArrivalEntity.duration
                tripDistance.text =
                    taskArrivalEntity.distance + "  " + taskArrivalEntity.distance_Unit
                packageCount.text =
                    "${taskArrivalEntity.piecesCount} ${getString(R.string.total_packages)}"
            }
        }
        binding.frameStartTrip.itemCancelDestination.cardArrived.visibility = View.VISIBLE
         binding.frameStartTrip.buttonArriveAuto.visibility=View.GONE
        binding.frameStartTrip.buttonCancelTrip.apply {
            text = getString(R.string.complete)
            setTextColor(Color.WHITE)
            setBackgroundResource(R.drawable.button_state_enable)
            setOnClickListener {
                binding.frameCancelTrip.visibility = View.GONE
                binding.frameStartTrip.itemCancelDestination.cardArrived.visibility= View.GONE
                goToCollectMoneyScreen(orderID)
            }
        }
    }

    private fun observeReasons() {
        mapViewModel.reasonStatus.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { result -> handleReasons(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleReasons(result: CancelReasonsStatus) {
        when (result) {
            is CancelReasonsStatus.Init -> Unit
            is CancelReasonsStatus.SuccessReasons -> handleSuccessReasons(result.cancelReasonsEntity)
            is CancelReasonsStatus.ErrorReasons -> showErrorAlert(result.cancelReasonsResponse.message)
            is CancelReasonsStatus.SetReasonsLoading -> handleLoading(result.loading)
            is CancelReasonsStatus.ShowReasonsError -> {
                Log.i("error in getReasons", result.message)
                showErrorAlert(result.message)
            }
        }
    }

    private fun handleSuccessReasons(cancelReasonsEntity: CancelReasonsEntity) {
        binding.nearestContainer.visibility = View.GONE
        binding.taskContainer.visibility = View.GONE
        binding.frameCancelTrip.visibility = View.GONE
        binding.flReasonsBottomSheet.visibility = View.VISIBLE
        setBottomSheet(binding.flReasonsBottomSheet)
        binding.btSubmitCancellation.visibility = View.GONE
        val reasonsAdapter = CancelReasonsAdapter(cancelReasonsEntity.reasons, this)
        binding.rvReasons.layoutManager = LinearLayoutManager(this)
        binding.rvReasons.adapter = reasonsAdapter
    }

    private fun observeSubReasons() {
        mapViewModel.subReasonStatus.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { result -> handleSubReasons(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleSubReasons(result: CancelSubReasonsStatus) {
        when (result) {
            is CancelSubReasonsStatus.Init -> Unit
            is CancelSubReasonsStatus.SuccessSubReasons -> handleSuccessSubReasons(result.cancelSubReasonsEntity)
            is CancelSubReasonsStatus.ErrorSubReasons -> showErrorAlert(result.cancelSubReasonsResponse.message)
            is CancelSubReasonsStatus.SetSubReasonsLoading -> handleLoading(result.loading)
            is CancelSubReasonsStatus.ShowSubReasonsError -> {
                Log.i("error in getSubReasons", result.message)
                showErrorAlert(getString(R.string.api_request_error))
            }
        }
    }

    private fun handleSuccessSubReasons(cancelSubReasonsEntity: CancelSubReasonsEntity) {
        binding.btSubmitCancellation.visibility = View.VISIBLE
        binding.ivBackShowBottomSheet.visibility = View.VISIBLE
        val subReasonsAdapter = CancelSubReasonsAdapter(cancelSubReasonsEntity.reasons, this)
        binding.rvReasons.adapter = subReasonsAdapter
        binding.rvReasons.layoutManager = LinearLayoutManager(this)
    }

    private fun observeCancelTask() {
        mapViewModel.cancelStatus.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { result -> handleCancel(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleCancel(result: CancelStatus) {
        when (result) {
            is CancelStatus.Init -> Unit
            is CancelStatus.SuccessCancel -> handleSuccessCancel(result.cancelTaskEntity)
            is CancelStatus.ErrorCancel -> showErrorAlert(result.cancelTaskResponse.message)
            is CancelStatus.SetCancelLoading -> handleLoading(result.loading)
            is CancelStatus.ShowCancelError -> {
                Log.i("error in cancel task", result.message)
                showErrorAlert(getString(R.string.api_request_error))
            }
        }
    }

    private fun handleSuccessCancel(cancelTaskEntity: CancelTaskEntity) {
        savePref.tripIdPref= cancelTaskEntity.taskId
        savePref.orderIdPref = 0
        if (savePref.tripIdPref==0){
            showSuccessAlert(getString(R.string.trip_completed_successfully)) {
                notTripsFound()
            }
        }else {
            showSuccessAlert(cancelTaskEntity.message) {
                getSortedOrders(
                    savePref.tripIdPref,
                    latitude.toDouble(),
                    longitude.toDouble()
                )
            }
        }
    }

    private fun setOnClicks() {
        binding.barLayout.tvBarTitle.text = getString(R.string.task_plan)
        binding.btOptimizeRoute.setOnClickListener {
            if (nearestTasksEntity?.trips!!.isNotEmpty()) {
                // call sort api using this id
                // replace bottom sheet for all tips  and show design
                getSortedOrders(
                    nearestTasksEntity!!.trips[0].id,
                    latitude.toDouble(),
                    longitude.toDouble()
                )

                Log.d("TRIP_ID", "setOnClicks: ${nearestTasksEntity!!.trips[0].id}")
            }
        }
        binding.barLayout.ivBack.setOnClickListener {
            savePref.tripCompleted=false
            finish()
        }
        binding.ivTracking.setOnClickListener {
//            moveCameraAndMarker= true
            updateCamera(LatLng(latitude.toDouble(), longitude.toDouble()))
        }
        binding.ivNavigation.setOnClickListener {
            if (allPointsLatLang.isNotEmpty()) {
                val waypoints = StringBuilder()
                val wayPointsList = allPointsLatLang.subList(1, allPointsLatLang.size - 1)
                for (point in wayPointsList) {
                    if (waypoints.isNotEmpty()) {
                        waypoints.append("|")
                    }
                    waypoints.append("${point.latitude},${point.longitude}")
                }
                val destinationLatLang = LatLng(
                    allPointsLatLang[allPointsLatLang.size - 1].latitude,
                    allPointsLatLang[allPointsLatLang.size - 1].longitude
                )
                val uri = Uri.parse(
                    "https://www.google.com/maps/dir/?api=1&action=navigate&origin=${latitude},${longitude}" +
                            "&destination=${destinationLatLang.latitude},${destinationLatLang.longitude}" +
                            "&waypoints=${waypoints}"
                )
                val mapIntent = Intent(Intent.ACTION_VIEW, uri)
                mapIntent.setPackage("com.google.android.apps.maps")
                // Check if Google Maps is installed
                if (mapIntent.resolveActivity(packageManager) != null) {
                    startActivity(mapIntent)
                } else {
                    // Handle the case where Google Maps is not installed
                    showErrorAlert(getString(R.string.google_maps_not_installed))
                }
            }
        }
        binding.ivCloseShowBottomSheet.setOnClickListener {
            binding.nearestContainer.visibility = View.GONE
            binding.taskContainer.visibility = View.GONE
            binding.frameCancelTrip.visibility = View.VISIBLE
            binding.flReasonsBottomSheet.visibility = View.GONE
            setBottomSheet(binding.frameCancelTrip)
        }
        binding.btSubmitCancellation.setOnClickListener {
            if (remarkId != 0) {
                mapViewModel.cancelTask(
                    orderID, CancelTaskRequest(
                        latitude,
                        longitude,
                        Utility.getCurrentDateTime(),
                        remarkId.toString(),
                        remarkValue
                    )
                )
            } else
                Toast.makeText(
                    applicationContext,
                    getString(R.string.select_ex_reason),
                    Toast.LENGTH_LONG
                ).show()


        }
        binding.ivCloseShowBottomSheet.setOnClickListener {
            binding.flReasonsBottomSheet.visibility = View.GONE
            binding.nearestContainer.visibility = View.GONE
            binding.taskContainer.visibility = View.GONE
            binding.frameCancelTrip.visibility = View.VISIBLE
            setBottomSheet(binding.frameCancelTrip)
        }
        binding.ivBackShowBottomSheet.setOnClickListener {
            remarkId = 0
            binding.ivBackShowBottomSheet.visibility = View.GONE
            binding.btSubmitCancellation.visibility = View.GONE
            mapViewModel.getCancelReasons()
        }
    }

    @SuppressLint("MissingPermission")
    private fun getCurrentLocation() {
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this)
        val location = fusedLocationProviderClient.lastLocation
        location.addOnSuccessListener {
            if (it != null) {
                latitude = it.latitude.toString()
                longitude = it.longitude.toString()
                Log.i("getCurrentLocation ->", "$latitude  ,  $longitude")
                getData(latitude, longitude)
            }
        }
    }

    private fun getData(userLatitude: String, userLongitude: String) {
        if (savePref.tripIdPref == 0) {
            getAllTasks(userLatitude.toDouble(), userLongitude.toDouble())
            getLoggedData("GET-CURRENT-LOCATION")
        } else if (savePref.tripIdPref != 0 && savePref.orderIdPref == 0) {
            Log.d("GET-CUU-LOCATION", "lat = $userLatitude :: lng = $userLongitude")
            getSortedOrders(
                savePref.tripIdPref,
                lat = userLatitude.toDouble(),
                lng = userLongitude.toDouble()
            )
            getLoggedData("GET-SORTED-ORDERS")

        } else if (savePref.tripIdPref != 0 && savePref.orderIdPref != 0 && !savePref.hasOrderArrived) {
            mapViewModel.startTask(
                savePref.orderIdPref,
                StartTaskRequest(userLatitude, userLongitude, getCurrentTime())
            )
            getLoggedData("START-TASK")
        } else if (savePref.tripIdPref != 0 && savePref.orderIdPref != 0 && savePref.hasOrderArrived) {
            mapViewModel.taskArrival(
                savePref.orderIdPref,
                TaskArrivalRequest(userLatitude, userLongitude, getCurrentTime())
            )
            getLoggedData("TASK-ARRIVAL")
        } else {
            getAllTasks(userLatitude.toDouble(), userLongitude.toDouble())
        }

    }

    override fun reasonOnClick(reasonId: Int) {
        mapViewModel.getSubCancelReasons(reasonId)
    }

    override fun subReasonOnClick(subReason: CancelSubReasonsEntity.Reasons) {
        remarkId = subReason.id
        remarkValue = subReason.name

    }

    @SuppressLint("MissingPermission", "SuspiciousIndentation")
    override fun onMapReady(googleMap: GoogleMap) {
        this.googleMap = googleMap
        googleMap.uiSettings.isZoomGesturesEnabled = true
        googleMap.uiSettings.isZoomControlsEnabled = true
        googleMap.clear()
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 10000, 10f, this)
    }

    @OptIn(DelicateCoroutinesApi::class)
    private fun calculateAndDrawShortestPath(
        currentLocation: LatLng,
        destinationLocation: LatLng,
        allTaskLocations: List<LatLng>
    ) {
        // Use Directions API to get the route
        try {
            GlobalScope.launch(Dispatchers.Main) {
                val result =
                    getDirectionsResult(currentLocation, destinationLocation, allTaskLocations)
                drawPath(result)
            }
        } catch (e: Exception) {
            e.localizedMessage?.let { Log.i("DRAW_LINE_EX: ", it) }
        }
    }

    private fun getGeoContext() =
        GeoApiContext.Builder().apiKey(getString(R.string.google_maps_key)).build()

    private fun getOrigin(lat: Double, lng: Double) = com.google.maps.model.LatLng(lat, lng)
    private fun getDestination(lat: Double, lng: Double) = com.google.maps.model.LatLng(lat, lng)
    private fun getWayPoints(list: List<LatLng>) = list.subList(0, list.size - 1)
        .map { com.google.maps.model.LatLng(it.latitude, it.longitude) }
        .toTypedArray()

    private fun getDirectionsResult(
        currentLocation: LatLng, destinationLocation: LatLng,
        allTaskLocations: List<LatLng>
    ): DirectionsResult {
        val context = getGeoContext()
        val origin = getOrigin(currentLocation.latitude, currentLocation.longitude)
        val destination =
            getDestination(destinationLocation.latitude, destinationLocation.longitude)
        // If there are no waypoints (only current location and destination), return a direct route
        val waypoints = getWayPoints(allTaskLocations)
        if (waypoints.isEmpty()) {
            return DirectionsApi.newRequest(context)
                .mode(TravelMode.DRIVING)
                .origin(origin)
                .destination(destination)
                .optimizeWaypoints(true)
                .await()
        } else {
            // Construct the waypoints array excluding the current location
            return DirectionsApi.newRequest(context)
                .mode(TravelMode.DRIVING)
                .origin(origin)
                .destination(destination)
                .waypoints(*waypoints)
                .optimizeWaypoints(true)
                .await()
        }
    }

    private fun drawPath(result: DirectionsResult) {
        // Remove previously drawn polylines
        for (polyline in drawnPolylines) {
            polyline.remove()
        }
        drawnPolylines.clear()
        val path = mutableListOf<LatLng>()
        for (route in result.routes) {
            for (leg in route.legs) {
                for (step in leg.steps) {
                    path.addAll(PolyUtil.decode(step.polyline.encodedPath))
                }
            }
            // Add the new polyline
            val polylineOptions = PolylineOptions().addAll(path).color(Color.RED)
            val polyline = googleMap.addPolyline(polylineOptions)
            drawnPolylines.add(polyline)
            Log.i("MAP_Draw_Line", "MAP_Draw_Line")
            // Move camera to fit the bounds of the path
            if (fitPointsOnMap) {
                fitPointsOnMap = false
                val builder = LatLngBounds.Builder()
                for (point in path) {
                    builder.include(point)
                }
                val bounds = builder.build()
                val padding = 100 // Padding in pix
                googleMap.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding))
            }
        }
    }

    private fun updateVehicleMarker(location: Location) {
        if (currentLocationMarker != null) {
            MarkerAnimator.animateMarker(location, currentLocationMarker)
        }
    }

    private fun updateCamera(location: LatLng, animate: Boolean = true) {
        val cameraFactory = CameraUpdateFactory.newLatLngZoom(location, 16f)
        if (animate)
            googleMap.animateCamera(cameraFactory)
        else
            googleMap.moveCamera(cameraFactory)
    }

    @SuppressLint("SuspiciousIndentation", "SetTextI18n", "StringFormatMatches")
    override fun onLocationChanged(location: Location) {
        Log.d("NEW_LOCATION", " ON_LOCATION_CHANGED")
        Log.d("NEW_LOCATION", " Tracking $shouldTracking")
        if (destinationLocation != null && shouldTracking) {
            Log.d(
                "NEW_LOCATION",
                " Destination_Location ${destinationLocation!!.latitude} ${destinationLocation!!.longitude}"
            )
            // update marker location
            updateVehicleMarker(location)
            var distance = 0.0
            Log.d("NEW_LOCATION", "INIT_CURRENT_DISTANCE = $distance")
            var distanceString = "0"
            // estimated time and distance
            val directionsResult: DirectionsResult = DirectionsApi.newRequest(getGeoContext())
                .mode(TravelMode.DRIVING) // You can change the mode as needed
                .origin(getOrigin(location.latitude, location.longitude))
                .destination(
                    getDestination(
                        destinationLocation!!.latitude,
                        destinationLocation!!.longitude
                    )
                )
                .await()
            // Extract ETA from the DirectionsResult
            if (directionsResult.routes.isNotEmpty()) {
                // values for destination
                distance = directionsResult.routes[0].legs[0].distance.inMeters.toDouble()
                distanceString = if (distance > 1000)
                    "${distance / 1000}".plus(getString(R.string.km_label))
                else "$distance".plus(getString(R.string.m_label))
                binding.frameStartTrip.itemCancelDestination.textView3.text =
                    "${getString(R.string.trip_end_here)} $distanceString"
                val durationInSeconds = directionsResult.routes[0].legs[0].duration.inSeconds
                val etaMinutes = TimeUnit.SECONDS.toMinutes(durationInSeconds)
                binding.frameStartTrip.tripHeader.apply {
                    tripTime.text = "$etaMinutes Min "
                    tripDistance.text = distanceString
                }
                Log.d("NEW_LOCATION", "CURRENT_DISTANCE = $distance")
                Log.d("NEW_LOCATION", "ESTIMATED TIME TO ARRIVE = $etaMinutes minutes")
            }

            // address name
            val geocoder = Geocoder(this, Locale.getDefault())
            val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
            if (addresses!!.isNotEmpty()) {
                val currentLocationName = addresses[0]?.getAddressLine(0)
                Log.d("NEW_LOCATION", "CURRENT LOCATION NAME = $currentLocationName")
                binding.frameStartTrip.itemCancelCurrentLocation.apply {
                    tripAddress.text = currentLocationName
                    textView3.text = distanceString
                }
            }
            Log.d("NEW_LOCATION", "CURRENT_DISTANCE = $distance")
            googleMap.clear()
            drawCurrentOrderPath(
                LatLng(location.latitude, location.longitude),
                LatLng(destinationLocation!!.latitude, destinationLocation!!.longitude)
            )

            if (distance < ARRIVAL_DISTANCE) {
                mapViewModel.taskArrival(
                    orderID,
                    TaskArrivalRequest(latitude, longitude, getCurrentTime())
                )
            }
        } else {
            Log.d("NEW_LOCATION", " Current_Location ${location.latitude} ${location.longitude}")
        }
    }

    override fun orderClick(order: NearestTasksEntity.Trips.Orders) {
        when (order.status) {
            "started" -> {
                mapViewModel.startTask(
                    order.id,
                    StartTaskRequest(latitude, longitude, getCurrentTime())
                )
            }

            "arrived" -> {
                orderID = order.id
                mapViewModel.taskArrival(
                    order.id,
                    TaskArrivalRequest(latitude, longitude, getCurrentTime())
                )
            }

            else -> {
                val intent = Intent(this, ScanPackagesActivity::class.java)
                intent.putExtra("taskId", order.id)
                startActivityForResult(intent, SCAN_PACKAGE_REQUEST_CODE)
            }
        }
    }

    private fun getCurrentTime(): String {
        val currentDateTime = LocalDateTime.now()
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        return currentDateTime.format(formatter)
    }
    private fun  notTripsFound(){
        googleMap.clear()
        binding.taskContainer.visibility= View.GONE
        binding.ivNavigation.visibility= View.GONE
        binding.btOptimizeRoute.visibility= View.GONE
        binding.flReasonsBottomSheet.visibility= View.GONE
        binding.emptyContainer.visibility= View.VISIBLE
        val markerOptions = MarkerOptions()
        val currentCoordinates = LatLng(latitude.toDouble(), longitude.toDouble())
        markerOptions.position(currentCoordinates)
        currentLocationMarker = googleMap.addMarker(markerOptions)!!
        setMarkerIcon(currentLocationMarker)
        animateCamera(currentCoordinates)
    }
    override fun onResume() {
        super.onResume()
        if (savePref.tripCompleted) {
            showSuccessAlert(getString(R.string.trip_completed_successfully)) {
                notTripsFound()
            }
        }
        else
            getCurrentLocation()

        Log.d("TEST-TAG", "OnResume")
//        observeToSortOrders()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == SCAN_PACKAGE_REQUEST_CODE) {
            if (resultCode == RESULT_OK || resultCode == RESULT_CANCELED) {
                Log.d("RESULT_OK", "hi , i come from scan package ")
                getAllTasks(latitude.toDouble(), longitude.toDouble())
            }
        }
    }
}