package org.app.exam.services

import org.app.exam.repositories.ExamRepository
import org.app.exam.dto.ExamRequestDto
import org.app.exam.dto.MessageResponseDto
import org.app.exam.dto.StudentAssessmentDTO
import org.app.exam.dto.StudentExistsResponse
import org.app.exam.models.Exam
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Service
import java.util.UUID
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort

@Service
class ExamService(
    private val examRepository: ExamRepository,
    private val studentsGrpcClient: StudentsGrpcClient
) {

    fun getAllRecords(
        studentId: String? = null,
        page: Int = 0,
        size: Int = 10
    ): Page<StudentAssessmentDTO> {
        val pageable = PageRequest.of(page, size, Sort.by("id").descending())

        val examsPage: Page<Exam> = if (studentId != null) {
            examRepository.findByStudentId(studentId, pageable)
        } else {
            examRepository.findAll(pageable)
        }

        val studentAssessmentList = examsPage.content.mapNotNull { exam ->
            exam.id?.let {
                try {
                    val student = studentsGrpcClient.getStudentById(UUID.fromString(exam.studentId))
                    val assessmentTypeString = when (exam.assessmentType) {
                        0 -> "CAT"
                        else -> "Main Exam"
                    }
                    StudentAssessmentDTO(
                        id = it.toInt(),
                        studentName = student?.name ?: "Unknown",
                        semester = exam.semester,
                        assessmentType = assessmentTypeString,
                        score = exam.score
                    )
                } catch (e: IllegalArgumentException) {
                    null // Skip invalid UUIDs
                }
            }
        }

        return PageImpl(studentAssessmentList, pageable, examsPage.totalElements)
    }



    fun saveExam(examRequestDto: ExamRequestDto):ResponseEntity<MessageResponseDto>{

        try {
            val studentExists = studentsGrpcClient.studentExists(examRequestDto.admNo)
            println("============ $studentExists =====================")
            if (studentExists) {
                val student = studentsGrpcClient.getStudentByAdmNo(examRequestDto.admNo)
                val exam = Exam(
                    id = null,  // or use examRequestDto.id if you're updating
                    studentId = student.id,
                    semester = examRequestDto.semester,
                    assessmentType = examRequestDto.assessmentType,
                    score = examRequestDto.score,
                    unitUUID = examRequestDto.unit
                )
                examRepository.save(exam)
                return ResponseEntity.ok(MessageResponseDto("Exam record saved successfully"))
            } else {
                return ResponseEntity.badRequest().body(MessageResponseDto("Student does not exist"))
            }
        } catch (e: Exception) {
            // Log the exception or handle it as per your application's requirement
            // For example, logging it and returning a general error message
            // It's a good practice to log the actual exception message and stack trace in your logs
            println("Error saving exam: ${e.message}")
            return ResponseEntity.internalServerError().body(MessageResponseDto("Failed to save exam record due to an internal error"))
        }
    }
}