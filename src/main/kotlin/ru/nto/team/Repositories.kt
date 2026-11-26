package ru.nto.team


import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDateTime


interface StaffRepository : JpaRepository<Staff, Long> {
    fun findByCode(code: String): Staff?
}

interface PassRequestRepository : JpaRepository<PassRequest, Long> {
    fun findByHostOrderByValidFromAscIdAsc(host: Staff): List<PassRequest>
    
    fun findByHostAndStatusOrderByValidFromAscIdAsc(host: Staff, status: RequestStatus): List<PassRequest>

    fun findByIdAndHost(id: Long, host: Staff): PassRequest?
           
    @Query(
        """
            SELECT COUNT(r) FROM PassRequest r
            WHERE r.host = :host
                and r.phone = :phone
                and r.status in :statuses
                and r.validFrom < :newTo
                and r.validTo > :newFrom
        """
    )
    fun countOverlapping(
        @Param("host") host: Staff,
        @Param("phone") phone: String,
        @Param("statuses") statuses: Collection<RequestStatus>,
        @Param("newFrom") newFrom: LocalDateTime,
        @Param("newTo") newTo: LocalDateTime,
    ): Long
}
