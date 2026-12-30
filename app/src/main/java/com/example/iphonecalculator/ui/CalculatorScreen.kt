package com.example.iphonecalculator.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.iphonecalculator.R
import com.example.iphonecalculator.ui.theme.IosBlack
import com.example.iphonecalculator.ui.theme.IosDigitGray
import com.example.iphonecalculator.ui.theme.IosDivider
import com.example.iphonecalculator.ui.theme.IosFunctionLightGray
import com.example.iphonecalculator.ui.theme.IosOperatorOrange
import com.example.iphonecalculator.ui.theme.IosScientificGray
import com.example.iphonecalculator.ui.theme.IosSecondaryText
import com.example.iphonecalculator.ui.theme.IosSurfaceDark
import com.example.iphonecalculator.ui.theme.IosWhite
import com.example.iphonecalculator.viewmodel.CalculatorUiState
import com.example.iphonecalculator.viewmodel.CalculatorViewModel
import com.example.iphonecalculator.viewmodel.HistoryItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IosBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        TopUtilityBar(
            isScientific = state.isScientific,
            isRadians = state.isRadians,
            onOpenHistory = { viewModel.onToggleHistorySheet(true) },
            onToggleAngleMode = { viewModel.onToggleAngleMode() },
            onDelete = { viewModel.onDelete() }
        )

        DisplaySection(
            state = state,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )

        AnimatedVisibility(
            visible = state.isScientific,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            ScientificKeypad(
                hasMemory = state.hasMemory,
                viewModel = viewModel,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
            )
        }

        StandardKeypad(
            isCompact = state.isScientific,
            viewModel = viewModel,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        BottomModeBar(
            isScientific = state.isScientific,
            onToggleMode = { viewModel.onToggleScientificMode() }
        )
    }

    if (state.showHistorySheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { viewModel.onToggleHistorySheet(false) },
            sheetState = sheetState,
            containerColor = IosSurfaceDark,
            contentColor = IosWhite
        ) {
            HistorySheetContent(
                history = state.history,
                onSelectItem = { item, useExpr ->
                    viewModel.onSelectHistoryItem(item, useExpr)
                },
                onClearHistory = { viewModel.onClearHistory() }
            )
        }
    }
}

@Composable
private fun TopUtilityBar(
    isScientific: Boolean,
    isRadians: Boolean,
    onOpenHistory: () -> Unit,
    onToggleAngleMode: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onOpenHistory) {
            Icon(
                imageVector = Icons.Rounded.History,
                contentDescription = stringResource(R.string.history_cd),
                tint = IosOperatorOrange
            )
        }

        if (isScientific) {
            Surface(
                color = IosScientificGray,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onToggleAngleMode)
            ) {
                Text(
                    text = if (isRadians) stringResource(R.string.mode_rad) else stringResource(R.string.mode_deg),
                    color = IosOperatorOrange,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        } else {
            Spacer(modifier = Modifier.width(1.dp))
        }

        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                contentDescription = stringResource(R.string.delete_cd),
                tint = IosSecondaryText
            )
        }
    }
}

