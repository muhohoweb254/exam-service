package org.app.exam.dto

import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Max
import java.util.UUID

data class ExamRequestDto(
    @field:NotEmpty(message = "The AdmNo cannot be empty")
    val admNo: String,

    @field:NotEmpty(message = "The semester cannot be empty")
    val semester: String,  // Keep as String since Exam model expects String

    @field:NotNull(message = "The assessment type cannot be null")
    val assessmentType: Int,

    @field:NotNull(message = "The score cannot be null")
    @field:Min(value = 0, message = "Score must be at least 0")
    @field:Max(value = 100, message = "Score cannot exceed 100")
    val score: Int,

    @field:NotNull(message = "The unit cannot be null")
    val unit: UUID,
)