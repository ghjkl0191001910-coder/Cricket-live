package com.example.bluetooth

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.example.model.BatsmanState
import com.example.model.BowlerState
import com.example.model.CricketMatchState
import com.example.model.MatchImages
import com.example.model.TeamInfo
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File

object BluetoothSyncCodec {

    fun encodeStatePacket(
        state: CricketMatchState,
        includeImages: Boolean = false
    ): String {
        val root = JSONObject().apply {
            put("type", "STATE")
            put("runs", state.runs)
            put("wickets", state.wickets)
            put("balls", state.balls)
            put("striker", state.striker)
            put("battingTeamIndex", state.battingTeamIndex)
            put("tourney", state.tourney)
            put("matchTime", state.matchTime)

            put("bat1", JSONObject().apply {
                put("name", state.bat1.name)
                put("runs", state.bat1.runs)
                put("balls", state.bat1.balls)
            })
            put("bat2", JSONObject().apply {
                put("name", state.bat2.name)
                put("runs", state.bat2.runs)
                put("balls", state.bat2.balls)
            })
            put("bowler", JSONObject().apply {
                put("name", state.bowler.name)
                put("runs", state.bowler.runs)
                put("wickets", state.bowler.wickets)
                put("balls", state.bowler.balls)
                put("maidens", state.bowler.maidens)
                put("currentOverRuns", state.bowler.currentOverRuns)
            })
            put("team1", JSONObject().apply {
                put("fullName", state.team1.fullName)
                put("shortName", state.team1.shortName)
                put("squad", JSONArray(state.team1.squad))
            })
            put("team2", JSONObject().apply {
                put("fullName", state.team2.fullName)
                put("shortName", state.team2.shortName)
                put("squad", JSONArray(state.team2.squad))
            })

            if (includeImages) {
                put("images", JSONObject().apply {
                    put("flag1", encodeFileToBase64Thumbnail(state.images.flag1Uri))
                    put("flag2", encodeFileToBase64Thumbnail(state.images.flag2Uri))
                    put("bat1", encodeFileToBase64Thumbnail(state.images.bat1Uri))
                    put("bat2", encodeFileToBase64Thumbnail(state.images.bat2Uri))
                    put("bowl", encodeFileToBase64Thumbnail(state.images.bowlUri))
                })
            }
        }
        return root.toString()
    }

    fun decodeStatePacket(
        jsonLine: String,
        currentState: CricketMatchState,
        saveDecodedImage: (slot: String, bytes: ByteArray?) -> String? = { _, _ -> null }
    ): CricketMatchState? {
        return runCatching {
            val root = JSONObject(jsonLine.trim())
            if (root.optString("type") != "STATE") return null

            val bat1Obj = root.getJSONObject("bat1")
            val bat2Obj = root.getJSONObject("bat2")
            val bowlObj = root.getJSONObject("bowler")
            val t1Obj = root.getJSONObject("team1")
            val t2Obj = root.getJSONObject("team2")

            val images = if (root.has("images")) {
                val imgObj = root.getJSONObject("images")
                MatchImages(
                    flag1Uri = decodeBase64Field(imgObj.optString("flag1", ""), "flag1", saveDecodedImage),
                    flag2Uri = decodeBase64Field(imgObj.optString("flag2", ""), "flag2", saveDecodedImage),
                    bat1Uri = decodeBase64Field(imgObj.optString("bat1", ""), "bat1", saveDecodedImage),
                    bat2Uri = decodeBase64Field(imgObj.optString("bat2", ""), "bat2", saveDecodedImage),
                    bowlUri = decodeBase64Field(imgObj.optString("bowl", ""), "bowl", saveDecodedImage)
                )
            } else {
                currentState.images
            }

            CricketMatchState(
                runs = root.getInt("runs"),
                wickets = root.getInt("wickets"),
                balls = root.getInt("balls"),
                striker = root.getInt("striker"),
                battingTeamIndex = root.optInt("battingTeamIndex", 1),
                tourney = root.getString("tourney"),
                matchTime = root.getString("matchTime"),
                bat1 = BatsmanState(
                    name = bat1Obj.getString("name"),
                    runs = bat1Obj.getInt("runs"),
                    balls = bat1Obj.getInt("balls")
                ),
                bat2 = BatsmanState(
                    name = bat2Obj.getString("name"),
                    runs = bat2Obj.getInt("runs"),
                    balls = bat2Obj.getInt("balls")
                ),
                bowler = BowlerState(
                    name = bowlObj.getString("name"),
                    runs = bowlObj.getInt("runs"),
                    wickets = bowlObj.getInt("wickets"),
                    balls = bowlObj.getInt("balls"),
                    maidens = bowlObj.getInt("maidens"),
                    currentOverRuns = bowlObj.optInt("currentOverRuns", 0)
                ),
                team1 = TeamInfo(
                    fullName = t1Obj.getString("fullName"),
                    shortName = t1Obj.getString("shortName"),
                    squad = jsonArrayToList(t1Obj.getJSONArray("squad"))
                ),
                team2 = TeamInfo(
                    fullName = t2Obj.getString("fullName"),
                    shortName = t2Obj.getString("shortName"),
                    squad = jsonArrayToList(t2Obj.getJSONArray("squad"))
                ),
                images = images
            )
        }.getOrNull()
    }

    private fun jsonArrayToList(array: JSONArray): List<String> {
        return List(array.length()) { index -> array.optString(index) }
            .filter { it.isNotBlank() }
    }

    private fun decodeBase64Field(
        encoded: String,
        slot: String,
        saveDecodedImage: (String, ByteArray?) -> String?
    ): String? {
        if (encoded.isBlank()) return saveDecodedImage(slot, null)
        val bytes = runCatching { Base64.decode(encoded, Base64.NO_WRAP) }.getOrNull() ?: return null
        return saveDecodedImage(slot, bytes)
    }

    private fun encodeFileToBase64Thumbnail(path: String?): String {
        if (path.isNullOrBlank()) return ""
        val file = File(path)
        if (!file.exists()) return ""
        return runCatching {
            val bitmap = BitmapFactory.decodeFile(path) ?: return ""
            val maxDim = 160
            val scale = minOf(maxDim.toFloat() / bitmap.width, maxDim.toFloat() / bitmap.height, 1f)
            val targetW = (bitmap.width * scale).toInt().coerceAtLeast(1)
            val targetH = (bitmap.height * scale).toInt().coerceAtLeast(1)
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(bitmap, targetW, targetH, true).also {
                    if (it != bitmap) bitmap.recycle()
                }
            } else {
                bitmap
            }
            val stream = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 70, stream)
            scaled.recycle()
            Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
        }.getOrDefault("")
    }
}
