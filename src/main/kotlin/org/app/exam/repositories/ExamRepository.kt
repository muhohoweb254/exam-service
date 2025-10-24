package org.app.exam.repositories

import org.app.exam.models.Exam
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository

interface ExamRepository:JpaRepository<Exam,Long>{
    fun findByStudentId(studentId: String, pageable: Pageable): Page<Exam>


    override fun findAll(pageable: Pageable): Page<Exam>
}