@Composable
private fun DisplaySection(
    state: CalculatorUiState,
    modifier: Modifier = Modifier
) {
    val primaryText = when {
        state.isError -> state.result
        state.isEvaluated -> state.result
        state.expression.isEmpty() -> "0"
        else -> state.expression
    }

    val secondaryText = if (state.isEvaluated) state.evaluatedExpression else ""

    val primaryFontSize = calculateDynamicFontSize(
        length = primaryText.length,
        isScientific = state.isScientific
    )

    Column(
        modifier = modifier.padding(horizontal = 8.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.End
    ) {
        if (secondaryText.isNotEmpty()) {
            val secondaryScroll = rememberScrollState()
            Text(
                text = secondaryText,
                color = IosSecondaryText,
                fontSize = if (state.isScientific) 20.sp else 26.sp,
                fontWeight = FontWeight.Normal,
                maxLines = 1,
                textAlign = TextAlign.End,
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(secondaryScroll, reverseScrolling = true)
            )
            Spacer(modifier = Modifier.height(4.dp))
        }

        val primaryScroll = rememberScrollState()
        Text(
            text = primaryText,
            color = IosWhite,
            fontSize = primaryFontSize,
            fontWeight = FontWeight.Light,
            maxLines = 1,
            textAlign = TextAlign.End,
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(primaryScroll, reverseScrolling = true)
        )
    }
}

private fun calculateDynamicFontSize(length: Int, isScientific: Boolean): TextUnit {
    return if (isScientific) {
        when {
            length <= 8 -> 52.sp
            length <= 12 -> 42.sp
            length <= 16 -> 34.sp
            else -> 28.sp
        }
    } else {
        when {
            length <= 7 -> 72.sp
            length <= 10 -> 56.sp
            length <= 14 -> 44.sp
            else -> 34.sp
        }
    }
}

@Composable
private fun ScientificKeypad(
    hasMemory: Boolean,
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val spacing = 8.dp
    val rowHeight = 44.dp

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(spacing)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            SciButton("(", rowHeight, Modifier.weight(1f)) { viewModel.onParenthesis("(") }
            SciButton(")", rowHeight, Modifier.weight(1f)) { viewModel.onParenthesis(")") }
            SciButton("mc", rowHeight, Modifier.weight(1f)) { viewModel.onMemoryClear() }
            SciButton("m+", rowHeight, Modifier.weight(1f)) { viewModel.onMemoryAdd() }
            SciButton("m−", rowHeight, Modifier.weight(1f)) { viewModel.onMemorySubtract() }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            SciButton(
                label = "mr",
                height = rowHeight,
                modifier = Modifier.weight(1f),
                containerColor = if (hasMemory) IosDigitGray else IosScientificGray,
                contentColor = if (hasMemory) IosOperatorOrange else IosWhite
            ) { viewModel.onMemoryRecall() }
            SciButton("x²", rowHeight, Modifier.weight(1f)) { viewModel.onPostfix("²") }
            SciButton("x³", rowHeight, Modifier.weight(1f)) { viewModel.onPostfix("³") }
            SciButton("xʸ", rowHeight, Modifier.weight(1f)) { viewModel.onOperator("^") }
            SciButton("1/x", rowHeight, Modifier.weight(1f)) { viewModel.onReciprocal() }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            SciButton("√", rowHeight, Modifier.weight(1f)) { viewModel.onFunction("√(") }
            SciButton("x!", rowHeight, Modifier.weight(1f)) { viewModel.onPostfix("!") }
            SciButton("sin", rowHeight, Modifier.weight(1f)) { viewModel.onFunction("sin(") }
            SciButton("cos", rowHeight, Modifier.weight(1f)) { viewModel.onFunction("cos(") }
            SciButton("tan", rowHeight, Modifier.weight(1f)) { viewModel.onFunction("tan(") }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            SciButton("ln", rowHeight, Modifier.weight(1f)) { viewModel.onFunction("ln(") }
            SciButton("log", rowHeight, Modifier.weight(1f)) { viewModel.onFunction("log(") }
            SciButton("π", rowHeight, Modifier.weight(1f)) { viewModel.onConstant("π") }
            SciButton("e", rowHeight, Modifier.weight(1f)) { viewModel.onConstant("e") }
            SciButton("Rand", rowHeight, Modifier.weight(1f)) { viewModel.onRandom() }
        }
    }
}

