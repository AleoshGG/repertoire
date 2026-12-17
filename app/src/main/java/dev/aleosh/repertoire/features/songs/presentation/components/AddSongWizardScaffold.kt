package dev.aleosh.repertoire.features.songs.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aleosh.repertoire.core.ui.components.RepertoireBackTopBar
import dev.aleosh.repertoire.features.songs.presentation.model.AutoSaveStatus

@Composable
fun AddSongWizardScaffold(
    currentStep: Int,
    autoSaveStatus: AutoSaveStatus,
    primaryActionText: String,
    onBackClick: () -> Unit,
    onManualSaveClick: () -> Unit,
    onPrimaryActionClick: () -> Unit,
    modifier: Modifier = Modifier,
    primaryActionEnabled: Boolean = true,
    showPrimaryArrow: Boolean = true,
    showPrimaryCheck: Boolean = false,
    onStepSelected: ((Int) -> Unit)? = null,
    snackbarHostState: SnackbarHostState? = null,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // Cabecera y guía de progreso fijas arriba
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
            ) {
                RepertoireBackTopBar(
                    title = "Añadir canto",
                    onBackClick = onBackClick,
                    trailingAction = {
                        AutoSaveStatusIndicator(
                            status = autoSaveStatus,
                            onClick = onManualSaveClick
                        )
                    }
                )
                AddSongProgressStepper(
                    currentStep = currentStep,
                    onStepSelected = onStepSelected,
                    modifier = Modifier.padding(top = 14.dp)
                )
            }
        }

        HorizontalDivider(
            thickness = 1.dp,
            color = WizardDividerColor
        )

        // Contenido principal + footer anclado al borde inferior (detrás del teclado)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val density = LocalDensity.current
            val imeBottomDp = with(density) { WindowInsets.ime.getBottom(this).toDp() }
            val navBottomDp = with(density) { WindowInsets.navigationBars.getBottom(this).toDp() }
            val footerHeightDp = WizardFooterContentHeight + navBottomDp
            val contentBottomPadding = maxOf(footerHeightDp, imeBottomDp)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = contentBottomPadding)
            ) {
                content()

                if (snackbarHostState != null) {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(16.dp)
                    )
                }
            }

            // Footer fijo abajo: no sube con el teclado para evitar toques accidentales
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceContainerLowest
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    HorizontalDivider(thickness = 1.dp, color = WizardDividerColor)
                    Box(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 12.dp)
                    ) {
                        WizardPrimaryFooterButton(
                            text = primaryActionText,
                            enabled = primaryActionEnabled,
                            showArrow = showPrimaryArrow,
                            showCheck = showPrimaryCheck,
                            onClick = onPrimaryActionClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AutoSaveStatusIndicator(
    status: AutoSaveStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor by animateColorAsState(
        targetValue = when (status) {
            AutoSaveStatus.Idle -> MaterialTheme.colorScheme.surfaceContainerLowest
            AutoSaveStatus.Saving -> MaterialTheme.colorScheme.surfaceContainer
            AutoSaveStatus.Saved -> SavedGreen.copy(alpha = 0.14f)
            AutoSaveStatus.InvalidSyntax -> MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
        },
        animationSpec = tween(durationMillis = 220),
        label = "autosave container"
    )

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = containerColor
    ) {
        AnimatedContent(
            targetState = status,
            transitionSpec = {
                (fadeIn(tween(180)) + scaleIn(initialScale = 0.92f, animationSpec = tween(180)))
                    .togetherWith(
                        fadeOut(tween(150)) + scaleOut(targetScale = 0.92f, animationSpec = tween(150))
                    )
            },
            label = "autosave status"
        ) { currentStatus ->
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                when (currentStatus) {
                    AutoSaveStatus.Idle -> {
                        Icon(
                            imageVector = Icons.Outlined.Save,
                            contentDescription = "Guardar borrador",
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    AutoSaveStatus.Saving -> {
                        Icon(
                            imageVector = Icons.Outlined.Save,
                            contentDescription = "Guardando borrador",
                            modifier = Modifier
                                .size(18.dp)
                                .alpha(0.38f),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
                        )
                        Text(
                            text = "Guardando",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    AutoSaveStatus.Saved -> {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Borrador guardado",
                            modifier = Modifier.size(18.dp),
                            tint = SavedGreen
                        )
                        Text(
                            text = "Guardado",
                            color = SavedGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    AutoSaveStatus.InvalidSyntax -> {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = "Sintaxis inválida, sin guardar",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = "Sin guardar",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddSongProgressStepper(
    currentStep: Int,
    onStepSelected: ((Int) -> Unit)?,
    modifier: Modifier = Modifier
) {
    val steps = listOf("Información", "Letra", "Acordes")

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            steps.forEachIndexed { index, label ->
                val stepNumber = index + 1
                val isCompleted = stepNumber < currentStep
                val isActive = stepNumber == currentStep

                StepNode(
                    stepNumber = stepNumber,
                    label = label,
                    isCompleted = isCompleted,
                    isActive = isActive,
                    onClick = if (onStepSelected != null && !isActive) {
                        { onStepSelected(stepNumber) }
                    } else {
                        null
                    }
                )

                if (index < steps.lastIndex) {
                    val lineProgress by animateFloatAsState(
                        targetValue = if (currentStep > stepNumber) 1f else 0f,
                        animationSpec = tween(durationMillis = 280),
                        label = "step connector $stepNumber"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                            .height(2.dp)
                            .clip(CircleShape)
                            .background(WizardDividerColor)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(lineProgress)
                                .height(2.dp)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepNode(
    stepNumber: Int,
    label: String,
    isCompleted: Boolean,
    isActive: Boolean,
    onClick: (() -> Unit)?
) {
    val circleColor by animateColorAsState(
        targetValue = when {
            isCompleted || isActive -> MaterialTheme.colorScheme.primary
            else -> Color.Transparent
        },
        animationSpec = tween(200),
        label = "step circle $stepNumber"
    )
    val borderColor = if (isCompleted || isActive) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            )
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(circleColor)
                .border(width = 1.5.dp, color = borderColor, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (isCompleted) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(
                    text = stepNumber.toString(),
                    color = if (isActive) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = when {
                isActive -> MaterialTheme.colorScheme.onBackground
                isCompleted -> MaterialTheme.colorScheme.onSurfaceVariant
                else -> MaterialTheme.colorScheme.outline
            },
            fontSize = 12.sp,
            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
private fun WizardPrimaryFooterButton(
    text: String,
    enabled: Boolean,
    showArrow: Boolean,
    showCheck: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (enabled) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        }
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                color = if (enabled) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                },
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            if (showArrow) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = if (enabled) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    }
                )
            } else if (showCheck) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

private val WizardDividerColor = Color(0xFF232228)
private val WizardFooterContentHeight = 73.dp
private val SavedGreen = Color(0xFF34C759)
