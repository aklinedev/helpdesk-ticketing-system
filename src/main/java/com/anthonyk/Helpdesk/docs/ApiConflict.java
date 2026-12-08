package com.anthonyk.Helpdesk.docs;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.anthonyk.Helpdesk.exception.dto.ErrorResponseDTO;

import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@ApiResponse(responseCode = "403", description = "Requested status transition is not allowed", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class)))
public @interface ApiConflict {

}
