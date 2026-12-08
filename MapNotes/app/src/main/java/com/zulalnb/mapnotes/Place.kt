package com.zulalnb.mapnotes

import com.google.android.gms.maps.model.LatLng
import com.google.gson.annotations.SerializedName

data class Place(
    @SerializedName("title")
    var title: String = "",
    @SerializedName("detail")
    var detail: String = "",
    @SerializedName("location")
    val location: LatLng? = null,
)