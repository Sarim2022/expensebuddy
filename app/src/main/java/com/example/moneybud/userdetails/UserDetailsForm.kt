package com.example.moneybud.userdetails

import android.app.Activity
import android.content.Intent
import android.net.Uri
import com.example.moneybud.R
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserDetailsForm(
    viewModel: UserDetailsViewModel = viewModel(),
    onComplete: () -> Unit
) {
    val view = LocalView.current
    val focusManager = LocalFocusManager.current

    DisposableEffect(Unit) {
        val activity = view.context as? Activity
        if (activity != null && !view.isInEditMode) {
            val window = activity.window
            val prevBar = window.statusBarColor
            // Opaque brand blue: transparent bar showed window background (white) while icons stayed
            // light (isAppearanceLightStatusBars = false from activity) → invisible status icons.
            window.statusBarColor = ContextCompat.getColor(activity, R.color.brand_blue)
            val controller = WindowCompat.getInsetsController(window, view)
            val previousLight = controller.isAppearanceLightStatusBars
            controller.isAppearanceLightStatusBars = false
            onDispose {
                window.statusBarColor = prevBar
                controller.isAppearanceLightStatusBars = previousLight
            }
        } else {
            onDispose { }
        }
    }

    val scrollState = rememberScrollState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val brandBlue = colorResource(R.color.brand_blue)
    val headerGradient = remember(brandBlue) {
        Brush.verticalGradient(
            colors = listOf(
                brandBlue.copy(alpha = 0.78f),
                brandBlue,
                brandBlue.copy(alpha = 0.92f)
            )
        )
    }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val headerGraphicHeight = 178.dp + statusBarTop

    val nameFocus = remember { FocusRequester() }
    val walletFocus = remember { FocusRequester() }
    val balanceFocus = remember { FocusRequester() }

    val nextScale by animateFloatAsState(
        targetValue = if (viewModel.isNextEnabled || viewModel.isSubmitting) 1f else 0.95f,
        animationSpec = tween(220),
        label = "nextScale"
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = colorResource(R.color.surface_white),
        bottomBar = {
            Box(
                Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Button(
                    onClick = { viewModel.submit(onComplete) },
                    enabled = viewModel.isNextEnabled || viewModel.isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .scale(nextScale),
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorResource(R.color.brand_blue),
                        disabledContainerColor = Color.Gray.copy(alpha = 0.45f)
                    )
                ) {
                    if (viewModel.isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(26.dp),
                            color = Color.White,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Text(
                            text = "Next",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(scrollState)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(headerGraphicHeight)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 0.dp)
                        .background(headerGradient)
                )
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .align(Alignment.BottomCenter),
                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                    color = colorResource(R.color.surface_white)
                ) {}
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.user_details_title),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(R.color.text_dark_gray),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .size(118.dp)
                        .background(Color(0xFFF5F7F9), CircleShape) // ✅ shape here, NOT clip
                        .clickable { viewModel.openAvatarSheet() },
                    contentAlignment = Alignment.Center
                ) {

                    AsyncImage(
                        model = when (val pick = viewModel.mainAvatarPick) {
                            is AvatarPick.Preset -> pick.resId
                            is AvatarPick.Gallery -> pick.uri ?: R.drawable.avaterone
                            null -> R.drawable.avaterone
                        },
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                            .clip(CircleShape), // ✅ clip ONLY image
                        contentScale = ContentScale.Crop
                    )

                    // 🔥 Now it will show outside
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = -2.dp, y = -6.dp),
                        shape = CircleShape,
                        color = colorResource(R.color.brand_blue),
                        shadowElevation = 6.dp
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Avatar",
                            tint = Color.White,
                            modifier = Modifier
                                .size(28.dp)
                                .padding(6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                val nameShake = rememberFieldShake(viewModel.nameShowError)
                val walletShake = rememberFieldShake(viewModel.walletShowError)
                val balanceShake = rememberFieldShake(
                    viewModel.balanceEmptyError || viewModel.balanceOverLimit
                )

                ModernInputField(
                    label = "Full Name",
                    placeholder = "Full Name",
                    value = viewModel.name,
                    icon = Icons.Outlined.Person,
                    isError = viewModel.nameShowError,
                    errorText = if (viewModel.nameShowError) "Required" else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(nameShake),
                    focusRequester = nameFocus,
                    imeAction = ImeAction.Next,
                    keyboardActions = KeyboardActions(
                        onNext = { walletFocus.requestFocus() }
                    ),
                    onFocusChange = viewModel::onNameFocusChange,
                    onValueChange = viewModel::updateName,
                    nextFocus = walletFocus
                )

                Spacer(modifier = Modifier.height(12.dp))

                ModernInputField(
                    label = "Wallet Name",
                    placeholder = "Wallet Name",
                    value = viewModel.walletName,
                    icon = Icons.Default.AccountBalanceWallet,
                    isError = viewModel.walletShowError,
                    errorText = if (viewModel.walletShowError) "Required" else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(walletShake),
                    focusRequester = walletFocus,
                    imeAction = ImeAction.Next,
                    keyboardActions = KeyboardActions(
                        onNext = { balanceFocus.requestFocus() }
                    ),
                    onFocusChange = viewModel::onWalletFocusChange,
                    onValueChange = viewModel::updateWalletName,
                    previousFocus = nameFocus,
                    nextFocus = balanceFocus
                )

                Spacer(modifier = Modifier.height(12.dp))

                ModernInputField(
                    label = "Initial Balance",
                    placeholder = "0",
                    value = viewModel.balanceDigitText,
                    icon = Icons.Default.Payments,
                    isError = viewModel.balanceEmptyError || viewModel.balanceOverLimit,
                    errorText = viewModel.balanceLimitMessage
                        ?: if (viewModel.balanceEmptyError) "Required" else null,
                    supportingText = if (viewModel.balanceLimitMessage == null) {
                        "Don't worry, you can add more wallets later."
                    } else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(balanceShake),
                    focusRequester = balanceFocus,
                    imeAction = ImeAction.Done,
                    keyboardActions = KeyboardActions(
                        onDone = { focusManager.clearFocus() }
                    ),
                    keyboardType = KeyboardType.Number,
                    visualTransformation = ThousandsSeparatorVisualTransformation,
                    onFocusChange = viewModel::onBalanceFocusChange,
                    onValueChange = viewModel::updateBalanceDigits,
                    previousFocus = walletFocus
                )

                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        if (viewModel.showAvatarSheet) {
            ModalBottomSheet(
                onDismissRequest = { viewModel.dismissAvatarSheet() },
                sheetState = sheetState,
                containerColor = colorResource(R.color.surface_white)
            ) {
                ChooseAvatarSheetContent(
                    initialPick = viewModel.mainAvatarPick,
                    onAddAvatar = { pick ->
                        viewModel.setAvatarPick(pick)
                        viewModel.dismissAvatarSheet()
                    }
                )
            }
        }
    }
}

