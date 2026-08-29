package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AvatarItem
import com.example.ui.theme.VibrantOnSurfaceVariant
import com.example.ui.theme.VibrantPrimary
import com.example.ui.theme.VibrantPrimaryContainer
import com.example.ui.theme.VibrantSurfaceCard

@Composable
fun MascotSpeechCard(
    message: String,
    avatar: AvatarItem,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = VibrantSurfaceCard,
        border = BorderStroke(1.dp, Color(0xFFEADDFF)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("mascot_speech_card")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Mascot Avatar
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(VibrantPrimaryContainer),
                contentAlignment = Alignment.Center
            ) {
                if (avatar.id == "owl_mathi") {
                    Image(
                        painter = painterResource(id = R.drawable.img_mascot_happy),
                        contentDescription = avatar.name,
                        modifier = Modifier.size(56.dp),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(
                        text = avatar.iconEmoji,
                        fontSize = 32.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = VibrantPrimaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
                    Text(
                        text = avatar.name,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = VibrantPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                AnimatedContent(
                    targetState = message,
                    label = "mascot_message_anim"
                ) { targetMsg ->
                    Text(
                        text = targetMsg,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = VibrantOnSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

