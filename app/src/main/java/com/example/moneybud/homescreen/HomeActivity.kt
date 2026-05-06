package com.example.moneybud.homescreen

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.outlined.Description
import androidx.compose.foundation.border
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.MoneyOffCsred
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.OutlinedTextFieldDefaults
import com.example.moneybud.data.Transaction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.moneybud.R
import com.example.moneybud.data.AppRepository
import com.example.moneybud.data.FinanceCategory
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Locale.getDefault
import kotlin.math.roundToInt

private data class FinanceItem(
    val title: String,
    val amount: String,
    val icon: ImageVector,
    val iconTint: Color,
    val iconBg: Color
)

@Composable
fun InputContainer(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF2F2F7)) // iOS light gray
    ) {
        content()
    }
}

@Composable
fun CategoryChip(label: String, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) colorResource(R.color.brand_blue) else Color(0xFFF2F2F7))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (isSelected) Color.White else Color.Gray,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
        )
    }
}

@Composable
fun minimalTextFieldColors() = TextFieldDefaults.colors(
    focusedContainerColor = Color.Transparent,
    unfocusedContainerColor = Color.Transparent,
    focusedIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent,
    cursorColor = colorResource(R.color.primary_blue)
)

fun formatDate(millis: Long): String {
    val formatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    return formatter.format(Date(millis))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun whiteDatePickerColors() = DatePickerDefaults.colors(containerColor = Color.White)

@Composable
private fun FloatingSheetGrabHandle(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(top = 6.dp, bottom = 0.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color(0xFFBBBBBB))
        )
    }
}

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onSettingsClick: () -> Unit
) {
    var selectedTab by remember { mutableStateOf("home") }
    var sheetExpanded by remember { mutableStateOf(false) }
    var isAddingTransaction by remember { mutableStateOf(false) }
    var isAddingTask by remember { mutableStateOf(false) }
    var isFiltering by remember { mutableStateOf(false) }
    var isShowingDownloadPrompt by remember { mutableStateOf(false) }
    var isAddingBudget by remember { mutableStateOf(false) }
    val rupee = stringResource(R.string.currency_symbol)
    val context = LocalContext.current

    val configuration = LocalConfiguration.current
    val expandedSheetHeight = remember(
        configuration.screenHeightDp,
        isAddingTransaction,
        isAddingTask,
        isFiltering,
        isAddingBudget
    ) {
        val ratio = when {
            isAddingTransaction -> 0.92f
            isAddingTask -> 0.55f
            isAddingBudget -> 0.48f
            isFiltering -> 0.48f
            else -> 0.54f
        }
        (configuration.screenHeightDp * ratio).roundToInt().coerceIn(280, 1000).dp
    }

    val collapsedSheetHeight = 80.dp
    val floatHorizontal = 16.dp
    val floatBottomGap = 16.dp

    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val sheetHeight by animateDpAsState(
        targetValue = if (sheetExpanded) expandedSheetHeight else collapsedSheetHeight,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "findMyFloatSheetHeight"
    )
    val contentBottomClearance = collapsedSheetHeight + floatBottomGap + navBottom

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colorResource(R.color.screen_background))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Horizontal
                    )
                )
                .statusBarsPadding()
                .padding(bottom = contentBottomClearance)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                when (selectedTab) {
                    "home" -> {
                        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)) {
                            TopBar(
                                userName = AppRepository.profile.displayName.ifBlank {
                                    stringResource(R.string.app_name)
                                }
                            )
                            Spacer(Modifier.height(10.dp))
                            AccountBalanceCard(
                                walletName = AppRepository.profile.walletName.ifBlank {
                                    stringResource(R.string.user_details_wallet_hint)
                                },
                                balanceText = formatCurrency(rupee, AppRepository.totalBalance()),
                                income = AppRepository.sumFor(FinanceCategory.Income),
                                expense = AppRepository.sumFor(FinanceCategory.Expense),
                                lend = AppRepository.sumFor(FinanceCategory.Lend),
                                borrow = AppRepository.sumFor(FinanceCategory.Borrowed),
                                todayCount = AppRepository.todayTransactionCount()
                            )
                            Spacer(Modifier.height(10.dp))
                            FinanceGrid(rupee = rupee)
                            TransactionListSection(
                                rupee = rupee,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    "history" -> ActivityTabScreen()
                    "todo" -> TaskScreen(rupee = rupee)
                }
            }
        }

        if (sheetExpanded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.28f))
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { 
                        sheetExpanded = false 
                        isAddingTransaction = false
                        isAddingTask = false
                        isFiltering = false
                        isShowingDownloadPrompt = false
                        isAddingBudget = false
                    }
            )
        }

        val pillShape = RoundedCornerShape(38.dp)
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = floatHorizontal)
                .navigationBarsPadding()
                .padding(bottom = floatBottomGap)
                .height(sheetHeight),
            shape = pillShape,
            color = Color.White,
            border = BorderStroke(0.3.dp, Color(0x22000000))
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                FloatingSheetGrabHandle(onClick = { 
                    sheetExpanded = !sheetExpanded 
                    if (!sheetExpanded) {
                        isAddingTransaction = false
                        isAddingTask = false
                        isFiltering = false
                        isShowingDownloadPrompt = false
                        isAddingBudget = false
                    }
                })


                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = sheetExpanded)
                ) {
                    if (sheetExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            if (isAddingTransaction) {
                                AddTransactionForm(
                                    onAddClick = { title, amount, category, contact, notes, dateMillis ->
                                        AppRepository.addTransaction(title, amount, category, contact, notes, dateMillis)
                                        isAddingTransaction = false
                                        sheetExpanded = false
                                    },
                                    onCancel = { 
                                        isAddingTransaction = false
                                        sheetExpanded = false
                                    }
                                )
                            } else if (isAddingTask) {
                                AddTaskSheetContent(
                                    onAdd = { title, dateMillis, userDetails ->
                                        AppRepository.addTransaction(
                                            title = title,
                                            amount = 0.0,
                                            category = FinanceCategory.ManualTask,
                                            contact = userDetails,
                                            notes = "",
                                            dateMillis = dateMillis
                                        )
                                        isAddingTask = false
                                        sheetExpanded = false
                                    },
                                    onCancel = {
                                        isAddingTask = false
                                        sheetExpanded = false
                                    }
                                )
                            } else if (isAddingBudget) {
                                AddBudgetSheetContent(
                                    rupeeSymbol = rupee,
                                    onConfirm = { amt, cat ->
                                        AppRepository.addTransaction(
                                            title = "Budget",
                                            amount = amt,
                                            category = cat,
                                            contact = "",
                                            notes = "",
                                            dateMillis = System.currentTimeMillis()
                                        )
                                        isAddingBudget = false
                                        sheetExpanded = false
                                    },
                                    onCancel = {
                                        isAddingBudget = false
                                        sheetExpanded = false
                                    }
                                )
                            } else if (isFiltering) {
                                FilterSheetContent(onClose = {
                                    isFiltering = false
                                    sheetExpanded = false
                                })
                            } else if (isShowingDownloadPrompt) {
                                DownloadTransactionsPrompt(
                                    onBack = { isShowingDownloadPrompt = false },
                                    onDownloadClick = {
                                        Toast.makeText(context, "downloaded", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            } else {
                                SheetQuickActions(
                                    onAddTransaction = {
                                        isShowingDownloadPrompt = false
                                        isAddingBudget = false
                                        isAddingTransaction = true
                                    },
                                    onFilterTransactions = {
                                        isShowingDownloadPrompt = false
                                        isAddingBudget = false
                                        isFiltering = true
                                    },
                                    onAddTask = {
                                        isShowingDownloadPrompt = false
                                        isAddingBudget = false
                                        isAddingTask = true
                                    },
                                    onDownloadTransactions = {
                                        isShowingDownloadPrompt = true
                                    },
                                    onAddBudget = {
                                        isShowingDownloadPrompt = false
                                        isAddingBudget = true
                                    }
                                )
                            }
                        }
                    }
                }

                // Consistent Bottom Bar
                if (!isAddingTransaction && !isFiltering) {
                    BottomFloatedBar(
                        selectedTab = selectedTab,
                        onTabSelected = { 
                            selectedTab = it 
                            sheetExpanded = false
                            isAddingTransaction = false
                            isAddingTask = false
                            isFiltering = false
                            isShowingDownloadPrompt = false
                            isAddingBudget = false
                        },
                        onSettingsClick = onSettingsClick,
                        modifier = Modifier
                            .padding(start = 8.dp, end = 8.dp, bottom = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DownloadTransactionsPrompt(
    onBack: () -> Unit,
    onDownloadClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Download transactions",
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            color = Color.Black
        )
        TextButton(onClick = onDownloadClick) {
            Text("Download?")
        }
        TextButton(onClick = onBack) {
            Text("Back")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddBudgetSheetContent(
    rupeeSymbol: String,
    onConfirm: (Double, FinanceCategory) -> Unit,
    onCancel: () -> Unit
) {
    var amount by remember { mutableStateOf("") }
    val typeOptions = listOf(
        FinanceCategory.Expense to "Expense",
        FinanceCategory.Income to "Income"
    )
    var selectedType by remember { mutableStateOf(typeOptions[0]) }
    var typeMenuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Add budget",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = colorResource(R.color.text_primary)
            )
            IconButton(onClick = onCancel) {
                Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.Gray)
            }
        }

        OutlinedTextField(
            value = amount,
            onValueChange = { s ->
                if (s.all { it.isDigit() || it == '.' } && s.count { it == '.' } <= 1) {
                    amount = s
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Amount") },
            prefix = { Text(rupeeSymbol) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colorResource(R.color.primary_blue),
                focusedLabelColor = colorResource(R.color.primary_blue)
            )
        )

        ExposedDropdownMenuBox(
            expanded = typeMenuExpanded,
            onExpandedChange = { typeMenuExpanded = it }
        ) {
            OutlinedTextField(
                value = selectedType.second,
                onValueChange = {},
                readOnly = true,
                label = { Text("Type") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeMenuExpanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colorResource(R.color.primary_blue),
                    focusedLabelColor = colorResource(R.color.primary_blue)
                )
            )
            ExposedDropdownMenu(
                expanded = typeMenuExpanded,
                onDismissRequest = { typeMenuExpanded = false }
            ) {
                typeOptions.forEach { pair ->
                    DropdownMenuItem(
                        text = { Text(pair.second) },
                        onClick = {
                            selectedType = pair
                            typeMenuExpanded = false
                        }
                    )
                }
            }
        }

        Button(
            onClick = {
                val amt = amount.toDoubleOrNull() ?: return@Button
                if (amt > 0) onConfirm(amt, selectedType.first)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = amount.toDoubleOrNull()?.let { it > 0 } == true,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.primary_blue))
        ) {
            Text("Confirm", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun QuickActionRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colorResource(R.color.primary_blue),
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.width(16.dp))
        Text(text = label, fontSize = 16.sp, color = Color.Black)
    }
}

@Composable
private fun SheetQuickActions(
    onAddTransaction: () -> Unit,
    onFilterTransactions: () -> Unit,
    onAddTask: () -> Unit,
    onDownloadTransactions: () -> Unit,
    onAddBudget: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "Quick options",
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        QuickActionRow(
            icon = Icons.Filled.Add,
            label = "Add transaction",
            onClick = onAddTransaction
        )
        QuickActionRow(
            icon = Icons.Outlined.FilterAlt,
            label = "Filter transactions",
            onClick = onFilterTransactions
        )
        QuickActionRow(
            icon = Icons.Filled.Add,
            label = "Add task",
            onClick = onAddTask
        )
        QuickActionRow(
            icon = Icons.Filled.Download,
            label = "Download transactions",
            onClick = onDownloadTransactions
        )
        QuickActionRow(
            icon = Icons.Rounded.Savings,
            label = "Add budget",
            onClick = onAddBudget
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionForm(
    onAddClick: (title: String, amount: Double, category: FinanceCategory, contact: String, notes: String, dateMillis: Long) -> Unit,
    onCancel: () -> Unit
) {
    var transactionTitle by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    val subCategories = listOf("Travel", "Food", "Grocery", "Movie", "College", "Home")
    var selectedSubCategory by remember { mutableStateOf(subCategories[0]) }
    var selectedCategory by remember { mutableStateOf(FinanceCategory.Expense) }
    var notes by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var dateMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    val focusRequester = remember { FocusRequester() }
    var showDatePicker by remember { mutableStateOf(false) }

    val categories = listOf(
        FinanceCategory.Expense,
        FinanceCategory.Income,
        FinanceCategory.Lend,
        FinanceCategory.Borrowed
    )

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(onClick = onCancel) {
                Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.Gray)
            }
        }



        // Amount Field
        TextField(
            value = amount,
            onValueChange = { if (it.count { char -> char == '.' } <= 1 && it.all { char -> char.isDigit() || char == '.' }) amount = it },
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester),
            singleLine = true,
            placeholder = { Text("0", fontSize = 48.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
            textStyle = LocalTextStyle.current.copy(
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            )
        )
        InputContainer {
            TextField(
                value = transactionTitle,
                onValueChange = { transactionTitle = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                singleLine = true,
                placeholder = { Text("Title", fontSize = 16.sp) },
                textStyle = TextStyle(fontSize = 16.sp),
                colors = minimalTextFieldColors()
            )
        }
        // Subcategory tags (travel, movie, …)
        var expanded by remember { mutableStateOf(false) }
        Box {

            InputContainer(modifier = Modifier.clickable { expanded = true }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedSubCategory,
                        color = colorResource(R.color.text_primary),
                        fontSize = 16.sp
                    )
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Gray)
                }
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(Color.White)
            ) {
                subCategories.forEach { subCat ->
                    DropdownMenuItem(
                        text = { Text(subCat) },
                        onClick = {
                            selectedSubCategory = subCat
                            expanded = false
                        }
                    )
                }
            }
        }


        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { category ->
                val isSelected = selectedCategory == category
                CategoryChip(
                    label = category.name,
                    isSelected = isSelected,
                    onClick = { selectedCategory = category },
                    modifier = Modifier.weight(1f)
                )
            }
        }


        InputContainer {
            TextField(
                value = notes,
                onValueChange = { notes = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Notes (optional)", fontSize = 14.sp) },
                textStyle = TextStyle(fontSize = 14.sp),
                colors = minimalTextFieldColors()
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {

            InputContainer(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePicker = true }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.DateRange, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(text = formatDate(dateMillis), fontSize = 14.sp)
                }
            }

            // Contact Field
            InputContainer(modifier = Modifier.weight(1f)) {
                TextField(
                    value = contact,
                    onValueChange = { contact = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("user", fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(20.dp)) },
                    colors = minimalTextFieldColors()
                )
            }
        }

        Button(
            onClick = {
                val amountVal = amount.toDoubleOrNull() ?: 0.0
                val finalTitle = transactionTitle.trim().ifBlank { selectedSubCategory }
                val mergedNotes = listOfNotNull(
                    selectedSubCategory.takeIf { it.isNotBlank() },
                    notes.trim().takeIf { it.isNotBlank() }
                ).joinToString(" · ")
                onAddClick(finalTitle, amountVal, selectedCategory, contact, mergedNotes, dateMillis)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.brand_blue))
        ) {
            Text("Add on!", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.height(10.dp))
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dateMillis = datePickerState.selectedDateMillis ?: dateMillis
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            },
            colors = whiteDatePickerColors()
        ) {
            DatePicker(state = datePickerState, colors = whiteDatePickerColors())
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterSheetContent(onClose: () -> Unit) {
    var dateMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    var selectedCategory by remember { mutableStateOf<FinanceCategory?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    val categories = listOf(
        FinanceCategory.Expense,
        FinanceCategory.Income,
        FinanceCategory.Lend,
        FinanceCategory.Borrowed
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Filter Transactions", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.Gray)
            }
        }

        // Date Picker Trigger
        InputContainer {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDatePicker = true }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.DateRange, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(text = "Select Date: ${formatDate(dateMillis)}", fontSize = 14.sp)
            }
        }

        // Category Selection
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "Category", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { category ->
                    val isSelected = selectedCategory == category
                    CategoryChip(
                        label = category.name,
                        isSelected = isSelected,
                        onClick = { selectedCategory = if (isSelected) null else category },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Show Data Button (Dummy for now)
        Button(
            onClick = { /* Logic for filtering will be added later */ onClose() },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.brand_blue))
        ) {
            Text("Show data", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dateMillis = datePickerState.selectedDateMillis ?: dateMillis
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            },
            colors = whiteDatePickerColors()
        ) {
            DatePicker(state = datePickerState, colors = whiteDatePickerColors())
        }
    }
}

