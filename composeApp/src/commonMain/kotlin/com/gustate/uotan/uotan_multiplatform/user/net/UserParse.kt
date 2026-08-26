package com.gustate.uotan.uotan_multiplatform.user.net

import com.fleeksoft.ksoup.Ksoup
import com.gustate.uotan.uotan_multiplatform.user.model.Mine
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.net.KtorClient
import com.gustate.uotan.uotan_multiplatform.utils.net.UserId
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.Parameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

/*object UserParse {

    suspend fun parseMineData(
        userId: UserId = -1,
        onSuccess: (mine: Mine) -> Unit,
        onException: (e: Exception) -> Unit
    ): Unit =
        withContext(context = Dispatchers.IO) {
            try {
                val client = KtorClient()[userId]
                val detailsUrl = "${Utils.baseUrl}/account/account-details/"
                val detailsResponse = client.get(urlString = detailsUrl)
                val document = Ksoup.parse(html = detailsResponse.bodyAsText())
                val pageContent = document
                    .getElementsByClass(className = "p-body-pageContent")
                    .first()
                val blockBody = pageContent!!
                    .getElementsByClass(className = "block-body")
                    .first()
                val formRows = blockBody!!
                    .getElementsByClass(className = "formRow")
                var userName = ""
                var phoneNumber = ""
                var email = ""
                var emailChoice = false
                var avatar = ""
                var userId = ""
                var cover = ""
                var birthday = ""
                var address = ""
                var home = ""
                var device = ""
                var signature = ""
                for (index in formRows.indices) {
                    val title = formRows[index]
                        .getElementsByTag(tagName = "dt")
                        .first()
                        ?.getElementsByClass(className = "formRow-label")
                        ?.first()
                        ?.text()
                        ?: ""
                    when (title) {
                        "用户名" -> {
                            userName = formRows[index]
                                .getElementsByTag(tagName = "dd")
                                .first()
                                ?.ownText()
                                ?: ""
                        }

                        "手机号码" -> {
                            phoneNumber = formRows[index]
                                .getElementsByTag(tagName = "dd")
                                .first()
                                ?.ownText()
                                ?: ""
                        }

                        "邮件" -> {
                            email = formRows[index]
                                .getElementsByTag(tagName = "dd")
                                .first()
                                ?.ownText()
                                ?: ""
                        }

                        "邮件选项" -> {
                            emailChoice = (formRows[index]
                                .getElementsByTag(tagName = "input")
                                .first()
                                ?.attr(attributeKey = "value")
                                ?: "") == "1"
                        }

                        "头像" -> {
                            avatar = formRows[index]
                                .getElementsByTag(tagName = "img")
                                .first()
                                ?.attr(attributeKey = "srcset")
                                ?: ""
                            userId = formRows[index]
                                .getElementsByTag(tagName = "a")
                                .first()
                                ?.attr(attributeKey = "data-user-id")
                                ?: ""
                        }

                        "个人空间背景" -> {
                            val coverStyle = formRows[index]
                                .getElementsByTag(tagName = "dd")
                                .first()
                                ?.getElementsByTag(tagName = "div")
                                ?.first()
                                ?.attr(attributeKey = "style")
                                ?: ""
                            val regex = Regex(pattern = """url\(([^)]+)""")
                            val matchResult = regex.find(input = coverStyle)
                            cover = matchResult
                                ?.groupValues
                                ?.get(1)
                                ?: ""
                        }

                        "出生日期" -> {
                            birthday = formRows[index]
                                .getElementsByTag(tagName = "dd")
                                .first()
                                ?.ownText()
                                ?: ""
                        }

                        "所在地" -> {
                            address = formRows[index]
                                .getElementsByClass(className = "input")
                                .first()
                                ?.attr(attributeKey = "value")
                                ?: ""
                        }

                        "主页" -> {
                            home = formRows[index]
                                .getElementsByClass(className = "input")
                                .first()
                                ?.attr(attributeKey = "value")
                                ?: ""
                        }

                        "设备" -> {
                            val deviceElements = formRows[index]
                                .getElementsByTag(tagName = "dd")
                                .first()
                                ?.getElementsByTag(tagName = "select")
                                ?.first()
                                ?.getElementsByTag(tagName = "option")
                            deviceElements?.forEach { element ->
                                if (element.attr(attributeKey = "selected") == "selected") {
                                    device = element.text()
                                }
                            }
                        }

                        "个性签名" -> {
                            signature = formRows[index]
                                .getElementsByClass("input")[1].text()
                        }
                    }
                }

                val profileUrl = "${Utils.baseUrl}/members/$userId/"
                val profileResponse = client.get(urlString = profileUrl)
                val profileDocument = Ksoup.parse(html = profileResponse.bodyAsText())
                val authDocuments = profileDocument
                    .getElementsByClass(className = "memberHeader-banners")
                    .first()
                    ?.getElementsByTag(tagName = "em")
                var auth = ""
                if (authDocuments != null) {
                    for (index in authDocuments.indices) {
                        auth = if (index == 0) {
                            authDocuments[index]
                                .getElementsByTag(tagName = "strong")
                                .text()
                        } else {
                            "$auth  " +
                                    authDocuments[index]
                                        .getElementsByTag(tagName = "strong")
                                        .first()
                                        ?.text()
                        }
                    }
                }

                val ipAddress = profileDocument
                    .getElementsByClass(className = "memberHeader-blurb user-login-ip")
                    .first()
                    ?.getElementsByTag(tagName = "li")
                    ?.last()
                    ?.text()
                    ?: ""

                val countDocuments = profileDocument
                    .getElementsByClass(className = "pairJustifier")
                    .first()
                    ?.getElementsByTag(tagName = "dl")

                val postCount = countDocuments
                    ?.get(0)
                    ?.getElementsByTag(tagName = "a")
                    ?.first()
                    ?.text()
                    ?: "0"

                val resCount = countDocuments
                    ?.get(1)
                    ?.getElementsByTag(tagName = "a")
                    ?.first()
                    ?.text()
                    ?: "0"

                val pointsElement = document
                    .getElementsByClass(className = "menu-row menu-row--highlighted")
                    .first()

                val points = pointsElement
                    ?.getElementsByTag(tagName = "dd")
                    ?.get(0)
                    ?.text()
                    ?: "0"

                val uCoin = pointsElement
                    ?.getElementsByTag("dd")
                    ?.get(1)
                    ?.text()
                    ?: "0"
                onSuccess(
                    Mine(
                        userName = userName,
                        cover = cover,
                        avatar = avatar,
                        signature = signature,
                        auth = auth,
                        postCount = postCount,
                        resCount = resCount,
                        userId = userId,
                        points = points,
                        uCoin = uCoin,
                        ipAddress = ipAddress,
                        phoneNumber = phoneNumber,
                        email = email,
                        emailChoice = emailChoice,
                        birthday = birthday,
                        address = address,
                        home = home,
                        device = device
                    )
                )
            } catch (e: Exception) {
                onException(e)
            }
        }

    suspend fun doClockIn(
        userId: UserId,
        onSuccess: (isClockIn: Boolean, points: String) -> Unit,
        onException: (e: Exception) -> Unit
    ): Unit =
        withContext(context = Dispatchers.IO) {
            try {
                val client = KtorClient()[userId]
                val response = client.get(
                    urlString = "${Utils.baseUrl}/account/account-details/"
                )
                val xfToken = Ksoup.parse(html = response.bodyAsText())
                    .select(cssQuery = "input[name=_xfToken]")
                    .first()
                    ?.attr(attributeKey = "value")
                    ?: ""
                client.submitForm(
                    url = "${Utils.baseUrl}/mjc-credits/clock",
                    formParameters = Parameters.Companion.build {
                        append(name = "_xfToken", value = xfToken)
                    },
                    block = {
                        header("Content-Type", "application/x-www-form-urlencoded")
                        header("Origin", Utils.baseUrl)
                        header("Referer", url)
                    }
                )
                isClockIn(
                    userId = userId,
                    onSuccess = { isClockIn, points ->
                        onSuccess(
                            isClockIn,
                            points
                        )
                    },
                    onException = { e ->
                        onException(e)
                    }
                )
            } catch (e: Exception) {
                onException(e)
            }
        }

    suspend fun isClockIn(
        userId: UserId,
        onSuccess: (isClockIn: Boolean, points: String) -> Unit,
        onException: (e: Exception) -> Unit
    ): Unit =
        withContext(context = Dispatchers.IO) {
            try {
                val client = KtorClient()[userId]
                val response = client.get(urlString = Utils.baseUrl)
                val document = Ksoup.parse(html = response.bodyAsText())
                val buttonText = document
                    .getElementsByClass(className = "block-body block-row")
                    .last()
                    ?.getElementsByTag(tagName = "span")
                    ?.text()
                    ?: ""
                val points = document
                    .getElementsByClass(className = "menu-row menu-row--highlighted")
                    .first()
                    ?.getElementsByTag(tagName = "dd")
                    ?.get(0)
                    ?.text()
                    ?: "0"
                val isClockIn = buttonText == "今日已签到"
                onSuccess(
                    isClockIn,
                    points
                )
            } catch (e: Exception) {
                onException(e)
            }
        }
}*/