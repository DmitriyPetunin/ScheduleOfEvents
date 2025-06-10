package ru.kpfu.itis.tomatoevents.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.web.bind.annotation.*
import ru.kpfu.itis.tomatoevents.dto.UserDto
import ru.kpfu.itis.tomatoevents.dto.UserRegistrationDto
import ru.kpfu.itis.tomatoevents.dto.UserUpdateDto
import ru.kpfu.itis.tomatoevents.entity.User
import ru.kpfu.itis.tomatoevents.exception.UserNotFoundException
import ru.kpfu.itis.tomatoevents.service.UserDetailsServiceImpl
import ru.kpfu.itis.tomatoevents.service.UserService
import ru.kpfu.itis.tomatoevents.util.toUserDto
import java.net.URI


@RestController
@RequestMapping("/api/users")
class UserRestController (
    private val userService: UserService,
){
    @Operation(summary = "Get all users")
    @GetMapping
    fun getAllUsers(): ResponseEntity<List<UserDto>> {
        val users = userService.findAllMinimal()
        println("Actual users from DB: ${users.size}") // Проверьте количество
        users.forEach { println(it) } // Выведите каждого пользователя
        return ResponseEntity.ok(users)
    }

    @Operation(summary = "Get user by ID")
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "User found"),
        ApiResponse(responseCode = "404", description = "User not found")
    )
    @GetMapping("/{id}")
    fun getUserById(
        @Parameter(description = "ID of user to retrieve")
        @PathVariable id: String
    ): ResponseEntity<UserDto> {
        val user = userService.findById(id.toLong())
        return ResponseEntity.ok(user.toUserDto())
    }


    @PostMapping
    fun createUser(
        @Valid @RequestBody dto: UserRegistrationDto,
    ): ResponseEntity<User> {
        val user = userService.register(dto)
        return ResponseEntity.created(URI.create("/api/users/${user.id}")).body(user)
    }


    @PutMapping("/{id}")
    fun updateUser(
        @PathVariable id: Long,
        @RequestBody @Valid userUpdateDto: UserUpdateDto
    ): ResponseEntity<UserDto> {
        val updatedUser = userService.update(id, userUpdateDto)
        return ResponseEntity.ok(updatedUser.toUserDto())
    }

    @Operation(summary = "Delete user by ID")
    @ApiResponses(
        ApiResponse(responseCode = "204", description = "User deleted successfully"),
        ApiResponse(responseCode = "404", description = "User not found")
    )
    @DeleteMapping("/{id}")
    fun deleteUser(
        @Parameter(description = "ID of user to delete")
        @PathVariable id: Long
    ): ResponseEntity<Void> {
        userService.delete(id)
        return ResponseEntity.noContent().build()
    }
}