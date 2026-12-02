package com.as.anushasharma.config;

import com.as.anushasharma.entity.Permission;
import com.as.anushasharma.payload.PermissionJsonDTO;
import com.as.anushasharma.repository.PermissionRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class PermissionLoader implements CommandLineRunner {

    private static final String PERMISSIONS_FILE = "permissions.json";

    private final PermissionRepository permissionRepository;
    private final ObjectMapper objectMapper;

    @Override
    public void run(String... args) {
        List<PermissionJsonDTO> entries = readFile();
        validate(entries);

        Set<String> codesInFile = new HashSet<>();

        for (PermissionJsonDTO entry : entries) {
            String code = entry.getCode().trim();
            String name = entry.getName().trim();
            String description = entry.getDescription();
            codesInFile.add(code);

            Optional<Permission> existing = permissionRepository.findByCode(code);

            if (existing.isEmpty()) {
                Permission permission = Permission.builder()
                        .name(name)
                        .code(code)
                        .description(description)
                        .build();
                permissionRepository.save(permission);
                log.info("Permission created: {}", code);
            } else {
                Permission permission = existing.get();
                if (!Objects.equals(permission.getName(), name)
                        || !Objects.equals(permission.getDescription(), description)) {
                    permission.setName(name);
                    permission.setDescription(description);
                    permissionRepository.save(permission);
                    log.info("Permission updated: {}", code);
                }
            }
        }

        for (Permission permission : permissionRepository.findAll()) {
            if (!codesInFile.contains(permission.getCode())) {
                log.warn("Permission {} exists in the database but not in {}. It was kept.",
                        permission.getCode(), PERMISSIONS_FILE);
            }
        }
    }

    private List<PermissionJsonDTO> readFile() {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(PERMISSIONS_FILE)) {
            if (inputStream == null) {
                throw new IllegalStateException("Could not find " + PERMISSIONS_FILE + " on classpath");
            }
            return objectMapper.readValue(inputStream, new TypeReference<List<PermissionJsonDTO>>() {
            });
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read " + PERMISSIONS_FILE, e);
        }
    }

    private void validate(List<PermissionJsonDTO> entries) {
        if (entries == null || entries.isEmpty()) {
            throw new IllegalStateException(PERMISSIONS_FILE + " must contain at least one permission");
        }

        Set<String> seenCodes = new HashSet<>();
        for (PermissionJsonDTO entry : entries) {
            if (entry.getName() == null || entry.getName().isBlank()) {
                throw new IllegalStateException(PERMISSIONS_FILE + ": a permission has a blank name");
            }
            if (entry.getCode() == null || entry.getCode().isBlank()) {
                throw new IllegalStateException(PERMISSIONS_FILE + ": a permission has a blank code");
            }
            if (!seenCodes.add(entry.getCode().trim())) {
                throw new IllegalStateException(PERMISSIONS_FILE + ": duplicate permission code " + entry.getCode());
            }
        }
    }
}