@Composable
fun BottomFloatedBar(
    selectedTab: String,
    onTabSelected: (String) -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavItem(
            icon = Icons.Rounded.Home,
            label = "Home",
            isSelected = selectedTab == "home",
            onClick = { onTabSelected("home") }
        )
        NavItem(
            icon = Icons.Rounded.TaskAlt,
            label = "Todo",
            isSelected = selectedTab == "todo",
            onClick = { onTabSelected("todo") }
        )
        NavItem(
            icon = Icons.Outlined.History,
            label = "History",
            isSelected = selectedTab == "history",
            onClick = { onTabSelected("history") }
        )
        NavItem(
            icon = Icons.Outlined.Settings,
            label = "Settings",
            isSelected = false,
            onClick = onSettingsClick
        )
    }
}

@Composable
fun NavItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) colorResource(R.color.primary_blue) else Color.Black,
            modifier = Modifier.size(30.dp)
        )
    }
}

@Composable
fun ActivityTabScreen(modifier: Modifier = Modifier) {
    val rupee = stringResource(R.string.currency_symbol)
    var selectedFilter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Expense", "Income", "Lend", "Borrow")

    Column(
        modifier
            .fillMaxSize()
            .then(modifier)
            .background(colorResource(R.color.screen_background))
            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 0.dp)
    ) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = "Transaction List",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = colorResource(R.color.text_primary)
        )

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            filters.forEach { filter ->
                val isSelected = selectedFilter == filter
                Column(
                    modifier = Modifier.clickable { selectedFilter = filter },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = filter,
                        color = if (isSelected) colorResource(R.color.primary_blue) else colorResource(R.color.text_secondary),
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .height(2.dp)
                            .width(if (isSelected) 24.dp else 0.dp)
                            .background(colorResource(R.color.primary_blue), RoundedCornerShape(1.dp))
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        val list = when (selectedFilter) {
            "Expense" -> AppRepository.transactions.filter { it.category == FinanceCategory.Expense }
            "Income" -> AppRepository.transactions.filter { it.category == FinanceCategory.Income }
            "Lend" -> AppRepository.transactions.filter { it.category == FinanceCategory.Lend }
            "Borrow" -> AppRepository.transactions.filter { it.category == FinanceCategory.Borrowed }
            else -> AppRepository.transactions
        }

        if (list.isEmpty()) {
            EmptyStateTransactions()
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(list, key = { it.id }) { tx ->
                    SwipeToDeleteRow(tx = tx, rupee = rupee)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeToDeleteRow(
    tx: com.example.moneybud.data.Transaction,
    rupee: String
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = {
            if (it == SwipeToDismissBoxValue.EndToStart) {
                AppRepository.deleteTransaction(tx.id)
                true
            } else {
                false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            val color = if (dismissState.dismissDirection == SwipeToDismissBoxValue.EndToStart) {
                Color.Red.copy(alpha = 0.8f)
            } else {
                Color.Transparent
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(color),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Color.White,
                    modifier = Modifier.padding(end = 16.dp)
                )
            }
        },
        content = {
            TransactionRow(tx = tx, rupee = rupee)
        }
    )
}

@Composable
fun EmptyStateTransactions() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Description,
            contentDescription = null,
            tint = colorResource(R.color.text_secondary).copy(alpha = 0.3f),
            modifier = Modifier.size(60.dp)
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Tap + to add your first entry",
            color = colorResource(R.color.text_secondary),
            fontSize = 13.sp
        )
    }
}

