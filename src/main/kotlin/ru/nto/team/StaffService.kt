package ru.nto.team

import org.springframework.stereotype.Service

@Service
class StaffService(private val staff: StaffRepository) {
    private val codeRegex = Regex(pattern = "[A-Za-z0-9]{4}")
    
    fun authenticate(code: String): Staff {
        if (!codeRegex.matches(code)) throw ApiException(400, "Invalid code format")
        return staff.findByCode(code) ?: throw ApiException(401, "Unauthorized")
    }
    fun profile(code: String): ProfileDto = ProfileDto(authenticate(code).fullName)
}