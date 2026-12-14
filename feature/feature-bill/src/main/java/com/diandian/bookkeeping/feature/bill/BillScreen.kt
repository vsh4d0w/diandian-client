package com.diandian.bookkeeping.feature.bill

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diandian.bookkeeping.core.common.DateUtils
import com.diandian.bookkeeping.core.model.Account
import com.diandian.bookkeeping.core.model.BillType
import com.diandian.bookkeeping.core.model.Category
import com.diandian.bookkeeping.core.model.Label
import com.diandian.bookkeeping.core.ui.component.CategoryEditorDialog
import com.diandian.bookkeeping.core.ui.component.ResponsivePageContainer
import com.diandian.bookkeeping.core.ui.component.SecondaryPageScaffold
import com.diandian.bookkeeping.core.ui.theme.appAccentOutline
import com.diandian.bookkeeping.core.ui.theme.appTintedSurface
import com.diandian.bookkeeping.core.ui.theme.categoryAccentColor
import com.diandian.bookkeeping.feature.bill.component.AccountSelector
import com.diandian.bookkeeping.feature.bill.component.EntityPickerDialog
import com.diandian.bookkeeping.feature.bill.component.CategoryGrid
import com.diandian.bookkeeping.feature.bill.component.LabelSelector
import com.diandian.bookkeeping.feature.bill.component.NumericKeyboard
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BillScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BillViewModel = hiltViewModel(),
) {
    val billType by viewModel.billType.collectAsStateWithLifecycle()
    val amountInput by viewModel.amountInput.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsStateWithLifecycle()
    val showAddCategoryDialog by viewModel.showAddCategoryDialog.collectAsStateWithLifecycle()
    val addCategoryParentId by viewModel.addCategoryParentId.collectAsStateWithLifecycle()
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val selectedAccountId by viewModel.selectedAccountId.collectAsStateWithLifecycle()
    val targetAccountId by viewModel.targetAccountId.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val note by viewModel.note.collectAsStateWithLifecycle()
    val excludeFromIncomeExpense by viewModel.excludeFromIncomeExpense.collectAsStateWithLifecycle()
    val saveComplete by viewModel.saveComplete.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val allLabels by viewModel.allLabels.collectAsStateWithLifecycle()
    val selectedLabelIds by viewModel.selectedLabelIds.collectAsStateWithLifecycle()
    val selectedEntityName by viewModel.selectedEntityName.collectAsStateWithLifecycle()
    val mealType by viewModel.mealType.collectAsStateWithLifecycle()
    val partySize by viewModel.partySize.collectAsStateWithLifecycle()
    val entitySearchResults by viewModel.entitySearchResults.collectAsStateWithLifecycle()
    val isSearchingEntity by viewModel.isSearchingEntity.collectAsStateWithLifecycle()

    val isTransfer = billType == BillType.TRANSFER
    val selectedAccount = remember(accounts, selectedAccountId) {
        accounts.firstOrNull { it.id == selectedAccountId }
    }
    val targetAccount = remember(accounts, targetAccountId) {
        accounts.firstOrNull { it.id == targetAccountId }
    }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(saveComplete) {
        if (saveComplete) {
            onNavigateBack()
        }
    }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val isImeVisible = WindowInsets.isImeVisible
    if (!isImeVisible) {
        LaunchedEffect(Unit) {
            focusManager.clearFocus(force = true)
        }
    }
    LaunchedEffect(Unit) {
        viewModel.errorMessage.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showPrimaryAccountPicker by remember { mutableStateOf(false) }
    var showEntityPicker by remember { mutableStateOf(false) }
    var isNoteFieldFocused by remember { mutableStateOf(false) }
    val contentBottomPadding by animateDpAsState(
        targetValue = if (isNoteFieldFocused) {
            BillBottomBarCollapsedContentPadding
        } else {
            BillBottomBarExpandedContentPadding
        },
        label = "billContentBottomPadding",
    )
    val bottomBarInsetsModifier = if (isImeVisible) {
        Modifier
    } else {
        Modifier.navigationBarsPadding()
    }

    SecondaryPageScaffold(
        title = if (viewModel.isEditMode) "编辑账单" else "记一笔",
        onNavigateBack = onNavigateBack,
        showTitle = false,
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            ResponsivePageContainer(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                maxContentWidth = 760.dp,
                topPadding = 12.dp,
                bottomPadding = contentBottomPadding,
            ) {
                BillTypeTabs(
                    billType = billType,
                    onTypeChanged = viewModel::onBillTypeChanged,
                )

                if (isTransfer) {
                    BillTransferStage(
                        accounts = accounts,
                        selectedAccountId = selectedAccountId,
                        targetAccountId = targetAccountId,
                        onAccountSelected = viewModel::onAccountSelected,
                        onTargetAccountSelected = viewModel::onTargetAccountSelected,
                    )
                } else {
                    BillCategoryStage(
                        billType = billType,
                        categories = categories,
                        selectedCategoryId = selectedCategoryId,
                        onCategorySelected = viewModel::onCategorySelected,
                        onAddPrimaryCategory = { viewModel.showAddCategoryDialog() },
                        onAddSecondaryCategory = viewModel::showAddCategoryDialog,
                    )
                }
            }

            BillBottomBar(
                billType = billType,
                amountInput = amountInput,
                note = note,
                entityName = selectedEntityName,
                mealType = mealType,
                partySize = partySize,
                onEntityClick = {
                    keyboardController?.hide()
                    focusManager.clearFocus(force = true)
                    showEntityPicker = true
                },
                onEntityClear = viewModel::clearEntity,
                selectedDate = selectedDate,
                selectedAccount = selectedAccount,
                targetAccount = targetAccount,
                allLabels = allLabels,
                selectedLabelIds = selectedLabelIds,
                onLabelToggled = viewModel::onLabelToggled,
                onNewLabel = viewModel::onNewLabelCreated,
                onNoteChanged = viewModel::onNoteChanged,
                isNoteFieldFocused = isNoteFieldFocused,
                onNoteFocusChanged = { focused -> isNoteFieldFocused = focused },
                onDateClick = {
                    keyboardController?.hide()
                    focusManager.clearFocus(force = true)
                    showDatePicker = true
                },
                onTimeClick = {
                    keyboardController?.hide()
                    focusManager.clearFocus(force = true)
                    showTimePicker = true
                },
                onPrimaryAccountClick = if (isTransfer) null else {
                    {
                        keyboardController?.hide()
                        focusManager.clearFocus(force = true)
                        showPrimaryAccountPicker = true
                    }
                },
                excludeFromIncomeExpense = excludeFromIncomeExpense,
                onExcludeFromIncomeExpenseChanged = viewModel::onExcludeFromIncomeExpenseChanged,
                onDigitClick = viewModel::onAmountInput,
                onBackspaceClick = viewModel::onAmountBackspace,
                onConfirmClick = {
                    keyboardController?.hide()
                    focusManager.clearFocus(force = true)
                    viewModel.saveBill()
                },
                confirmEnabled = !isSaving && !saveComplete,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .then(bottomBarInsetsModifier),
            )
        }
    }

    if (showDatePicker) {
        AdaptiveDatePickerDialog(
            initialDateMillis = selectedDate,
            onDismissRequest = { showDatePicker = false },
            onConfirm = viewModel::onDateSelected,
        )
    }

    if (showTimePicker) {
        MinuteTimePickerDialog(
            initialTimeMillis = selectedDate,
            onDismissRequest = { showTimePicker = false },
            onConfirm = viewModel::onTimeSelected,
        )
    }

    if (showPrimaryAccountPicker) {
        AccountPickerDialog(
            title = primaryAccountTitle(billType),
            accounts = accounts,
            selectedAccountId = selectedAccountId,
            accentColor = billTypeAccentColor(billType),
            onAccountSelected = viewModel::onAccountSelected,
            onDismiss = { showPrimaryAccountPicker = false },
        )
    }

    if (showEntityPicker) {
        EntityPickerDialog(
            entities = entitySearchResults,
            isSearching = isSearchingEntity,
            selectedName = selectedEntityName,
            mealType = mealType,
            partySize = partySize,
            onSearch = viewModel::searchEntities,
            onSelect = viewModel::selectEntity,
            onMealTypeChanged = viewModel::onMealTypeChanged,
            onPartySizeChanged = viewModel::onPartySizeChanged,
            onDismiss = { showEntityPicker = false },
        )
    }

    if (showAddCategoryDialog && !isTransfer) {
        CategoryEditorDialog(
            title = if (addCategoryParentId == Category.ROOT_PARENT_ID) "新增一级分类" else "新增二级分类",
            parentCategories = categories.filter { it.isPrimary },
            initialParentId = addCategoryParentId,
            accentColor = categoryAccentColor(billType),
            onConfirm = viewModel::addCategory,
            onDismiss = viewModel::dismissAddCategoryDialog,
        )
    }
}

