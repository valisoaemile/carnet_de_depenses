package com.example.carnetdedpenses.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carnetdedpenses.Data.TransactionDao
import com.example.carnetdedpenses.Data.TransactionEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BudgetUiState(
    val solde: Long = 0L,
    val totalEntrees: Long = 0L,
    val totalDepenses: Long = 0L,
    val transactions: List<TransactionEntity> = emptyList()
)

data class FormUiState(
    val isSheetOpen: Boolean = false,
    val type: String = "DEPENSE",
    val montantInput: String = "",
    val libelleInput: String = ""
) {
    val isValid: Boolean
        get() {
            val montantVal = montantInput.toLongOrNull() ?: 0L
            return montantVal > 0L && libelleInput.trim().isNotEmpty()
        }
}

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val transactionDao: TransactionDao
) : ViewModel() {

    val budgetState: StateFlow<BudgetUiState> = combine(
        transactionDao.getTotalEntrees(),
        transactionDao.getTotalDepenses(),
        transactionDao.getLast20Transactions()
    ) { entrees, depenses, list ->
        BudgetUiState(
            solde = entrees - depenses,
            totalEntrees = entrees,
            totalDepenses = depenses,
            transactions = list
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BudgetUiState()
    )

    private val _formState = MutableStateFlow(FormUiState())
    val formState: StateFlow<FormUiState> = _formState.asStateFlow()

    fun openForm() {
        _formState.update { it.copy(isSheetOpen = true) }
    }

    fun closeForm() {
        _formState.value = FormUiState(isSheetOpen = false)
    }

    fun onTypeChange(newType: String) {
        _formState.update { it.copy(type = newType) }
    }

    fun onMontantChange(newValue: String) {
        val digitsOnly = newValue.filter { it.isDigit() }
        _formState.update { it.copy(montantInput = digitsOnly) }
    }

    fun onLibelleChange(newValue: String) {
        _formState.update { it.copy(libelleInput = newValue) }
    }

    fun saveTransaction() {
        val currentForm = _formState.value
        val montant = currentForm.montantInput.toLongOrNull() ?: return
        val libelle = currentForm.libelleInput.trim()

        if (montant <= 0L || libelle.isEmpty()) return

        viewModelScope.launch {
            transactionDao.insertTransaction(
                TransactionEntity(
                    type = currentForm.type,
                    montant = montant,
                    libelle = libelle,
                    dateTimestamp = System.currentTimeMillis()
                )
            )
            closeForm()
        }
    }
}