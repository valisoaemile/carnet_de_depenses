package com.example.carnetdedpenses.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.NorthEast
import androidx.compose.material.icons.filled.SouthWest
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.carnetdedpenses.Data.TransactionEntity
import com.example.carnetdedpenses.Util.formatAriary
import com.example.carnetdedpenses.Util.formatTransactionDate
import com.example.carnetdedpenses.ui.viewmodel.BudgetViewModel
import com.example.carnetdedpenses.ui.viewmodel.FormUiState

private val DarkCardColor = Color(0xFF1A1A1A)
private val LightCardColor = Color(0xFFF3F3F5)
private val GreenAmountColor = Color(0xFF1B8A3D)
private val RedAmountColor = Color(0xFFC62828)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(
    viewModel: BudgetViewModel = hiltViewModel()
) {
    val budgetState by viewModel.budgetState.collectAsState()
    val formState by viewModel.formState.collectAsState()

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Mon budget",
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = DarkCardColor
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.openForm() },
                containerColor = DarkCardColor,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Ajouter une transaction"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // 1. Carte Solde (toute la largeur)
            SoldeCard(solde = budgetState.solde)

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Cartes Entrées et Dépenses côte à côte
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryCard(
                    title = "Entrées",
                    amount = budgetState.totalEntrees,
                    isEntree = true,
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    title = "Dépenses",
                    amount = budgetState.totalDepenses,
                    isEntree = false,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3. Section Dernières transactions
            Text(
                text = "Dernières transactions",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = DarkCardColor
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (budgetState.transactions.isEmpty()) {
                EmptyTransactionsView(modifier = Modifier.weight(1f))
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(
                        items = budgetState.transactions,
                        key = { it.id }
                    ) { transaction ->
                        TransactionItemRow(transaction = transaction)
                        HorizontalDivider(color = Color(0xFFF0F0F0), thickness = 1.dp)
                    }
                }
            }
        }

        // 4. Formulaire ModalBottomSheet
        if (formState.isSheetOpen) {
            ModalBottomSheet(
                onDismissRequest = { viewModel.closeForm() },
                containerColor = Color.White,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                TransactionFormContent(
                    formState = formState,
                    onTypeChange = viewModel::onTypeChange,
                    onMontantChange = viewModel::onMontantChange,
                    onLibelleChange = viewModel::onLibelleChange,
                    onCancel = viewModel::closeForm,
                    onSave = viewModel::saveTransaction
                )
            }
        }
    }
}

@Composable
fun SoldeCard(solde: Long) {
    val amountColor = if (solde < 0L) RedAmountColor else Color.White

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = DarkCardColor,
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Solde",
                color = Color(0xFFB0B0B0),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = formatAriary(solde),
                color = amountColor,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Entrées – dépenses",
                color = Color(0xFF9E9E9E),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun SummaryCard(
    title: String,
    amount: Long,
    isEntree: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = LightCardColor,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isEntree) Icons.Default.SouthWest else Icons.Default.NorthEast,
                    contentDescription = title,
                    tint = Color(0xFF555555),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    color = Color(0xFF555555),
                    fontSize = 13.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = formatAriary(amount),
                color = DarkCardColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun EmptyTransactionsView(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(LightCardColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CreditCard,
                contentDescription = null,
                tint = Color(0xFF757575),
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Aucune transaction pour l'instant",
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = DarkCardColor
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Appuyez sur + pour noter votre\npremière entrée ou dépense.",
            fontSize = 13.sp,
            color = Color(0xFF757575),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun TransactionItemRow(transaction: TransactionEntity) {
    val isEntree = transaction.type == "ENTREE"
    val signedAmount = if (isEntree) {
        "+ ${formatAriary(transaction.montant)}"
    } else {
        "– ${formatAriary(transaction.montant)}"
    }
    val amountColor = if (isEntree) GreenAmountColor else RedAmountColor

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(LightCardColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isEntree) Icons.Default.SouthWest else Icons.Default.NorthEast,
                contentDescription = null,
                tint = Color(0xFF424242),
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = transaction.libelle,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = DarkCardColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = formatTransactionDate(transaction.dateTimestamp),
                fontSize = 12.sp,
                color = Color(0xFF757575)
            )
        }

        Text(
            text = signedAmount,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = amountColor
        )
    }
}

@Composable
fun TransactionFormContent(
    formState: FormUiState,
    onTypeChange: (String) -> Unit,
    onMontantChange: (String) -> Unit,
    onLibelleChange: (String) -> Unit,
    onCancel: () -> Unit,
    onSave: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
    ) {
        Text(
            text = "Nouvelle transaction",
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = DarkCardColor
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Type",
            fontSize = 13.sp,
            color = Color(0xFF555555),
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Sélecteur Entrée / Dépense
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            val isEntreeSelected = formState.type == "ENTREE"

            OutlinedButton(
                onClick = { onTypeChange("ENTREE") },
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp),
                shape = RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (isEntreeSelected) DarkCardColor else Color.White,
                    contentColor = if (isEntreeSelected) Color.White else DarkCardColor
                ),
                border = BorderStroke(1.dp, Color(0xFFD0D0D0))
            ) {
                if (isEntreeSelected) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text("Entrée", fontWeight = FontWeight.SemiBold)
            }

            OutlinedButton(
                onClick = { onTypeChange("DEPENSE") },
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp),
                shape = RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (!isEntreeSelected) DarkCardColor else Color.White,
                    contentColor = if (!isEntreeSelected) Color.White else DarkCardColor
                ),
                border = BorderStroke(1.dp, Color(0xFFD0D0D0))
            ) {
                if (!isEntreeSelected) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text("Dépense", fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Montant",
            fontSize = 13.sp,
            color = Color(0xFF555555),
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = formState.montantInput,
            onValueChange = onMontantChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("0") },
            trailingIcon = {
                Text(
                    text = "Ar",
                    color = Color(0xFF757575),
                    modifier = Modifier.padding(end = 12.dp)
                )
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Libellé",
            fontSize = 13.sp,
            color = Color(0xFF555555),
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = formState.libelleInput,
            onValueChange = onLibelleChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("Ex. Taxi-be") },
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "La date et l'heure sont enregistrées automatiquement.",
            fontSize = 12.sp,
            color = Color(0xFF757575)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFD0D0D0)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkCardColor)
            ) {
                Text("Annuler", fontWeight = FontWeight.SemiBold)
            }

            Button(
                onClick = onSave,
                enabled = formState.isValid,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkCardColor,
                    contentColor = Color.White
                )
            ) {
                Text("Enregistrer", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}