@Composable
private fun BillTypeTabs(
    billType: BillType,
    onTypeChanged: (BillType) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(28.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BillTypeTabItem(
            label = "支出",
            selected = billType == BillType.EXPENSE,
            accentColor = billTypeAccentColor(BillType.EXPENSE),
            onClick = { onTypeChanged(BillType.EXPENSE) },
        )
        BillTypeTabItem(
            label = "收入",
            selected = billType == BillType.INCOME,
            accentColor = billTypeAccentColor(BillType.INCOME),
            onClick = { onTypeChanged(BillType.INCOME) },
        )
        BillTypeTabItem(
            label = "转账",
            selected = billType == BillType.TRANSFER,
            accentColor = billTypeAccentColor(BillType.TRANSFER),
            onClick = { onTypeChanged(BillType.TRANSFER) },
        )
        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun BillTypeTabItem(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Tab,
            )
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Box(
            modifier = Modifier
                .width(26.dp)
                .height(3.dp)
                .background(
                    color = if (selected) accentColor else Color.Transparent,
                    shape = RoundedCornerShape(999.dp),
                ),
        )
    }
}

@Composable
private fun BillCategoryStage(
    billType: BillType,
    categories: List<Category>,
    selectedCategoryId: Long,
    onCategorySelected: (Long) -> Unit,
    onAddPrimaryCategory: () -> Unit,
    onAddSecondaryCategory: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accentColor = billTypeAccentColor(billType)
    val cardColor = appTintedSurface(
        tint = accentColor,
        lightAlpha = 0.06f,
        darkAlpha = 0.06f,
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        border = BorderStroke(1.dp, appAccentOutline(accent = accentColor, lightAlpha = 0.12f, darkAlpha = 0.12f)),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
    Column(
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "选择分类",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                SelectionBadge(
                    text = categorySelectionLabel(categories, selectedCategoryId),
                    accentColor = accentColor,
                )
            }

            CategoryGrid(
                categories = categories,
                billType = billType,
                selectedCategoryId = selectedCategoryId,
                onCategorySelected = onCategorySelected,
                onAddPrimaryCategory = onAddPrimaryCategory,
                onAddSecondaryCategory = onAddSecondaryCategory,
                accentColor = accentColor,
            )
        }
    }
}

