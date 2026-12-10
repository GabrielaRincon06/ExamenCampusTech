package com.campus.CampusTechHub.controller;

import com.campus.CampusTechHub.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.campus.CampusTechHub.service.EnrollmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.security.Principal;
import java.util.List;

@Tag(name = "Inscripciones")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping("/workshops/{workshopId}/enroll")
    @Operation(summary = "Inscribirse", description = "Reserva un cupo para el usuario autenticado. Requiere USER.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Recurso creado"),
            @ApiResponse(responseCode = "401", description = "Autenticación requerida"),
            @ApiResponse(responseCode = "403", description = "Permiso insuficiente"),
            @ApiResponse(responseCode = "404", description = "Recurso no encontrado"),
            @ApiResponse(responseCode = "409", description = "Conflicto de negocio")
    })
    public ResponseEntity<EnrollmentResponse> enroll(
            @PathVariable Long workshopId,
            Principal principal
    ) {
        EnrollmentResponse response = enrollmentService.enroll(
                workshopId,
                principal.getName()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/workshops/{workshopId}/enroll")
    @Operation(summary = "Cancelar inscripción", description = "Libera el cupo del usuario autenticado. Requiere USER.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Inscripción cancelada"),
            @ApiResponse(responseCode = "401", description = "Autenticación requerida"),
            @ApiResponse(responseCode = "403", description = "Permiso insuficiente"),
            @ApiResponse(responseCode = "404", description = "Recurso no encontrado"),
            @ApiResponse(responseCode = "409", description = "Conflicto de negocio")
    })
    public ResponseEntity<Void> cancel(
            @PathVariable Long workshopId,
            Principal principal
    ) {
        enrollmentService.cancel(workshopId, principal.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/enrollments/my")
    @Operation(summary = "Consultar mis inscripciones", description = "Devuelve las inscripciones de la cuenta autenticada. Requiere USER.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación completada"),
            @ApiResponse(responseCode = "401", description = "Autenticación requerida"),
            @ApiResponse(responseCode = "403", description = "Permiso insuficiente")
    })
    public ResponseEntity<List<EnrollmentResponse>> findMyEnrollments(
            Principal principal
    ) {
        return ResponseEntity.ok(
                enrollmentService.findMyEnrollments(principal.getName())
        );
    }

    @GetMapping("/workshops/{workshopId}/enrollments")
    @Operation(summary = "Consultar asistentes", description = "Devuelve las personas inscritas en el taller. Requiere ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación completada"),
            @ApiResponse(responseCode = "401", description = "Autenticación requerida"),
            @ApiResponse(responseCode = "403", description = "Permiso insuficiente"),
            @ApiResponse(responseCode = "404", description = "Recurso no encontrado")
    })
    public ResponseEntity<List<UserResponse>> findAttendees(
            @PathVariable Long workshopId
    ) {
        return ResponseEntity.ok(
                enrollmentService.findAttendees(workshopId)
        );
    }

    @GetMapping("/workshops/{workshopId}/enrollments/{userId}/attendance")
    @Operation(summary = "consultar el estado del taller", description = "devuelve el estado del taller. Requiere Admin")
    @ApiResponse({
            @ApiResponse(responseCode = "200", description = "operacion exitosa"),
            @ApiResponse(responseCode = "400", description = "Petición inválida"),
            @ApiResponse(responseCode = "401", description = "Autenticación requerida"),
            @ApiResponse(responseCode = "403", description = "Permiso insuficiente")

    })
    public ResponseEntity<List<ResourceResponse>> findAttendance (
            @PathVariable("workshopId") Long workshopId
            @Valid @RequestAttribute AttendanceRequest request
    ) {
        return ResponseEntity.ok(resourceService.getResourcesByWorkshop(workshopId))
                ;
    }
}


}

