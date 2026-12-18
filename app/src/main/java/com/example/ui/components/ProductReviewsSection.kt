package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ProductReview
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ReviewStarGold = Color(0xFFF59E0B)

@Composable
fun ProductReviewsSection(
    productId: String,
    reviews: List<ProductReview>,
    onSubmitReview: (
        customerName: String,
        rating: Int,
        comment: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onReviewSubmittedMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedRating by remember(productId) { mutableIntStateOf(0) }
    var reviewerName by remember(productId) { mutableStateOf("") }
    var reviewComment by remember(productId) { mutableStateOf("") }
    var validationError by remember(productId) { mutableStateOf<String?>(null) }
    var isSubmitting by remember(productId) { mutableStateOf(false) }

    val averageRating = remember(reviews) {
        if (reviews.isEmpty()) 0.0 else reviews.map { it.rating }.average()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("product_reviews_section"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "CUSTOMER REVIEWS",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (reviews.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = ReviewStarGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = String.format(Locale.ENGLISH, "%.1f", averageRating),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "(${reviews.size})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Write a review form
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Write a Review",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Your Rating",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        for (star in 1..5) {
                            val filled = star <= selectedRating
                            IconButton(
                                onClick = {
                                    selectedRating = star
                                    validationError = null
                                },
                                enabled = !isSubmitting,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("review_star_$star")
                            ) {
                                Icon(
                                    imageVector = if (filled) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                    contentDescription = if (star == 1) "Rate 1 star" else "Rate $star stars",
                                    tint = if (filled) ReviewStarGold else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = reviewerName,
                    onValueChange = {
                        reviewerName = it
                        if (validationError != null) validationError = null
                    },
                    label = { Text("Your Name") },
                    singleLine = true,
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("review_name_input")
                )

                OutlinedTextField(
                    value = reviewComment,
                    onValueChange = {
                        reviewComment = it
                        if (validationError != null) validationError = null
                    },
                    label = { Text("Your Comment") },
                    minLines = 3,
                    maxLines = 5,
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("review_comment_input")
                )

                if (validationError != null) {
                    Text(
                        text = validationError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.testTag("review_error_text")
                    )
                }

                Button(
                    onClick = {
                        when {
                            selectedRating !in 1..5 -> {
                                validationError = "Please select a star rating (1 to 5)"
                            }
                            reviewerName.trim().isEmpty() -> {
                                validationError = "Please enter your name"
                            }
                            reviewComment.trim().isEmpty() -> {
                                validationError = "Please write a comment"
                            }
                            else -> {
                                validationError = null
                                isSubmitting = true
                                onSubmitReview(
                                    reviewerName.trim(),
                                    selectedRating,
                                    reviewComment.trim(),
                                    {
                                        isSubmitting = false
                                        selectedRating = 0
                                        reviewerName = ""
                                        reviewComment = ""
                                        onReviewSubmittedMessage("Review submitted!")
                                    },
                                    { err ->
                                        isSubmitting = false
                                        validationError = err
                                    }
                                )
                            }
                        }
                    },
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(vertical = 13.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("review_submit_button")
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Submitting...")
                    } else {
                        Text(
                            text = "Submit Review",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Existing reviews list
        if (reviews.isEmpty()) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "No reviews yet. Be the first to share your thoughts about this product!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                reviews.forEach { review ->
                    ReviewItemCard(review = review)
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
private fun ReviewItemCard(review: ProductReview) {
    val dateLabel = remember(review.createdAtMillis) {
        if (review.createdAtMillis > 0L) {
            SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date(review.createdAtMillis))
        } else {
            ""
        }
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("review_card_${review.id.ifBlank { review.customerName }}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = review.customerName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                if (dateLabel.isNotBlank()) {
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                for (star in 1..5) {
                    val filled = star <= review.rating
                    Icon(
                        imageVector = if (filled) Icons.Filled.Star else Icons.Outlined.StarOutline,
                        contentDescription = if (star == 1) "${review.rating} out of 5 stars" else null,
                        tint = if (filled) ReviewStarGold else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

            Text(
                text = review.comment,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}
