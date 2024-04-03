package com.adela.warehouse.user;

import com.adela.warehouse.user.auth.AuthenticationService;
import com.adela.warehouse.user.request.ChangePasswordRequest;
import com.adela.warehouse.user.request.PersistUserRequest;
import com.adela.warehouse.user.response.AuthenticationResponse;
import com.adela.warehouse.user.response.UserResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/user")
public class UserController {

    private final UserService userService;
    private final AuthenticationService authenticationService;

    public UserController(UserService userService, AuthenticationService authenticationService) {
        this.userService = userService;
        this.authenticationService = authenticationService;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUserById(@PathVariable Integer id){
        userService.deleteUserById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> findAllUsers(){
        return ResponseEntity.ok(userService.findAllUsers());
    }

    @PutMapping("/{userId}")
    public ResponseEntity<UserResponse> updateUserById(
            @PathVariable Integer userId, @RequestBody PersistUserRequest request){
        return  ResponseEntity.ok(userService.updateUserById(userId, request));
    }

    @PostMapping("/registerUser")
    public ResponseEntity<AuthenticationResponse> registerUser(@Valid @RequestBody PersistUserRequest request){
        return new ResponseEntity<>(authenticationService.registerUser(request),HttpStatus.CREATED);
    }

    @PatchMapping("/change-password")
    public ResponseEntity<?> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Principal connectedUser) {
        authenticationService.changePassword(request, connectedUser);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
