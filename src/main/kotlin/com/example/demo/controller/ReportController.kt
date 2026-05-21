package com.example.demo.controller

import com.example.demo.dto.ReservationStatsResponse
import com.example.demo.service.ReportService
import io.swagger.v3.oas.annotations.Operation
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/reports/reservations")
class ReportController(
    private val reportService: ReportService
) {
    @Operation(summary = "Get reservation statistics")
    @GetMapping("/stats")
    fun getReservationStats(): ReservationStatsResponse {
        return reportService.getReservationStats()
    }

    @Operation(summary = "Export reservations to CSV")
    @GetMapping("/export-csv", produces = ["text/csv"])
    fun exportReservationsCsv(): ResponseEntity<String> {
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reservations.csv")
            .contentType(MediaType.parseMediaType("text/csv"))
            .body(reportService.exportReservationsCsv())
    }
}