@Composable
private fun BillTransferStage(
    accounts: List<Account>,
    selectedAccountId: Long,
    targetAccountId: Long,
    onAccountSelected: (Long) -> Unit,
    onTargetAccountSelected: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accentColor = billTypeAccentColor(BillType.TRANSFER)
    val cardColor = appTintedSurface(
        tint = accentColor,
        lightAlpha = 0.06f,
        darkAlpha = 0.06f,
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        border = BorderStroke(1.dp, appAccentOutline(accent = accentColor, lightAlpha = 0.12f, darkAlpha = 0.12f)),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            if (accounts.isEmpty()) {
                EmptyHint(message = "无账户，请先新建账户")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    TransferSelectorBlock(
                        title = "转出账户",
                        accounts = accounts,
                        selectedAccountId = selectedAccountId,
                        onAccountSelected = onAccountSelected,
                        accentColor = accentColor,
                    )
                    TransferSelectorBlock(
                        title = "转入账户",
                        accounts = accounts.filter { it.id != selectedAccountId },
                        selectedAccountId = targetAccountId,
                        onAccountSelected = onTargetAccountSelected,
                        accentColor = accentColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun TransferSelectorBlock(
    title: String,
    accounts: List<Account>,
    selectedAccountId: Long,
    onAccountSelected: (Long) -> Unit,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (accounts.isEmpty()) {
            EmptyHint(message = "没有可选账户")
        } else {
            AccountSelector(
                accounts = accounts,
                selectedAccountId = selectedAccountId,
                onAccountSelected = onAccountSelected,
                accentColor = accentColor,
                compact = true,
            )
        }
    }
}

@Composable
private fun BillBottomBar(
    billType: BillType,
    amountInput: String,
    note: String,
    entityName: String?,
    mealType: Int?,
    partySize: Int?,
    onEntityClick: () -> Unit,
    onEntityClear: () -> Unit,
    selectedDate: Long,
    selectedAccount: Account?,
    targetAccount: Account?,
    allLabels: List<Label>,
    selectedLabelIds: Set<Long>,
    onLabelToggled: (Long) -> Unit,
    onNewLabel: (String) -> Unit,
    isNoteFieldFocused: Boolean,
    onNoteChanged: (String) -> Unit,
    onNoteFocusChanged: (Boolean) -> Unit,
    onDateClick: () -> Unit,
    onTimeClick: () -> Unit,
    onPrimaryAccountClick: (() -> Unit)?,
    excludeFromIncomeExpense: Boolean,
    onExcludeFromIncomeExpenseChanged: (Boolean) -> Unit,
    onDigitClick: (String) -> Unit,
    onBackspaceClick: () -> Unit,
    onConfirmClick: () -> Unit,
    confirmEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val accentColor = billTypeAccentColor(billType)
    val cardColor = appTintedSurface(
        tint = accentColor,
        lightAlpha = 0.05f,
        darkAlpha = 0.05f,
    )
    val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        border = BorderStroke(1.dp, appAccentOutline(accent = accentColor, lightAlpha = 0.12f, darkAlpha = 0.12f)),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
        ) {
            // Label row
            if (allLabels.isNotEmpty() || selectedLabelIds.isNotEmpty()) {
                LabelSelector(
                    labels = allLabels,
                    selectedLabelIds = selectedLabelIds,
                    onLabelToggled = onLabelToggled,
                    onNewLabel = onNewLabel,
                    accentColor = accentColor,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                )
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(dividerColor),
                )
            }

            // Entity row (M2-03)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .clickable(onClick = onEntityClick),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.Place,
                    contentDescription = "关联商家",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(vertical = 10.dp)
                        .size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = entityName ?: "关联商家（可选）",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (entityName == null) {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    modifier = Modifier.weight(1f),
                )
                if (entityName != null) {
                    Text(
                        text = listOfNotNull(
                            mealType?.let { com.diandian.bookkeeping.core.model.MealType.label(it) },
                            partySize?.let { "${it}人" },
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = accentColor,
                    )
                    TextButton(onClick = onEntityClear) { Text("清除") }
                }
            }
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(dividerColor),
            )

            // Note + Amount inline row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 0.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "备注",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(vertical = 10.dp)
                        .size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                BasicTextField(
                    value = note,
                    onValueChange = onNoteChanged,
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 10.dp)
                        .onFocusChanged { focusState ->
                            onNoteFocusChanged(focusState.isFocused)
                        },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    cursorBrush = SolidColor(accentColor),
                    decorationBox = { innerTextField ->
                        if (note.isEmpty()) {
                            Text(
                                text = "添加备注",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            )
                        }
                        innerTextField()
                    },
                )
                Text(
                    text = amountInput.ifEmpty { "0.00" },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                    ),
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(vertical = 10.dp),
                )
            }

            if (isNoteFieldFocused) {
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .imePadding(),
                )
            }

            if (!isNoteFieldFocused) {
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(dividerColor),
                )

                // Meta action row: date | time | account
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 0.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CompactMetaItem(
                        icon = Icons.Filled.DateRange,
                        text = billEditorDateText(selectedDate),
                        onClick = onDateClick,
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    CompactMetaItem(
                        icon = Icons.Filled.Schedule,
                        text = billEditorTimeText(selectedDate),
                        onClick = onTimeClick,
                    )
                    if (onPrimaryAccountClick != null) {
                        Spacer(modifier = Modifier.width(12.dp))
                        CompactMetaItem(
                            icon = Icons.Filled.Wallet,
                            text = selectedAccount?.name ?: primaryAccountTitle(billType),
                            onClick = onPrimaryAccountClick,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        CompactCheckboxMetaItem(
                            text = "不计入收支",
                            checked = excludeFromIncomeExpense,
                            accentColor = accentColor,
                            onCheckedChange = onExcludeFromIncomeExpenseChanged,
                        )
                    }
                    if (billType == BillType.TRANSFER && targetAccount != null) {
                        Spacer(modifier = Modifier.width(12.dp))
                        CompactMetaItem(
                            icon = Icons.Filled.Wallet,
                            text = "→ ${targetAccount.name}",
                            onClick = null,
                        )
                    }
                }

                // Numeric keyboard
                NumericKeyboard(
                    onDigitClick = onDigitClick,
                    onBackspaceClick = onBackspaceClick,
                    onConfirmClick = onConfirmClick,
                    confirmEnabled = confirmEnabled,
                    accentColor = accentColor,
                    compactMode = true,
                )
            }
        }
    }
}

