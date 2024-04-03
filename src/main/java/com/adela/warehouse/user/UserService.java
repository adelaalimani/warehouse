package com.adela.warehouse.user;

import com.adela.warehouse.mapper.UserMapper;
import com.adela.warehouse.token.Token;
import com.adela.warehouse.token.TokenRepository;
import com.adela.warehouse.user.request.PersistUserRequest;
import com.adela.warehouse.user.response.UserResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

import static com.adela.warehouse.user.Role.SYSTEM_ADMIN;

@Service
public class UserService {

    private static final Logger LOGGER = LogManager.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final TokenRepository tokenRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, TokenRepository tokenRepository, UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    /******** deletes a user, unless its role is of type Admin ************/
    public void deleteUserById(Integer id){
        User user = userRepository.findById(id).orElseThrow(()-> new IllegalStateException("User with id:" + id + " not found"));
        if (user.getRole() == SYSTEM_ADMIN){
             throw new IllegalStateException("You cannot delete Admin users");
        }
        // finds all tokens stored in database for this user and deletes them
        List<Token> allTokensByUser = tokenRepository.findAllByUser(user);
        tokenRepository.deleteAll(allTokensByUser);

        userRepository.deleteById(id);
        LOGGER.info("User deleted successfully with ID: {}", id);

    }

    /****  finds all users that are stored in database ***/
    public List<UserResponse> findAllUsers(){
        List<User> users =  userRepository.findAll();
        LOGGER.info("Users fetched successfully. Total users: {}", users.size());
        return users.stream().map(userMapper::userToUserResponse).collect(Collectors.toList());
    }

    /*** Admin can update a user only if it doesn't have role of admin,
    unless this admin wants to update credentials of his own account***/
    public UserResponse updateUserById(Integer userId, PersistUserRequest request){
        User user = userRepository.findById(userId).orElseThrow(()-> new IllegalStateException("User with id:" + userId + " not found"));

        //checks if the requested user has role of admin and if it matches current logged-in user
        if (user.getRole() == SYSTEM_ADMIN && !user.equals(getLoggedInUser())){
            throw new IllegalStateException("You cannot change credentials of other Admin Users!");
        }

        userMapper.updateUserFromRequest(request, passwordEncoder, user);
        userRepository.save(user);

        LOGGER.info("User with ID {} updated successfully.", userId);
        UserResponse userResponse = userMapper.userToUserResponse(user);

        return userResponse;
    }

    /****** gets User that is logged in the moment ******/
    public User getLoggedInUser() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String currentUserName = null;
            if (!(authentication instanceof AnonymousAuthenticationToken)) {
                currentUserName = authentication.getName();
            }
            LOGGER.debug("Current user name: {}", currentUserName);

            User loggedInUser = userRepository.findByEmail(currentUserName)
                    .orElseThrow(() -> new IllegalStateException("user not found"));

            LOGGER.debug("Logged in user retrieved successfully: {}", loggedInUser);
            return loggedInUser;
        } catch (Exception e) {
            LOGGER.error("Error occurred while getting logged in user: {}", e.getMessage());
            return null;
        }
    }

}