@Composable
private fun rememberFieldShake(showError: Boolean): Modifier {
    var offsetX by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(showError) {
        if (showError) {
            repeat(2) {
                offsetX = 6f
                delay(45)
                offsetX = -6f
                delay(45)
            }
            offsetX = 0f
        }
    }
    return Modifier.offset { IntOffset(offsetX.roundToInt(), 0) }
}

private object ThousandsSeparatorVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val original = text.text
        if (original.isEmpty()) {
            return TransformedText(text, OffsetMapping.Identity)
        }
        val formatted = formatDigitsWithCommasUi(original)
        val mapping = CommaOffsetMapping(original, formatted)
        return TransformedText(AnnotatedString(formatted), mapping)
    }
}

private fun formatDigitsWithCommasUi(digits: String): String {
    val rev = digits.reversed()
    return rev.chunked(3).joinToString(",").reversed()
}

private class CommaOffsetMapping(
    private val original: String,
    private val formatted: String
) : OffsetMapping {
    override fun originalToTransformed(offset: Int): Int {
        if (offset <= 0) return 0
        if (offset >= original.length) return formatted.length
        var commas = 0
        for (i in 0 until offset) {
            val remaining = original.length - i - 1
            if (remaining > 0 && remaining % 3 == 0) commas++
        }
        return offset + commas
    }

    override fun transformedToOriginal(offset: Int): Int {
        if (offset <= 0) return 0
        if (offset >= formatted.length) return original.length
        var orig = 0
        var t = 0
        while (t < offset) {
            if (formatted[t] != ',') orig++
            t++
        }
        return orig
    }
}