@Composable
private fun CompactCheckboxMetaItem(
    text: String,
    checked: Boolean,
    accentColor: Color,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Checkbox) { onCheckedChange(!checked) }
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = null,
            colors = CheckboxDefaults.colors(
                checkedColor = accentColor,
            ),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun CompactMetaItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val clickMod = if (onClick != null) {
        Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onClick)
    } else {
        Modifier
    }
    Row(
        modifier = modifier
            .then(clickMod)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}


@Composable
private fun SelectionBadge(
    text: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        colors = CardDefaults.cardColors(
            containerColor = accentColor.copy(alpha = 0.12f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium,
            color = accentColor,
        )
    }
}

private fun primaryAccountTitle(billType: BillType): String = when (billType) {
    BillType.EXPENSE -> "付款账户"
    BillType.INCOME -> "入账账户"
    BillType.TRANSFER -> "转出账户"
}

@Composable
private fun billTypeAccentColor(billType: BillType): Color = categoryAccentColor(billType)

private fun categorySelectionLabel(
    categories: List<Category>,
    selectedCategoryId: Long,
): String {
    if (selectedCategoryId == Category.NO_CATEGORY_ID) return "当前：无类别"

    val categoryMap = categories.associateBy { it.id }
    val selectedCategory = categoryMap[selectedCategoryId] ?: return "先选分类"

    return if (selectedCategory.isSecondary) {
        val parentName = categoryMap[selectedCategory.parentId]?.name
        "当前：${parentName ?: "大类"}/${selectedCategory.name}"
    } else {
        "当前：${selectedCategory.name}"
    }
}

