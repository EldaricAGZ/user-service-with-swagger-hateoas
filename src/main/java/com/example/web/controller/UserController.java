package com.example.web.controller;

import com.example.service.UserService;
import com.example.web.dto.UserDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("api/users")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Создать пользователя по данным из тела запроса")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Пользователь создан"),
            @ApiResponse(responseCode = "400", description = "Ввели не валидные данные пользователя")
    })
    @PostMapping()
    public ResponseEntity<EntityModel<Map<String, String>>> createUser(@RequestBody @Valid UserDto userDto) {
        String id = userService.createUser(userDto);
        EntityModel<Map<String, String>> model = EntityModel.of(
                Map.of("message", "User created", "id", id)
        );
        model.add(linkTo(methodOn(UserController.class).getUser(id)).withSelfRel());
        model.add(linkTo(methodOn(UserController.class).getAllUsers()).withRel("all-users"));

        return ResponseEntity.created(linkTo(methodOn(UserController.class).getUser(id)).toUri())
                .body(model);
    }

    @Operation(summary = "Получить пользователя по ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Пользователь найден"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<UserDto>> getUser(@PathVariable String id) {
        UserDto userById = userService.getUserById(id);

        EntityModel<UserDto> model = EntityModel.of(userById);

        model.add(linkTo(methodOn(UserController.class).getUser(id)).withSelfRel());
        model.add(linkTo(methodOn(UserController.class).getAllUsers()).withRel("all-users"));
        model.add(linkTo(methodOn(UserController.class).updateUser(id, userById)).withRel("update-user"));
        model.add(linkTo(methodOn(UserController.class).deleteUser(id)).withRel("delete-user"));

        return ResponseEntity.ok(model);
    }

    @Operation(summary = "Получить всех пользователей")
    @GetMapping()
    public ResponseEntity<List<EntityModel<UserDto>>> getAllUsers() {
        List<UserDto> userDtos = userService.allUsers();

        List<EntityModel<UserDto>> model = userDtos.stream()
                .map(u -> EntityModel.of(u,
                        linkTo(methodOn(UserController.class)
                                .getAllUsers())
                                .withRel("all-users")))
                .collect(Collectors.toList());

        return ResponseEntity.ok(model);
    }

    @Operation(summary = "Обновить пользователя по ID")
    @ApiResponses({
            @ApiResponse(responseCode = "400", description = "Ввели не валидные данные пользователя"),
            @ApiResponse(responseCode = "200", description = "Пользователь найден и обновлен"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Map<String, String>>> updateUser(@PathVariable String id, @RequestBody @Valid UserDto userDto) {
        String idOfUser = userService.updateUser(id, userDto);

        EntityModel<Map<String, String>> model = EntityModel.of(Map.of(
                "message", "User has been updated",
                "id", idOfUser));
        model.add(linkTo(methodOn(UserController.class).getUser(idOfUser)).withSelfRel());

        return ResponseEntity.ok(model);
    }

    @Operation(summary = "Удалить пользователя по ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Пользователь найден и удален"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<EntityModel<Map<String, String>>> deleteUser(@PathVariable String id) {
        userService.deleteUser(id);

        EntityModel<Map<String, String>> model = EntityModel.of(Map.of(
           "message", "User deleted",
           "id", id
        ));
        model.add(linkTo(methodOn(UserController.class).getAllUsers()).withRel("all-users"));

        return ResponseEntity.ok(model);
    }

}