@Composable
fun TransactionRow(
    tx: com.example.moneybud.data.Transaction,
    rupee: String,
    modifier: Modifier = Modifier
) {
    val isIncome = tx.category == com.example.moneybud.data.FinanceCategory.Income || tx.category == com.example.moneybud.data.FinanceCategory.Borrowed
    
    val icon = when (tx.category) {
        com.example.moneybud.data.FinanceCategory.Expense -> Icons.Outlined.KeyboardArrowUp
        com.example.moneybud.data.FinanceCategory.Income -> Icons.Outlined.KeyboardArrowDown
        com.example.moneybud.data.FinanceCategory.Lend -> Icons.Outlined.MoneyOffCsred
        com.example.moneybud.data.FinanceCategory.Borrowed -> Icons.Outlined.Handshake
        com.example.moneybud.data.FinanceCategory.ManualTask -> Icons.Default.TaskAlt
    }
    val iconBg = when (tx.category) {
        com.example.moneybud.data.FinanceCategory.Expense -> colorResource(R.color.expense_bg)
        com.example.moneybud.data.FinanceCategory.Income -> colorResource(R.color.income_bg)
        com.example.moneybud.data.FinanceCategory.Lend -> colorResource(R.color.lend_bg)
        com.example.moneybud.data.FinanceCategory.Borrowed -> colorResource(R.color.borrowed_bg)
        com.example.moneybud.data.FinanceCategory.ManualTask -> colorResource(R.color.income_bg)
    }
    val iconTint = when (tx.category) {
        com.example.moneybud.data.FinanceCategory.Expense -> colorResource(R.color.expense_icon)
        com.example.moneybud.data.FinanceCategory.Income -> colorResource(R.color.income_icon)
        com.example.moneybud.data.FinanceCategory.Lend -> colorResource(R.color.lend_icon)
        com.example.moneybud.data.FinanceCategory.Borrowed -> colorResource(R.color.borrowed_icon)
        com.example.moneybud.data.FinanceCategory.ManualTask -> colorResource(R.color.income_icon)
    }

    val arrowIcon = if (isIncome) Icons.Outlined.KeyboardArrowDown else Icons.Outlined.KeyboardArrowUp
    val arrowTint = if (isIncome) Color(0xFF4CAF50) else Color.Gray

    val amountColor = when (tx.category) {
        com.example.moneybud.data.FinanceCategory.Income -> Color(0xFF4CAF50)
        com.example.moneybud.data.FinanceCategory.Expense -> colorResource(R.color.text_primary)
        com.example.moneybud.data.FinanceCategory.Borrowed -> colorResource(R.color.primary_blue)
        com.example.moneybud.data.FinanceCategory.Lend -> colorResource(R.color.brand_orange)
        com.example.moneybud.data.FinanceCategory.ManualTask -> colorResource(R.color.text_primary)
    }
    val amountPrefix = when (tx.category) {
        com.example.moneybud.data.FinanceCategory.Income -> "+"
        com.example.moneybud.data.FinanceCategory.Expense -> "-"
        com.example.moneybud.data.FinanceCategory.Borrowed -> ""
        com.example.moneybud.data.FinanceCategory.Lend -> ""
        com.example.moneybud.data.FinanceCategory.ManualTask -> ""
    }

    val dateFormatted = remember(tx.dateMillis) {
        java.text.SimpleDateFormat("dd MMM", java.util.Locale.getDefault()).format(java.util.Date(tx.dateMillis))
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(iconBg, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon as ImageVector, contentDescription = null, tint = iconTint as Color, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = tx.title,
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp,
                            color = colorResource(R.color.text_primary)
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(imageVector = arrowIcon, contentDescription = null, tint = arrowTint, modifier = Modifier.size(14.dp))
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = dateFormatted,
                        fontSize = 13.sp,
                        color = colorResource(R.color.text_secondary)
                    )
                }
            }
            Text(
                text = "$amountPrefix$rupee${String.format(getDefault(), "%.2f", tx.amount)}",
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                color = amountColor
            )
        }
    }
}

