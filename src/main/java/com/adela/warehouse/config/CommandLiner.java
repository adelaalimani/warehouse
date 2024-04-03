package com.adela.warehouse.config;

import com.adela.warehouse.user.auth.AuthenticationService;
import com.adela.warehouse.user.request.PersistUserRequest;
import com.adela.warehouse.user.Role;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class CommandLiner {

    private final AuthenticationService service;

    public CommandLiner(AuthenticationService service) {
        this.service = service;
    }

    @Bean
    CommandLineRunner commandLineRunner(){
        return args -> {

            PersistUserRequest systemAdmin = PersistUserRequest
                    .builder()
                    .firstName("Adela")
                    .lastName("Alimani")
                    .email("adelaalimani1@gmail.com")
                    .password("password")
                    .role(Role.SYSTEM_ADMIN)
                    .build();

            service.registerUser(systemAdmin);

            PersistUserRequest systemAdminTwo = PersistUserRequest
                    .builder()
                    .firstName("Anna")
                    .lastName("Smith")
                    .email("annasmith@yahoo.com")
                    .password("20242024")
                    .role(Role.SYSTEM_ADMIN)
                    .build();

            service.registerUser(systemAdminTwo);

            PersistUserRequest client = PersistUserRequest
                    .builder()
                    .firstName("Johnny")
                    .lastName("Depp")
                    .email("johnny_depp@yahoo.com")
                    .password("america123")
                    .role(Role.CLIENT)
                    .build();
            service.registerUser(client);

            PersistUserRequest warehouseManager = PersistUserRequest
                    .builder()
                    .firstName("Megan")
                    .lastName("Fox")
                    .email("meganfox@gmail.com")
                    .password("helloWorld")
                    .role(Role.WAREHOUSE_MANAGER)
                    .build();
            service.registerUser(warehouseManager);

        };

    }
}