@Composable
private fun ChooseAvatarSheetContent(
    initialPick: AvatarPick?,
    onAddAvatar: (AvatarPick) -> Unit
) {
    var pendingPick by remember(initialPick) { mutableStateOf<AvatarPick?>(initialPick) }
    val context = LocalContext.current
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Persistable access not available for this URI/provider.
            }
            pendingPick = AvatarPick.Gallery(uri)
        }
    }

    val rowOne = listOf(R.drawable.avaterone, R.drawable.avatersecond, R.drawable.avaterthree)
    val rowTwoPresets = listOf(R.drawable.avaterfour, R.drawable.avaterfive)
    val selectionBlue = colorResource(R.color.brand_blue)
    val selectionBorderWidth = 4.dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp)
    ) {
        Text(
            text = stringResource(R.string.choose_avatar_title),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = colorResource(R.color.text_primary)
        )
        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            rowOne.forEach { resId ->
                AvatarSheetCell(
                    resId = resId,
                    selected = pendingPick is AvatarPick.Preset &&
                        (pendingPick as AvatarPick.Preset).resId == resId,
                    selectionBorderWidth = selectionBorderWidth,
                    selectionColor = selectionBlue,
                    onClick = { pendingPick = AvatarPick.Preset(resId) }
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            rowTwoPresets.forEach { resId ->
                AvatarSheetCell(
                    resId = resId,
                    selected = pendingPick is AvatarPick.Preset &&
                        (pendingPick as AvatarPick.Preset).resId == resId,
                    selectionBorderWidth = selectionBorderWidth,
                    selectionColor = selectionBlue,
                    onClick = { pendingPick = AvatarPick.Preset(resId) }
                )
            }
            GalleryAvatarCell(
                selected = pendingPick is AvatarPick.Gallery,
                selectionBorderWidth = selectionBorderWidth,
                selectionColor = selectionBlue,
                onClick = {
                    pendingPick = AvatarPick.Gallery(null)
                    galleryLauncher.launch(arrayOf("image/*"))
                }
            )
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { pendingPick?.let { onAddAvatar(it) } },
            enabled = pendingPick != null,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colorResource(R.color.brand_blue),
                disabledContainerColor = Color.Gray.copy(alpha = 0.5f)
            )
        ) {
            Text(
                text = stringResource(R.string.add_avatar),
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun AvatarSheetCell(
    resId: Int,
    selected: Boolean,
    selectionBorderWidth: Dp,
    selectionColor: Color,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val shape = CircleShape
    Box(
        modifier = Modifier
            .size(88.dp)
            .clip(shape)
            .border(
                width = if (selected) selectionBorderWidth else 0.dp,
                color = if (selected) selectionColor else Color.Transparent,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(if (selected) 3.dp else 0.dp)
            .clip(shape)
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context).data(resId).crossfade(true).build(),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(26.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White.copy(alpha = 0.95f), CircleShape)
                )
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = selectionColor,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun GalleryAvatarCell(
    selected: Boolean,
    selectionBorderWidth: Dp,
    selectionColor: Color,
    onClick: () -> Unit
) {
    val shape = CircleShape
    Box(
        modifier = Modifier
            .size(88.dp)
            .clip(shape)
            .background(colorResource(R.color.chip_bg))
            .border(
                width = if (selected) selectionBorderWidth else 0.dp,
                color = if (selected) selectionColor else Color.Transparent,
                shape = shape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Photo,
            contentDescription = null,
            tint = colorResource(R.color.text_primary),
            modifier = Modifier.size(40.dp)
        )
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(26.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White.copy(alpha = 0.95f), CircleShape)
                )
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = selectionColor,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun ModernInputField(
    label: String,
    placeholder: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorText: String? = null,
    supportingText: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    imeAction: ImeAction = ImeAction.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    focusRequester: FocusRequester? = null,
    nextFocus: FocusRequester? = null,
    previousFocus: FocusRequester? = null,
    onFocusChange: (Boolean) -> Unit = {},
    onValueChange: (String) -> Unit
) {
    val errorColor = colorResource(R.color.expense_icon)
    val borderError = errorColor
    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (focusRequester != null) Modifier.focusRequester(focusRequester)
                    else Modifier
                )
                .focusProperties {
                    nextFocus?.let { next = it }
                    previousFocus?.let { previous = it }
                }
                .onFocusChanged { onFocusChange(it.isFocused) },
            label = { Text(label, color = Color.Gray) },
            placeholder = { Text(placeholder, color = Color.Gray.copy(alpha = 0.5f)) },
            leadingIcon = {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colorResource(R.color.brand_blue)
                )
            },
            singleLine = true,
            isError = isError,
            supportingText = when {
                errorText != null -> ({ Text(errorText, color = errorColor, fontSize = 12.sp) })
                supportingText != null -> ({ Text(supportingText, color = Color.Gray, fontSize = 12.sp) })
                else -> null
            },
            shape = RoundedCornerShape(16.dp),
            visualTransformation = visualTransformation,
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = imeAction
            ),
            keyboardActions = keyboardActions,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (isError) borderError else colorResource(R.color.brand_blue),
                unfocusedBorderColor = if (isError) borderError else colorResource(R.color.divider_line),
                errorBorderColor = borderError,
                focusedLabelColor = if (isError) borderError else colorResource(R.color.brand_blue),
                cursorColor = colorResource(R.color.brand_blue)
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun UserDetailsPreview() {
    UserDetailsForm(viewModel = UserDetailsViewModel(), onComplete = {})
}
