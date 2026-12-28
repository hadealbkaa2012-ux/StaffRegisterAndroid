package com.madrasti.staffregister

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "staff")
data class Staff(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String = "",
    val surname: String = "",
    val motherName: String = "",
    val motherSurname: String = "",
    val birthDate: String = "",
    val graduationYear: String = "",
    val college: String = "",
    val certificate: String = "",
    val firstStartDate: String = "",
    val currentStartDate: String = "",
    val homeAddress: String = "",
    val jobTitle: String = "",
    val grade: String = "",
    val stage: String = "",
    val nominalSalary: String = "",
    val employmentType: String = "",
    val assignedFromSchool: String = "",
    val assignmentFromNumber: String = "",
    val assignmentFromDate: String = "",
    val mobile: String = "",
    val specialization: String = "",
    val gender: String = "",
    val nationalCard: String = "",
    val familyNumber: String = "",
    val jobNumber: String = "",
    val maritalStatus: String = "",
    val jobStatus: String = "",
    val previousYearCourses: String = "",
    val staffType: String = "",
    val birthplace: String = "",
    val statisticalNumber: String = "",
    val assignedToSchool: String = "",
    val assignmentToNumber: String = "",
    val assignmentToDate: String = "",
    val photoUri: String = ""
)
