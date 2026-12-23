package com.example.ui.screens.intro

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevatePurple
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftGrey
import kotlin.math.sin

private data class GlowParticle(val x: Float, val baseY: Float, val radius: Float, val phase: Float, val speed: Float, val isPurple: Boolean)

@Composable
fun CoverScreen(
    onStartJourney: () -> Unit,
    onContinueExisting: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "cover_particles")
    val tick by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "particle_tick"
    )

    val particles = remember {
        listOf(
            GlowParticle(0.14f, 0.22f, 4.5f, 0.2f, 1.0f, false),
            GlowParticle(0.28f, 0.36f, 3.0f, 1.1f, 0.8f, true),
            GlowParticle(0.45f, 0.16f, 3.5f, 2.4f, 1.2f, false),
            GlowParticle(0.68f, 0.28f, 5.0f, 3.0f, 0.7f, true),
            GlowParticle(0.84f, 0.19f, 3.5f, 4.2f, 1.1f, false),
            GlowParticle(0.76f, 0.44f, 3.0f, 5.1f, 0.9f, true),
            GlowParticle(0.20f, 0.48f, 3.0f, 0.7f, 1.0f, true),
            GlowParticle(0.56f, 0.39f, 4.0f, 1.9f, 0.85f, false)
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(MidnightBlack)) {
        Image(
            painter = painterResource(id = R.drawable.img_cover_mountain),
            contentDescription = "Personne au sommet d'une montagne face au lever du soleil",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Cinematic dark navy overlay ensuring crisp readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to MidnightBlack.copy(alpha = 0.72f),
                        0.32f to DeepNavy.copy(alpha = 0.28f),
                        0.60f to MidnightBlack.copy(alpha = 0.42f),
                        0.82f to MidnightBlack.copy(alpha = 0.88f),
                        1.0f to MidnightBlack
                    )
                )
        )

        // Subtle animated glowing particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            particles.forEach { p ->
                val driftY = sin(tick * p.speed + p.phase) * 26f
                val alpha = 0.30f + 0.32f * ((sin(tick * 1.4f + p.phase) + 1f) / 2f)
                val color = if (p.isPurple) ElevatePurple else ElectricBlue
                drawCircle(
                    color = color.copy(alpha = alpha),
                    radius = p.radius * density * 1.6f,
                    center = Offset(size.width * p.x, size.height * p.baseY + driftY)
                )
                drawCircle(
                    color = PureWhite.copy(alpha = alpha * 0.9f),
                    radius = p.radius * density * 0.45f,
                    center = Offset(size.width * p.x, size.height * p.baseY + driftY)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(ElectricBlue.copy(alpha = 0.25f), ElevatePurple.copy(alpha = 0.25f))
                            ),
                            RoundedCornerShape(50)
                        )
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "DÉVELOPPEMENT PERSONNEL",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp
                        ),
                        color = PureWhite.copy(alpha = 0.92f)
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "ELEVATE",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 48.sp,
                        letterSpacing = 6.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = PureWhite
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "DEVENEZ MEILLEUR. CHAQUE JOUR.",
                    style = MaterialTheme.typography.labelLarge.copy(
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = ElectricBlue.copy(alpha = 0.95f),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .background(
                            DeepNavy.copy(alpha = 0.72f),
                            RoundedCornerShape(50)
                        )
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Enzo vous souhaite la bienvenue.",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = PureWhite,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "« Votre parcours vers une meilleure version de vous-même commence ici. »",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium),
                    color = PureWhite.copy(alpha = 0.95f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "100 % hors ligne • Privé • Sans abonnement",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SoftGrey,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(24.dp))
                GradientPrimaryButton(
                    text = "COMMENCER MON PARCOURS",
                    onClick = onStartJourney,
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    testTag = "cover_start_button"
                )
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onContinueExisting,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = PureWhite,
                        containerColor = DeepNavy.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("cover_existing_button")
                ) {
                    Text(
                        text = "J'AI DÉJÀ UN PROFIL",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = PureWhite
                    )
                }
            }
        }
    }
}