@Composable
private fun TransactionListSection(
    rupee: String,
    modifier: Modifier = Modifier
) {
    val list = AppRepository.transactions
    Column(modifier = modifier) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(R.string.home_recent_transactions),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = colorResource(R.color.text_primary)
        )

        Spacer(Modifier.height(8.dp))
        if (list.isEmpty()) {
            EmptyStateTransactions()
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(list, key = { it.id }) { tx ->
                    SwipeToDeleteRow(tx = tx, rupee = rupee)
                }
            }
        }
    }
}

private fun formatCurrency(rupee: String, value: Double): String =
    "$rupee${String.format(Locale.getDefault(), "%.2f", value)}"

@Composable
fun FloatedPlusIconBottomRight(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.BottomEnd
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(56.dp)
                .background(colorResource(R.color.primary_blue), shape = CircleShape)
                .border(width = 1.dp, color = colorResource(R.color.white), shape = CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(R.string.home_add_transaction),
                tint = colorResource(R.color.white),
                modifier = Modifier.size(28.dp)
            )
        }
    }
}


@Composable
fun HeaderActionButton(
    contentDescription: String,
    imageVector: ImageVector? = null,
    painter: Painter? = null
) {
    IconButton(
        onClick = { },
        modifier = Modifier
            .size(40.dp)
            .background(
                color = colorResource(R.color.chip_bg),
                shape = CircleShape
            )
            .border(
                width = 1.dp,
                color = colorResource(R.color.border_light),
                shape = CircleShape
            )
    ) {
        when {
            imageVector != null -> {
                Icon(
                    imageVector = imageVector,
                    contentDescription = contentDescription,
                    modifier = Modifier.size(15.dp),
                    tint = colorResource(R.color.black)
                )
            }

            painter != null -> {
                Icon(
                    painter = painter,
                    contentDescription = contentDescription,
                    modifier = Modifier.size(20.dp),
                    tint = colorResource(R.color.black)
                )
            }
        }
    }
}
@Composable
fun AccountBalanceCard(
    walletName: String,
    balanceText: String,
    income: Double,
    expense: Double,
    lend: Double,
    borrow: Double,
    todayCount: Int
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = colorResource(R.color.border_light), shape = RoundedCornerShape(16.dp))
            .background(colorResource(R.color.surface_white), shape = RoundedCornerShape(16.dp))
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = walletName,
                    color = colorResource(R.color.brand_orange),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.home_total_balance),
                    color = colorResource(R.color.text_secondary),
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = balanceText,
                    color = colorResource(R.color.black),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            val donutData = remember(income, expense, lend, borrow) {
                listOf(
                    DonutSlice(borrow, Color(0xFFFFD600)), // Yellow (Borrow)
                    DonutSlice(lend, Color(0xFF007AFF)),   // Blue (Lend)
                    DonutSlice(expense, Color(0xFFC62828)), // Red (Expense)
                    DonutSlice(income, Color(0xFF2E7D32))   // Green (Income)
                )
            }

            DonutChart(
                slices = donutData,
                centerText = "TODAY",
                centerCount = todayCount.toString(),
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

data class DonutSlice(
    val value: Double,
    val color: Color
)

@Composable
fun DonutChart(
    slices: List<DonutSlice>,
    centerText: String,
    centerCount: String,
    modifier: Modifier = Modifier
) {
    val total = slices.sumOf { it.value }
    val animationProgress = remember { Animatable(0f) }

    LaunchedEffect(slices) {
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1000)
        )
    }

    Box(
        modifier = modifier.size(100.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 10.dp.toPx()

            if (total == 0.0) {
                // Zero state: full green ring
                drawArc(
                    color = Color(0xFF2E7D32), // Green
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            } else {
                var startAngle = -90f
                slices.forEach { slice ->
                    val sweepAngle = (slice.value / total).toFloat() * 360f * animationProgress.value
                    if (sweepAngle > 0f) {
                        drawArc(
                            color = slice.color,
                            startAngle = startAngle,
                            sweepAngle = sweepAngle,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                    startAngle += (slice.value / total).toFloat() * 360f
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerCount,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Text(
                text = centerText,
                fontSize = 10.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun FinanceGrid(rupee: String) {
    val expense = AppRepository.sumFor(FinanceCategory.Expense)
    val income = AppRepository.sumFor(FinanceCategory.Income)
    val lend = AppRepository.sumFor(FinanceCategory.Lend)
    val borrowed = AppRepository.sumFor(FinanceCategory.Borrowed)

    val financeList = listOf(
        FinanceItem(
            stringResource(R.string.home_finance_expense),
            formatCurrency(rupee, expense),
            Icons.Outlined.KeyboardArrowUp,
            colorResource(R.color.expense_icon),
            colorResource(R.color.expense_bg)
        ),
        FinanceItem(
            stringResource(R.string.home_finance_income),
            formatCurrency(rupee, income),
            Icons.Outlined.KeyboardArrowDown,
            colorResource(R.color.income_icon),
            colorResource(R.color.income_bg)
        ),
        FinanceItem(
            stringResource(R.string.home_finance_lend),
            formatCurrency(rupee, lend),
            Icons.Outlined.MoneyOffCsred,
            colorResource(R.color.lend_icon),
            colorResource(R.color.lend_bg)
        ),
        FinanceItem(
            stringResource(R.string.home_finance_borrowed),
            formatCurrency(rupee, borrowed),
            Icons.Outlined.Handshake,
            colorResource(R.color.borrowed_icon),
            colorResource(R.color.borrowed_bg)
        )
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.height(230.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        userScrollEnabled = false
    ) {
        items(financeList) { item ->
            FinanceCard(
                title = item.title,
                amount = item.amount,
                icon = item.icon,
                iconBgColor = item.iconBg,
                iconTint = item.iconTint
            )
        }
    }
}

@Composable
fun FinanceCard(
    title: String,
    amount: String,
    icon: ImageVector,
    iconBgColor: Color,
    iconTint: Color
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(0.dp),
        border = BorderStroke(1.dp, colorResource(R.color.border_light)),
        colors = CardDefaults.cardColors(containerColor = colorResource(R.color.surface_white)),
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    color = colorResource(R.color.text_secondary)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = amount,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(R.color.text_primary)
                )
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(iconBgColor, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = iconTint)
            }
        }
    }
}

@Composable
private fun HomeHeaderAvatar(modifier: Modifier = Modifier) {
    val profile = AppRepository.profile
    val model: Any = when {
        !profile.avatarGalleryUri.isNullOrBlank() -> Uri.parse(profile.avatarGalleryUri)
        else -> profile.avatarPresetResId
    }
    AsyncImage(
        model = model,
        contentDescription = stringResource(R.string.content_desc_profile_avatar),
        modifier = modifier
            .clip(CircleShape)
            .border(1.dp, colorResource(R.color.border_light), CircleShape),
        contentScale = ContentScale.Crop
    )
}

@Composable
fun TopBar(userName: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            HomeHeaderAvatar(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = userName,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colorResource(R.color.text_primary)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionBottomSheetContent(rupee: String, onDismiss: () -> Unit) {
    var amount by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val categories = listOf(
        stringResource(R.string.category_expense) to FinanceCategory.Expense,
        stringResource(R.string.category_income) to FinanceCategory.Income,
        stringResource(R.string.category_lend) to FinanceCategory.Lend,
        stringResource(R.string.category_borrowed) to FinanceCategory.Borrowed
    )
    var selectedCategory by remember { mutableStateOf(categories[0]) }
    
    var optionalCategoryExpanded by remember { mutableStateOf(false) }
    var selectedOptionalCategory by remember { mutableStateOf("Category (Optional)") }
    val optionalCategories = listOf("Food", "Travel", "Movie", "Other")
    
    var selectedDateMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    val dateText = remember(selectedDateMillis) {
        SimpleDateFormat.getDateInstance(SimpleDateFormat.MEDIUM, Locale.getDefault())
            .format(Date(selectedDateMillis))
    }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDateMillis)

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { selectedDateMillis = it }
                        showDatePicker = false
                    }
                ) {
                    Text(stringResource(android.R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(android.R.string.cancel))
                }
            },
            colors = whiteDatePickerColors()
        ) {
            DatePicker(state = datePickerState, colors = whiteDatePickerColors())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp)
            .imePadding()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .padding(vertical = 12.dp)
                .size(width = 40.dp, height = 4.dp)
                .background(Color.LightGray.copy(0.5f), CircleShape)
        )

        // 1. AMOUNT SECTION (Focal Point)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 16.dp)
        ) {
            Text(
                text = stringResource(R.string.transaction_field_amount).uppercase(),
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = colorResource(R.color.text_secondary).copy(0.7f)
                )
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = rupee,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorResource(R.color.primary_blue)
                )
                BasicTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    textStyle = TextStyle(
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(R.color.primary_blue)
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    cursorBrush = SolidColor(colorResource(R.color.primary_blue)),
                    modifier = Modifier.width(IntrinsicSize.Min).padding(start = 4.dp)
                )
            }
        }

        // 2. MAIN INPUTS
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

            // Title Field
            ModernInputField(
                value = title,
                onValueChange = { title = it },
                label = stringResource(R.string.transaction_field_title),
                icon = Icons.Default.Edit // Use relevant icons
            )

            // Row for Category and Date (Saves space, looks balanced)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    CategorySelector(
                        selected = selectedCategory.first,
                        onClick = { expanded = true } // This triggers the menu
                    )

                    // The actual Menu that shows up
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.fillMaxWidth(0.45f) // Adjust width to match the selector
                    ) {
                        categories.forEach { categoryPair ->
                            DropdownMenuItem(
                                text = { Text(categoryPair.first) },
                                onClick = {
                                    selectedCategory = categoryPair // Updates the state
                                    expanded = false               // Closes the menu
                                }
                            )
                        }
                    }
                }
                Box(modifier = Modifier.weight(1f)) {
                    DateSelector(
                        dateText = dateText,
                        onClick = { showDatePicker = true }
                    )
                }
            }

            // Contact Field
            ModernInputField(
                value = contact,
                onValueChange = { contact = it },
                label = stringResource(R.string.transaction_field_contact),
                icon = Icons.Default.Person
            )

            // Optional Category Field
            Box(modifier = Modifier.fillMaxWidth()) {
                CategorySelector(
                    selected = selectedOptionalCategory,
                    onClick = { optionalCategoryExpanded = true },
                    icon = Icons.Outlined.List
                )
                DropdownMenu(
                    expanded = optionalCategoryExpanded,
                    onDismissRequest = { optionalCategoryExpanded = false },
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    optionalCategories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = {
                                selectedOptionalCategory = cat
                                optionalCategoryExpanded = false
                            }
                        )
                    }
                }
            }

            // Notes Field (Subtle)
            TextField(
                value = notes,
                onValueChange = { notes = it },
                placeholder = { Text(stringResource(R.string.transaction_field_notes)) },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = colorResource(R.color.primary_blue)
                ),
                maxLines = 2
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // 3. ACTION BUTTONS
        Button(
            onClick = {
                val amt = amount.toDoubleOrNull() ?: 0.0
                if (title.isNotBlank() && amt > 0) {
                    AppRepository.addTransaction(
                        title = title,
                        amount = amt,
                        category = selectedCategory.second,
                        contact = contact,
                        notes = notes,
                        dateMillis = selectedDateMillis
                    )
                    onDismiss()
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
            colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.primary_blue))
        ) {
            Text(stringResource(R.string.transaction_add), fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ModernInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 12.sp) },
        leadingIcon = { Icon(icon, null, modifier = Modifier.size(20.dp)) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        singleLine = true,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color(0xFFF5F7F9),
            unfocusedContainerColor = Color(0xFFF5F7F9),
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent
        )
    )
}

