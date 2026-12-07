package com.marcofidalgo.awesomenotes.backend.exception

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(NoteNotFoundException::class)
    fun handleNoteNotFound(
        exception: NoteNotFoundException
    ): ResponseEntity<Map<String, String>> {

        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(mapOf("error" to (exception.message ?: "Note not found")))
    }
}