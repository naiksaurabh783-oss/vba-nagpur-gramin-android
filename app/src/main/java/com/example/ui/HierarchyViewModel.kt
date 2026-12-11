package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Division
import com.example.data.Gan
import com.example.data.GramPanchayat
import com.example.data.HierarchyRepository
import com.example.data.OverallStats
import com.example.data.Taluka
import com.example.data.Village
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class HierarchyUiState(
    val talukas: List<Taluka> = emptyList(),
    val overallStats: OverallStats = OverallStats(0, 0, 0, 0, 0),
    val selectedTaluka: Taluka? = null,
    val selectedDivision: Division? = null,
    val selectedGan: Gan? = null,
    val selectedGp: GramPanchayat? = null,
    val selectedVillage: Village? = null,
    val isLoading: Boolean = true
) {
    val availableDivisions: List<Division>
        get() = selectedTaluka?.divisions ?: emptyList()

    val availableGans: List<Gan>
        get() = selectedDivision?.gans ?: emptyList()

    val availableGps: List<GramPanchayat>
        get() = selectedGan?.gramPanchayats ?: emptyList()

    val availableVillages: List<Village>
        get() = selectedGp?.villages ?: emptyList()

    val hasAnySelection: Boolean
        get() = selectedTaluka != null
}

class HierarchyViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(HierarchyUiState())
    val uiState: StateFlow<HierarchyUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val (talukas, stats) = withContext(Dispatchers.IO) {
                val context = getApplication<Application>()
                val loadedTalukas = HierarchyRepository.getTalukas(context)
                val loadedStats = HierarchyRepository.getOverallStats(context)
                loadedTalukas to loadedStats
            }
            _uiState.update {
                it.copy(
                    talukas = talukas,
                    overallStats = stats,
                    isLoading = false
                )
            }
        }
    }

    fun selectTaluka(taluka: Taluka?) {
        if (taluka == null) {
            resetAll()
            return
        }

        var autoDiv: Division? = null
        var autoGan: Gan? = null
        var autoGp: GramPanchayat? = null
        var autoVillage: Village? = null

        val divs = taluka.divisions
        if (divs.size == 1) {
            autoDiv = divs.first()
            val gans = autoDiv.gans
            if (gans.size == 1) {
                autoGan = gans.first()
                val gps = autoGan.gramPanchayats
                if (gps.size == 1) {
                    autoGp = gps.first()
                    val villages = autoGp.villages
                    if (villages.size == 1) {
                        autoVillage = villages.first()
                    }
                }
            }
        }

        _uiState.update {
            it.copy(
                selectedTaluka = taluka,
                selectedDivision = autoDiv,
                selectedGan = autoGan,
                selectedGp = autoGp,
                selectedVillage = autoVillage
            )
        }
    }

    fun selectDivision(division: Division?) {
        if (division == null) {
            _uiState.update {
                it.copy(
                    selectedDivision = null,
                    selectedGan = null,
                    selectedGp = null,
                    selectedVillage = null
                )
            }
            return
        }

        var autoGan: Gan? = null
        var autoGp: GramPanchayat? = null
        var autoVillage: Village? = null

        val gans = division.gans
        if (gans.size == 1) {
            autoGan = gans.first()
            val gps = autoGan.gramPanchayats
            if (gps.size == 1) {
                autoGp = gps.first()
                val villages = autoGp.villages
                if (villages.size == 1) {
                    autoVillage = villages.first()
                }
            }
        }

        _uiState.update {
            it.copy(
                selectedDivision = division,
                selectedGan = autoGan,
                selectedGp = autoGp,
                selectedVillage = autoVillage
            )
        }
    }

    fun selectGan(gan: Gan?) {
        if (gan == null) {
            _uiState.update {
                it.copy(
                    selectedGan = null,
                    selectedGp = null,
                    selectedVillage = null
                )
            }
            return
        }

        var autoGp: GramPanchayat? = null
        var autoVillage: Village? = null

        val gps = gan.gramPanchayats
        if (gps.size == 1) {
            autoGp = gps.first()
            val villages = autoGp.villages
            if (villages.size == 1) {
                autoVillage = villages.first()
            }
        }

        _uiState.update {
            it.copy(
                selectedGan = gan,
                selectedGp = autoGp,
                selectedVillage = autoVillage
            )
        }
    }

    fun selectGp(gp: GramPanchayat?) {
        if (gp == null) {
            _uiState.update {
                it.copy(
                    selectedGp = null,
                    selectedVillage = null
                )
            }
            return
        }

        val autoVillage = if (gp.villages.size == 1) gp.villages.first() else null

        _uiState.update {
            it.copy(
                selectedGp = gp,
                selectedVillage = autoVillage
            )
        }
    }

    fun selectVillage(village: Village?) {
        _uiState.update {
            it.copy(selectedVillage = village)
        }
    }

    fun clearToTaluka() {
        _uiState.update {
            it.copy(
                selectedDivision = null,
                selectedGan = null,
                selectedGp = null,
                selectedVillage = null
            )
        }
    }

    fun clearToDivision() {
        _uiState.update {
            it.copy(
                selectedGan = null,
                selectedGp = null,
                selectedVillage = null
            )
        }
    }

    fun clearToGan() {
        _uiState.update {
            it.copy(
                selectedGp = null,
                selectedVillage = null
            )
        }
    }

    fun clearToGp() {
        _uiState.update {
            it.copy(selectedVillage = null)
        }
    }

    fun resetAll() {
        _uiState.update {
            it.copy(
                selectedTaluka = null,
                selectedDivision = null,
                selectedGan = null,
                selectedGp = null,
                selectedVillage = null
            )
        }
    }

    fun buildShareText(): String {
        val state = _uiState.value
        val sb = StringBuilder()
        sb.append("Vanchit Bahujan Aghadi - Nagpur Gramin\n")
        sb.append("वंचित बहुजन आघाडी - नागपूर ग्रामीण\n")

        val parts = mutableListOf<String>()
        state.selectedTaluka?.let { parts.add("तालुका: ${it.name}") }
        state.selectedDivision?.let { parts.add("जिल्हा परिषद सर्कल (Z.P. Circle): ${it.name}") }
        state.selectedGan?.let { parts.add("पंचायत समिती सर्कल (P.S. Circle): ${it.name}") }
        state.selectedGp?.let { parts.add("ग्रामपंचायत: ${it.strippedName}") }
        state.selectedVillage?.let { parts.add("गाव: ${it.strippedName}") }

        if (parts.isNotEmpty()) {
            sb.append("\n")
            sb.append(parts.joinToString("\n"))
        } else {
            val stats = state.overallStats
            sb.append("\nतालुके: ${stats.totalTalukas} | जि.प. सर्कल: ${stats.totalDivisions} | पं.स. सर्कल: ${stats.totalGans} | ग्रामपंचायती: ${stats.totalGps} | गावे: ${stats.totalVillages}")
        }

        sb.append("\n\nजय भीम")
        return sb.toString()
    }
}