@Composable
private fun StandardKeypad(
    isCompact: Boolean,
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val spacing = if (isCompact) 8.dp else 12.dp
    val buttonHeight = if (isCompact) 58.dp else null
    val fontSize = if (isCompact) 26.sp else 34.sp
    val funcFontSize = if (isCompact) 22.sp else 28.sp

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(spacing)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            CalcButton("AC", IosFunctionLightGray, IosBlack, funcFontSize, buttonHeight, Modifier.weight(1f)) {
                viewModel.onAllClear()
            }
            CalcButton("+/−", IosFunctionLightGray, IosBlack, funcFontSize, buttonHeight, Modifier.weight(1f)) {
                viewModel.onToggleSign()
            }
            CalcButton("%", IosFunctionLightGray, IosBlack, funcFontSize, buttonHeight, Modifier.weight(1f)) {
                viewModel.onPercent()
            }
            CalcButton("÷", IosOperatorOrange, IosWhite, fontSize, buttonHeight, Modifier.weight(1f)) {
                viewModel.onOperator("÷")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            CalcButton("7", IosDigitGray, IosWhite, fontSize, buttonHeight, Modifier.weight(1f)) { viewModel.onDigit("7") }
            CalcButton("8", IosDigitGray, IosWhite, fontSize, buttonHeight, Modifier.weight(1f)) { viewModel.onDigit("8") }
            CalcButton("9", IosDigitGray, IosWhite, fontSize, buttonHeight, Modifier.weight(1f)) { viewModel.onDigit("9") }
            CalcButton("×", IosOperatorOrange, IosWhite, fontSize, buttonHeight, Modifier.weight(1f)) { viewModel.onOperator("×") }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            CalcButton("4", IosDigitGray, IosWhite, fontSize, buttonHeight, Modifier.weight(1f)) { viewModel.onDigit("4") }
            CalcButton("5", IosDigitGray, IosWhite, fontSize, buttonHeight, Modifier.weight(1f)) { viewModel.onDigit("5") }
            CalcButton("6", IosDigitGray, IosWhite, fontSize, buttonHeight, Modifier.weight(1f)) { viewModel.onDigit("6") }
            CalcButton("−", IosOperatorOrange, IosWhite, fontSize, buttonHeight, Modifier.weight(1f)) { viewModel.onOperator("−") }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            CalcButton("1", IosDigitGray, IosWhite, fontSize, buttonHeight, Modifier.weight(1f)) { viewModel.onDigit("1") }
            CalcButton("2", IosDigitGray, IosWhite, fontSize, buttonHeight, Modifier.weight(1f)) { viewModel.onDigit("2") }
            CalcButton("3", IosDigitGray, IosWhite, fontSize, buttonHeight, Modifier.weight(1f)) { viewModel.onDigit("3") }
            CalcButton("+", IosOperatorOrange, IosWhite, fontSize, buttonHeight, Modifier.weight(1f)) { viewModel.onOperator("+") }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            WideZeroButton(
                fontSize = fontSize,
                fixedHeight = buttonHeight,
                modifier = Modifier.weight(2f),
                onClick = { viewModel.onDigit("0") }
            )
            CalcButton(".", IosDigitGray, IosWhite, fontSize, buttonHeight, Modifier.weight(1f)) {
                viewModel.onDecimalPoint()
            }
            CalcButton("=", IosOperatorOrange, IosWhite, fontSize, buttonHeight, Modifier.weight(1f)) {
                viewModel.onEquals()
            }
        }
    }
}

@Composable
private fun BottomModeBar(
    isScientific: Boolean,
    onToggleMode: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Surface(
            color = if (isScientific) IosOperatorOrange else IosScientificGray,
            shape = CircleShape,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable(onClick = onToggleMode)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Calculate,
                    contentDescription = stringResource(R.string.mode_switch_cd),
                    tint = IosWhite,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun CalcButton(
    label: String,
    containerColor: Color,
    contentColor: Color,
    fontSize: TextUnit,
    fixedHeight: Dp?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val sizeModifier = if (fixedHeight != null) {
        modifier.height(fixedHeight)
    } else {
        modifier.aspectRatio(1f)
    }

    Box(
        modifier = sizeModifier
            .clip(CircleShape)
            .background(containerColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = contentColor,
            fontSize = fontSize,
            fontWeight = FontWeight.Normal,
            maxLines = 1
        )
    }
}

@Composable
private fun WideZeroButton(
    fontSize: TextUnit,
    fixedHeight: Dp?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val sizeModifier = if (fixedHeight != null) {
        modifier.height(fixedHeight)
    } else {
        modifier.aspectRatio(2.12f)
    }

    Box(
        modifier = sizeModifier
            .clip(CircleShape)
            .background(IosDigitGray)
            .clickable(onClick = onClick)
            .padding(start = 30.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = "0",
            color = IosWhite,
            fontSize = fontSize,
            fontWeight = FontWeight.Normal
        )
    }
}

@Composable
private fun SciButton(
    label: String,
    height: Dp,
    modifier: Modifier = Modifier,
    containerColor: Color = IosScientificGray,
    contentColor: Color = IosWhite,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(height)
            .clip(CircleShape)
            .background(containerColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = contentColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun HistorySheetContent(
    history: List<HistoryItem>,
    onSelectItem: (HistoryItem, Boolean) -> Unit,
    onClearHistory: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.6f)
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.history_title),
                color = IosWhite,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold
            )
            if (history.isNotEmpty()) {
                TextButton(onClick = onClearHistory) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        tint = IosOperatorOrange,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.history_clear),
                        color = IosOperatorOrange
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (history.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.history_empty),
                    color = IosSecondaryText,
                    fontSize = 16.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(history, key = { it.id }) { item ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectItem(item, false) }
                            .padding(vertical = 10.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = item.expression,
                            color = IosSecondaryText,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.clickable { onSelectItem(item, true) }
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "= ${item.result}",
                            color = IosWhite,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    HorizontalDivider(color = IosDivider)
                }
            }
        }
    }
}