@Composable
fun DateSelector(dateText: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = colorResource(R.color.field_bg_light),
        modifier = Modifier.height(56.dp).fillMaxWidth()

    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = colorResource(R.color.text_secondary)
            )
            Spacer(Modifier.width(8.dp))
            Text(dateText, fontSize = 14.sp)
        }
    }
}
@Composable
fun CategorySelector(
    selected: String,
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Default.Edit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF5F7F9), // Use FieldBgColor here
        modifier = Modifier.height(56.dp).fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = colorResource(R.color.text_secondary)
            )
            Spacer(Modifier.width(8.dp))
            Text(selected, fontSize = 14.sp, maxLines = 1)
        }
    }
}


@Composable
fun TaskScreen(
    rupee: String
) {
    val transactions = AppRepository.transactions
    val pendingLend = transactions.filter { it.category == FinanceCategory.Lend }
    val pendingBorrow = transactions.filter { it.category == FinanceCategory.Borrowed }
    val manualTasks = transactions.filter { it.category == FinanceCategory.ManualTask }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp)
    ) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = "Tasks",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = colorResource(R.color.text_primary)
        )

        Spacer(Modifier.height(24.dp))

        if (manualTasks.isEmpty() && pendingLend.isEmpty() && pendingBorrow.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(text = "No pending tasks", color = Color.Gray, fontSize = 16.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (manualTasks.isNotEmpty()) {
                    item {
                        Text(
                            text = "My Tasks",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorResource(R.color.text_secondary)
                        )
                    }
                    items(manualTasks) { task ->
                        TaskItem(
                            message = task.title,
                            subtext = "Personal Task • ${formatDate(task.dateMillis)}",
                            actionIcon = Icons.Rounded.TaskAlt,
                            actionColor = Color(0xFFB6B4B4),
                            onSettle = {
                                AppRepository.deleteTransaction(task.id)
                            }
                        )
                    }
                }
                if (pendingLend.isNotEmpty()) {
                    item {
                        Text(
                            text = "To Collect",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    items(pendingLend) { tx ->
                        TaskItem(
                            message = "Collect ${formatCurrency(rupee, tx.amount)} from ${tx.contact}",
                            subtext = "Lent on ${formatDate(tx.dateMillis)}",
                            actionIcon = Icons.Rounded.TaskAlt,
                            actionColor = Color(0xFFB6B4B4),
                            onSettle = {
                                scope.launch {
                                    // Settling a 'Lend' means you collected money -> Income
                                    AppRepository.addTransaction(
                                        title = "Collected: ${tx.title}",
                                        amount = tx.amount,
                                        category = FinanceCategory.Income,
                                        contact = tx.contact,
                                        notes = "Settled from task: ${tx.notes}",
                                        dateMillis = System.currentTimeMillis()
                                    )
                                    AppRepository.deleteTransaction(tx.id)
                                }
                            }
                        )
                    }
                }

                if (pendingBorrow.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "To Pay",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    items(pendingBorrow) { tx ->
                        TaskItem(
                            message = "Pay ${formatCurrency(rupee, tx.amount)} to ${tx.contact}",
                            subtext = "Borrowed on ${formatDate(tx.dateMillis)}",
                            actionIcon = Icons.Rounded.TaskAlt,
                            actionColor = Color(0xFFB6B4B4),
                            onSettle = {
                                scope.launch {
                                    // Settling a 'Borrow' means you paid it back -> Expense
                                    AppRepository.addTransaction(
                                        title = "Paid back: ${tx.title}",
                                        amount = tx.amount,
                                        category = FinanceCategory.Expense,
                                        contact = tx.contact,
                                        notes = "Settled from task: ${tx.notes}",
                                        dateMillis = System.currentTimeMillis()
                                    )
                                    AppRepository.deleteTransaction(tx.id)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TaskItem(
    message: String,
    subtext: String,
    actionIcon: ImageVector,
    actionColor: Color,
    onSettle: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(0.dp),
        border = BorderStroke(0.3.dp, Color(0x11000000))
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = message,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorResource(R.color.text_primary)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtext,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            IconButton(onClick = onSettle) {
                Icon(
                    imageVector = actionIcon,
                    contentDescription = "Settle",
                    tint = actionColor,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen(onSettingsClick = {})
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskSheetContent(
    onAdd: (title: String, dateMillis: Long, userDetails: String) -> Unit,
    onCancel: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var userDetails by remember { mutableStateOf("") }
    var dateMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .navigationBarsPadding()
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Create New Task",
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = colorResource(R.color.text_primary)
        )

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Task Title") },
            placeholder = { Text("e.g. Buy groceries") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colorResource(R.color.primary_blue),
                focusedLabelColor = colorResource(R.color.primary_blue)
            )
        )

        InputContainer {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDatePicker = true }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.DateRange, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(text = formatDate(dateMillis), fontSize = 14.sp, color = colorResource(R.color.text_primary))
            }
        }

        OutlinedTextField(
            value = userDetails,
            onValueChange = { userDetails = it },
            label = { Text("User details (optional)") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = false,
            minLines = 3, // better UX for multiline
            keyboardOptions = KeyboardOptions.Default.copy(
                imeAction = ImeAction.Default // or ImeAction.None
            ),
            keyboardActions = KeyboardActions(
                onAny = { } // prevents "Done" action override
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colorResource(R.color.primary_blue),
                focusedLabelColor = colorResource(R.color.primary_blue)
            )
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f).height(56.dp)
            ) {
                Text("Cancel", color = Color.Gray)
            }
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onAdd(title.trim(), dateMillis, userDetails.trim())
                    }
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.weight(1f).height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(R.color.primary_blue)
                )
            ) {
                Text("Add Task", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dateMillis = datePickerState.selectedDateMillis ?: dateMillis
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            },
            colors = whiteDatePickerColors()
        ) {
            DatePicker(state = datePickerState, colors = whiteDatePickerColors())
        }
    }
}
