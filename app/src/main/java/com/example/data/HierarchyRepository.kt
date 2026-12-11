package com.example.data

import android.content.Context
import org.json.JSONArray
import java.io.BufferedReader
import java.io.InputStreamReader

object HierarchyRepository {
    private var cachedTalukas: List<Taluka>? = null
    private var cachedStats: OverallStats? = null

    fun getTalukas(context: Context): List<Taluka> {
        cachedTalukas?.let { return it }
        val talukas = loadHierarchyFromJson(context)
        cachedTalukas = talukas
        return talukas
    }

    fun getOverallStats(context: Context): OverallStats {
        cachedStats?.let { return it }
        val talukas = getTalukas(context)
        var totalDivisions = 0
        var totalGans = 0
        var totalGps = 0
        var totalVillages = 0

        for (t in talukas) {
            totalDivisions += t.divisionsCount
            totalGans += t.gansCount
            totalGps += t.gpCount
            totalVillages += t.villageCount
        }

        val stats = OverallStats(
            totalTalukas = talukas.size,
            totalDivisions = totalDivisions,
            totalGans = totalGans,
            totalGps = totalGps,
            totalVillages = totalVillages
        )
        cachedStats = stats
        return stats
    }

    private fun loadHierarchyFromJson(context: Context): List<Taluka> {
        val jsonString = context.assets.open("hierarchy_data.json").use { inputStream ->
            BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8)).readText()
        }

        val talukaList = mutableListOf<Taluka>()
        val rootArray = JSONArray(jsonString)

        for (i in 0 until rootArray.length()) {
            val talukaEntry = rootArray.getJSONArray(i)
            val talukaName = talukaEntry.getString(0)
            val divisionsArray = talukaEntry.getJSONArray(1)

            val divisionsList = mutableListOf<Division>()
            for (j in 0 until divisionsArray.length()) {
                val divisionEntry = divisionsArray.getJSONArray(j)
                val divisionName = divisionEntry.getString(0)
                val gansArray = divisionEntry.getJSONArray(1)

                val gansList = mutableListOf<Gan>()
                for (k in 0 until gansArray.length()) {
                    val ganEntry = gansArray.getJSONArray(k)
                    val ganName = ganEntry.getString(0)
                    val gpsArray = ganEntry.getJSONArray(1)

                    val gpsList = mutableListOf<GramPanchayat>()
                    for (l in 0 until gpsArray.length()) {
                        val gpEntry = gpsArray.getJSONArray(l)
                        val gpName = gpEntry.getString(0)
                        val villagesArray = gpEntry.getJSONArray(1)

                        val villageList = mutableListOf<Village>()
                        for (m in 0 until villagesArray.length()) {
                            val villageName = villagesArray.getString(m)
                            villageList.add(
                                Village(
                                    fullName = villageName,
                                    strippedName = stripLeadingNumber(villageName)
                                )
                            )
                        }

                        gpsList.add(
                            GramPanchayat(
                                name = gpName,
                                strippedName = stripLeadingNumber(gpName),
                                villages = villageList
                            )
                        )
                    }

                    gansList.add(
                        Gan(
                            name = ganName,
                            gramPanchayats = gpsList
                        )
                    )
                }

                divisionsList.add(
                    Division(
                        name = divisionName,
                        gans = gansList
                    )
                )
            }

            talukaList.add(
                Taluka(
                    name = talukaName,
                    divisions = divisionsList
                )
            )
        }

        return talukaList
    }
}
