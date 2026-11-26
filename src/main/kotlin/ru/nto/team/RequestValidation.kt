package ru.nto.team

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle




data class ValidCreate(
    val fullName: String,
    val phone: String,
    val organization: String?,
    val purpose: String,
    val validFrom: LocalDateTime,
    val validTo: LocalDateTime,
)

data class ValidDecision(
    val status: RequestStatus,
    val comment: String?
)

object RequestValidation {
    private val phoneRegex = Regex("\\+7[0-9]{10}")
    private val dateShape = Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}")
    private val dateFormat = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss").withResolverStyle(ResolverStyle.STRICT)
    
    private fun length(s: String) = s.codePointCount(0, s.length)

    private fun parseDate(s: String): LocalDateTime? {
        if (!dateShape.matches(s)) return null
        return try {
            LocalDateTime.parse(s, dateFormat)
        } catch (e: DateTimeParseException){
            null
        }
    }
    
    fun validateCreate(body: CreateRequestBody, now: LocalDateTime): ValidCreate {
        val errors = linkedMapOf<String, String>()

        val fullName = body.fullName?.trim()
        if (fullName.isNullOrEmpty()) {
            errors["fullName"] = "Обязательно"
        } else if (length(fullName) !in 5..150) {
            errors["fullName"] = "Длина от 5 до 150"
        }

        val phone = body.phone?.trim()
        if (phone.isNullOrEmpty()) {
            errors["phone"] = "Обязательно"
        } else if (!phoneRegex.matches(phone)) {
            errors["phone"] = "Формат: +70000000000"
        }

        val organization = body.organization?.trim()?.ifEmpty { null }
        if (organization != null && length(organization) > 150) {
            errors["organization"] = "Длина до 150"
        }

        val purpose = body.purpose?.trim()
        if (purpose.isNullOrEmpty()) { 
            errors["purpose"] = "Обязательно"
        } else if (length(purpose) !in 5..200) {
            errors["purpose"] = "Длина от 5 до 200"
        }

        val validFrom = body.validFrom?.trim()?.let { parseDate(it) }
        if (validFrom == null) {
            errors["validFrom"] = "Формат: 2026-12-31T23:59:59"
        } else if (validFrom.isBefore(now)) {
            errors["validFrom"] = "Начало не должно быть в прошлом"
        } 

        val validTo = body.validTo?.trim()?.let { parseDate(it) }
        if (validTo == null) {
            errors["validTo"] = "Формат: 2026-12-31T23:59:59"
        } else if (validFrom != null && 
            (!validTo.isAfter(validFrom) || validTo.toLocalDate() != validFrom.toLocalDate())) {
            errors["validTo"] = "Конец должен быть позже начала в тот же день"
        }

        if (errors.isNotEmpty()) throw ValidationException(errors)

        return ValidCreate(fullName!!, phone!!, organization, purpose!!, validFrom!!, validTo!!)
    }
    
    fun validateDecision(body: DecisionBody): ValidDecision {
        val errors = linkedMapOf<String, String>()
        
        val target = when (body.status?.trim()) {
            "APPROVED" -> RequestStatus.APPROVED
            "REJECTED" -> RequestStatus.REJECTED
            else -> null
        }
        
        if (target == null) {
            errors["status"] = "Недопустимое значение"
        }
        
        val comment = body.comment?.trim()
        if (target == RequestStatus.REJECTED) {
            if (comment.isNullOrEmpty()) {
                errors["comment"] = "Обязательеное значение при отклонении"
            } else if (length(comment) > 500) {
                errors["comment"] = "Не более 500 символов"
            }
        }
        
        if (errors.isNotEmpty()) {
            throw ValidationException(errors)
        }
        
        return ValidDecision(target!!, if (target == RequestStatus.REJECTED) comment else null)
    } 
}


