package org.app.exam.controllers

import jakarta.validation.Valid
import org.app.exam.dto.ExamRequestDto
import org.app.exam.dto.MessageResponseDto
import org.app.exam.dto.StudentAssessmentDTO
import org.app.exam.services.ExamService
import org.app.exam.services.StudentsGrpcClient
import org.springframework.data.domain.Page
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*


@RestController
@RequestMapping("api/exam")
class ExamsController(
    private val examService: ExamService,
    private val studentsGrpcClient: StudentsGrpcClient
) {

    @GetMapping("")
    fun getAllRecords(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int
    ): Page<StudentAssessmentDTO> {

       return examService.getAllRecords(page = page, size = size)
    }

    @PostMapping("save")
    fun saveExam(@RequestBody @Valid examRequestDto: ExamRequestDto): ResponseEntity<MessageResponseDto> {
        return examService.saveExam(examRequestDto)
    }
}