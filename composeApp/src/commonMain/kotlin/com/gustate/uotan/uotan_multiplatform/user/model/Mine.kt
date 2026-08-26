package com.gustate.uotan.uotan_multiplatform.user.model

import kotlinx.serialization.Serializable

@Serializable
data class Mine(
    var userName: String,
    var cover: String,
    var avatar: String,
    var signature: String,
    var auth: String,
    var postCount: String,
    var resCount: String,
    var userId: String,
    var points: String,
    var uCoin: String,
    var ipAddress: String,
    var phoneNumber: String,
    var email: String,
    var emailChoice: Boolean,
    var birthday: String,
    var address: String,
    var home: String,
    var device: String
)