private fun billEditorDateText(timestamp: Long): String {
    val date = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate()
    return "${date.year}/${date.monthValue}/${date.dayOfMonth}"
}

private fun billEditorTimeText(timestamp: Long): String =
    "${DateUtils.getHour(timestamp).toString().padStart(2, '0')}:${DateUtils.getMinute(timestamp).toString().padStart(2, '0')}"

private val BillBottomBarExpandedContentPadding = 320.dp
private val BillBottomBarCollapsedContentPadding = 120.dp
@Composable
private fun MinuteTimePickerDialog(
    initialTimeMillis: Long,
    onDismissRequest: () -> Unit,
    onConfirm: (Int, Int) -> Unit,
) {
    val context = LocalContext.current
    val initialHour = DateUtils.getHour(initialTimeMillis)
    val initialMinute = DateUtils.getMinute(initialTimeMillis)

    DisposableEffect(context) {
        val dialog = TimePickerDialog(
            context,
            { _, hourOfDay, minute ->
                onConfirm(hourOfDay, minute)
            },
            initialHour,
            initialMinute,
            true,
        ).apply {
            setTitle("编辑时间")
            setOnDismissListener { onDismissRequest() }
            show()
        }

        onDispose {
            dialog.setOnDismissListener(null)
            dialog.dismiss()
        }
    }
}

@Composable
private fun AdaptiveDatePickerDialog(
    initialDateMillis: Long,
    onDismissRequest: () -> Unit,
    onConfirm: (Long) -> Unit,
) {
    val context = LocalContext.current
    val initialDate = Instant.ofEpochMilli(initialDateMillis)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()

    DisposableEffect(context) {
        val dialog = DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val selectedDateMillis = LocalDate.of(year, month + 1, dayOfMonth)
                    .atStartOfDay(ZoneId.of("UTC"))
                    .toInstant()
                    .toEpochMilli()
                onConfirm(selectedDateMillis)
            },
            initialDate.year,
            initialDate.monthValue - 1,
            initialDate.dayOfMonth,
        ).apply {
            setTitle("编辑日期")
            setOnDismissListener { onDismissRequest() }
            show()
        }

        onDispose {
            dialog.setOnDismissListener(null)
            dialog.dismiss()
        }
    }
}

@Composable
private fun EmptyHint(
    message: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

@Composable
private fun AccountPickerDialog(
    title: String,
    accounts: List<Account>,
    selectedAccountId: Long,
    accentColor: Color,
    onAccountSelected: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (accounts.isEmpty()) {
                    EmptyHint(message = "暂无账户，请先在账户管理中新增账户。")
                } else {
                    Text(
                        text = "点击下方账户即可切换",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    AccountSelector(
                        accounts = accounts,
                        selectedAccountId = selectedAccountId,
                        onAccountSelected = {
                            onAccountSelected(it)
                            onDismiss()
                        },
                        accentColor = accentColor,
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (accounts.isEmpty()) "知道了" else "关闭")
            }
        },
    )
}
